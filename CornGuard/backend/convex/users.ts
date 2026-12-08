import { ConvexError, v } from "convex/values";
import { Doc, Id } from "./_generated/dataModel";
import { mutation, query, QueryCtx } from "./_generated/server";
import { currentUserId, requireActiveUser, requireUser } from "./lib/access";
import { publicReporterName } from "./lib/mapPrivacy";
import { farmLimitReached, MAX_FARMS_PER_ACCOUNT } from "./lib/farmLimit";
import { bboxOf } from "./lib/farmOverlap";
import { ownProfile, profileForViewer } from "./lib/profileVisibility";
import { findOverlaps, recordPendingOverlaps } from "./farmOverlaps";
import { isKnownBarangay } from "./outbreakAlerts";
import { recentDiseaseReports, stageOf } from "./diagnosisRecords";

/** Shape returned to the app for `AuthUser` / `UserProfile`. */
async function toProfile(ctx: QueryCtx, user: Doc<"users">) {
  const farms = await ctx.db
    .query("farms")
    .withIndex("by_owner", (q) => q.eq("ownerId", user._id))
    .collect();
  return ownProfile(user, farms.map((f) => f._id as string));
}

/** The signed-in user, or null. Also used by the app to learn its own user id after sign-in. */
export const viewer = query({
  args: {},
  handler: async (ctx) => {
    const userId = await currentUserId(ctx);
    if (!userId) return null;
    const user = await ctx.db.get(userId);
    return user ? await toProfile(ctx, user) : null;
  },
});

/**
 * A profile. The owner gets their full profile (email, mobile number, role, farm ids). Any other signed-in
 * farmer gets only the public part (display name and area), see lib/profileVisibility.ts. Signed out: null.
 */
export const get = query({
  args: { userId: v.string() },
  handler: async (ctx, { userId }) => {
    const viewerId = await currentUserId(ctx);
    if (!viewerId) return null;
    const id = ctx.db.normalizeId("users", userId);
    const user = id ? await ctx.db.get(id) : null;
    // A signed-up user without a display name has no profile yet (same as a missing Firestore doc).
    if (!user || user.name === undefined) return null;
    if (user._id === viewerId) return await toProfile(ctx, user);
    return profileForViewer(String(viewerId), userId, user, []);
  },
});

/** Second step of registration. Role and account status are always set server-side. */
export const createProfile = mutation({
  args: {
    displayName: v.string(),
    barangay: v.string(),
    municipality: v.string(),
    province: v.string(),
  },
  handler: async (ctx, args) => {
    const user = await requireActiveUser(ctx);
    // A brand-new account (no profile yet) is "Fresh": the app shows it the onboarding tutorial.
    const isNewAccount = user.name === undefined && user.onboardingStatus === undefined;
    await ctx.db.patch(user._id, {
      ...(isNewAccount ? { onboardingStatus: "fresh" as const } : {}),
      name: args.displayName,
      barangay: args.barangay,
      municipality: args.municipality,
      province: args.province,
      role: user.role ?? "farmer",
      accountStatus: user.accountStatus ?? "active",
    });
  },
});

/** Only these profile fields are user-editable (role / accountStatus are admin-only). */
export const update = mutation({
  args: {
    displayName: v.optional(v.string()),
    barangay: v.optional(v.string()),
    municipality: v.optional(v.string()),
    province: v.optional(v.string()),
    // No longer collected: still accepted (and ignored) so older app builds can save a profile.
    mobileNumber: v.optional(v.string()),
  },
  handler: async (ctx, args) => {
    const user = await requireActiveUser(ctx);
    // An account that went through the Verified Farmer flow changes its name there (verification.saveDetails),
    // so a verified farmer's new name is checked again. Older app builds still send it here.
    if (args.displayName !== undefined && user.firstName !== undefined && args.displayName !== user.name) {
      throw new ConvexError("Change your name in Account verification (Profile & Settings).");
    }
    const patch: Partial<Doc<"users">> = {};
    if (args.displayName !== undefined) patch.name = args.displayName;
    if (args.barangay !== undefined) patch.barangay = args.barangay;
    if (args.municipality !== undefined) patch.municipality = args.municipality;
    if (args.province !== undefined) patch.province = args.province;
    await ctx.db.patch(user._id, patch);
  },
});

/**
 * Saves a farm (My Farms): the edge the farmer walked with GPS in the app (Start/Stop), plus the
 * area its middle falls in. Anywhere: inside Bukidnon the app sends the official barangay names
 * from the bundled boundaries; elsewhere the names come from an online lookup the farmer can edit. `latitude`/`longitude` are that middle point. Farms are private: only their
 * owner can list them, and a farm's location leaves the owner only with a scan they share.
 *
 * Boundaries are recorded offline and uploaded later, so the call is idempotent on `clientId`: a
 * retry after a dropped connection returns the farm saved the first time.
 */
export const createFarm = mutation({
  args: {
    name: v.string(),
    barangay: v.string(),
    municipality: v.string(),
    province: v.string(),
    latitude: v.number(),
    longitude: v.number(),
    clientId: v.optional(v.string()),
    boundary: v.optional(v.array(v.object({ lat: v.number(), lng: v.number() }))),
    areaSqM: v.optional(v.number()),
    recordedAt: v.optional(v.number()),
  },
  handler: async (ctx, args) => {
    const user = await requireActiveUser(ctx);
    if (args.clientId !== undefined) {
      const saved = await ctx.db
        .query("farms")
        .withIndex("by_owner_and_clientId", (q) => q.eq("ownerId", user._id).eq("clientId", args.clientId))
        .first();
      if (saved) return saved._id;
    }
    const name = args.name.trim();
    if (name.length < 1 || name.length > 40) throw new ConvexError("Give the farm a name (up to 40 characters).");
    const barangay = args.barangay.trim();
    const municipality = args.municipality.trim();
    const province = args.province.trim();
    if (!barangay || !municipality || !province) {
      throw new ConvexError("Fill in the farm's barangay, municipality and province.");
    }
    if (!Number.isFinite(args.latitude) || !Number.isFinite(args.longitude) ||
        Math.abs(args.latitude) > 90 || Math.abs(args.longitude) > 180) {
      throw new ConvexError("The farm's location is not valid.");
    }
    if (args.boundary !== undefined) validateBoundary(args.boundary, args.areaSqM);
    // Counted on the server as well as in the app, so a direct call cannot go past the limit.
    const existing = await ctx.db.query("farms").withIndex("by_owner", (q) => q.eq("ownerId", user._id)).take(MAX_FARMS_PER_ACCOUNT);
    if (farmLimitReached(existing.length)) {
      throw new ConvexError(`You have reached the maximum of ${MAX_FARMS_PER_ACCOUNT} registered farms.`);
    }
    // Stage 4: the server checks the boundary against every other farm. An overlap with ANOTHER owner's farm
    // saves this farm as pending review. An overlap with the same owner's own farm is only a warning (the phone
    // shows it), so the farm is saved normally.
    const hasBoundary = args.boundary !== undefined && args.boundary.length >= 3;
    const overlaps = hasBoundary ? await findOverlaps(ctx, args.boundary!) : [];
    const crossOwner = overlaps.filter((c) => c.farm.ownerId !== user._id);
    const farmId = await ctx.db.insert("farms", {
      ownerId: user._id,
      ...args,
      name,
      barangay,
      municipality,
      province,
      ...(hasBoundary ? { bbox: bboxOf(args.boundary!) } : {}),
      ...(crossOwner.length > 0 ? { reviewStatus: "pending_review" as const } : {}),
    });
    if (crossOwner.length > 0) {
      await recordPendingOverlaps(ctx, { _id: farmId, ownerId: user._id, name }, crossOwner);
    }
    return farmId;
  },
});

/** Most GPS points kept per boundary; the app thins a long walk down to this. KEEP IN SYNC with FarmGeometry.MAX_POINTS. */
const MAX_BOUNDARY_POINTS = 1000;
/** Largest farm accepted (500 ha) — anything bigger is a recording mistake. */
const MAX_FARM_AREA_SQM = 5_000_000;

function validateBoundary(boundary: { lat: number; lng: number }[], areaSqM: number | undefined) {
  if (boundary.length < 3 || boundary.length > MAX_BOUNDARY_POINTS) {
    throw new ConvexError("The farm boundary needs between 3 and 1000 GPS points.");
  }
  for (const p of boundary) {
    if (!Number.isFinite(p.lat) || !Number.isFinite(p.lng) || Math.abs(p.lat) > 90 || Math.abs(p.lng) > 180) {
      throw new ConvexError("The farm boundary has an invalid GPS point.");
    }
  }
  if (areaSqM !== undefined && (!Number.isFinite(areaSqM) || areaSqM <= 0 || areaSqM > MAX_FARM_AREA_SQM)) {
    throw new ConvexError("The farm boundary's area is not valid.");
  }
}

/** Removes one of the caller's farms. Scans already shared from it keep their location. */
export const deleteFarm = mutation({
  args: { farmId: v.string() },
  handler: async (ctx, { farmId }) => {
    const user = await requireUser(ctx);
    const id = ctx.db.normalizeId("farms", farmId);
    const farm = id ? await ctx.db.get(id) : null;
    if (!farm || farm.ownerId !== user._id) throw new ConvexError("That farm isn't yours.");
    await ctx.db.delete(farm._id);
  },
});

/**
 * Outbreak Map: every other farmer's walked farm (My Farms → Start/Stop), outline + pin, for any
 * signed-in user. Farms are public on the map (lib/mapPrivacy.ts), shown with the owner's profile
 * name only (never email, phone or account id). Pin-only farms have no outline and are left out,
 * as on the admin map (admin.walkedFarms). The caller's own farms come from the phone instead
 * (FarmRepository), so they are skipped here; so are suspended accounts' farms.
 *
 * Farm-level map (panel revision 1, D-15): each farm also carries the verified disease reports shared
 * from it in the last 28 days, one row per disease (count, newest date, highest AI confidence, and
 * whether one falls in the current 7 days). These reports are already public on the map at the farm's
 * pin with the owner's name; this only ties them to the outline. The outbreak level itself is still
 * decided per barangay (D-07); the map shows the barangay's level for each disease on the farm card.
 */
export const communityFarms = query({
  args: {},
  handler: async (ctx) => {
    const me = await currentUserId(ctx);
    if (!me) return [];
    const farms = await ctx.db.query("farms").take(2000);
    // Verified disease reports of the last 28 days, by the farm they were shared from.
    const reportsByFarm = new Map<Id<"farms">, Map<string, { count: number; latestAt: number; confidence: number; active: boolean }>>();
    for (const r of await recentDiseaseReports(ctx, undefined)) {
      if (!r.farmId) continue;
      const byDisease = reportsByFarm.get(r.farmId) ?? new Map();
      const row = byDisease.get(r.diseaseCode) ?? { count: 0, latestAt: 0, confidence: 0, active: false };
      row.count++;
      row.latestAt = Math.max(row.latestAt, r.capturedAt);
      row.confidence = Math.max(row.confidence, r.confidence);
      row.active = row.active || stageOf(r.capturedAt) === "active";
      byDisease.set(r.diseaseCode, row);
      reportsByFarm.set(r.farmId, byDisease);
    }
    const owners = new Map<Id<"users">, Doc<"users"> | null>();
    const out = [];
    for (const f of farms) {
      if (f.ownerId === me || !f.boundary || f.boundary.length < 3) continue;
      // Pending or rejected farms (Stage 4 review) are not shown on the map.
      if (f.reviewStatus !== undefined) continue;
      if (!owners.has(f.ownerId)) owners.set(f.ownerId, await ctx.db.get(f.ownerId));
      const owner = owners.get(f.ownerId);
      if (!owner || owner.accountStatus === "suspended") continue;
      out.push({
        farmId: f._id,
        name: f.name,
        ownerName: publicReporterName(owner),
        barangay: f.barangay,
        municipality: f.municipality,
        latitude: f.latitude ?? null,
        longitude: f.longitude ?? null,
        boundary: f.boundary,
        reports: [...(reportsByFarm.get(f._id) ?? new Map()).entries()].map(([diseaseCode, row]) => ({ diseaseCode, ...row })),
      });
    }
    return out;
  },
});

/**
 * The caller's own farms, with their review status. Other farmers' farms reach the map through
 * `communityFarms`. Throws (never returns []) when the caller is not signed in or asks for another
 * user's farms, so the app can tell an authentication failure from a signed-in account that has no farms.
 * The phone only treats an answer as "no farms" when this query succeeds.
 */
export const farmsForUser = query({
  args: { userId: v.string() },
  handler: async (ctx, { userId }) => {
    const me = await currentUserId(ctx);
    if (!me) throw new ConvexError("You must be signed in.");
    if (String(me) !== userId) throw new ConvexError("You can only list your own farms.");
    const farms = await ctx.db
      .query("farms")
      .withIndex("by_owner", (q) => q.eq("ownerId", me))
      .collect();
    return farms.map((f) => ({
      farmId: f._id,
      ownerUserId: f.ownerId,
      name: f.name,
      barangay: f.barangay,
      municipality: f.municipality,
      province: f.province,
      latitude: f.latitude ?? null,
      longitude: f.longitude ?? null,
      boundary: f.boundary ?? null,
      areaSqM: f.areaSqM ?? null,
      recordedAt: f.recordedAt ?? null,
      clientId: f.clientId ?? null,
      reviewStatus: f.reviewStatus ?? null,
      reviewNote: f.reviewStatus === "rejected" ? (f.reviewNote ?? null) : null,
    }));
  },
});

/** The app's first-sign-in tutorial was finished or skipped; it won't be shown again. */
export const completeOnboarding = mutation({
  args: {},
  handler: async (ctx) => {
    const user = await requireUser(ctx);
    if (user.onboardingStatus !== "done") await ctx.db.patch(user._id, { onboardingStatus: "done" });
  },
});
