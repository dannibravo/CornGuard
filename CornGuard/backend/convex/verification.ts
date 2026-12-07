import { ConvexError, v } from "convex/values";
import { internal } from "./_generated/api";
import { Doc, Id } from "./_generated/dataModel";
import { MutationCtx, QueryCtx, internalMutation, mutation, query } from "./_generated/server";
import { scheduleRecompute } from "./barangayStats";
import { isKnownBarangay } from "./outbreakAlerts";
import { currentUserId, requireActiveUser, requireAdmin } from "./lib/access";
import {
  DOCUMENT_TYPES,
  FARMER_VERIFICATION_RULES as RULES,
  ID_TYPES,
  REJECT_REASONS,
  composeDisplayName,
  documentFitsTenure,
  effectiveVerification,
  fixItemsFor,
  isDocumentType,
  isIdType,
  nameKey,
  nameProblem,
} from "./lib/farmerVerification";
import { rejectReason, tenurialStatus } from "./schema";

/**
 * Verified Farmer flow (lib/farmerVerification.ts has the rules and lists).
 *
 * App:   saveDetails (step 2) → storage.generateUploadUrl + submit (step 3) → mine (steps 4, 6, 7).
 * Admin: listApplications / pendingCount (queue), application (review page), decide (approve or reject).
 * Cron:  purgeDecidedFiles deletes ID and document photos some days after the decision.
 */

const DAY_MS = 24 * 60 * 60 * 1000;

async function notifyFarmer(ctx: MutationCtx, recipientUserId: Id<"users">, type: string, title: string, message: string) {
  const notificationId = await ctx.db.insert("notifications", {
    recipientUserId, type, title, message, deliveryStatus: "pending",
  });
  await ctx.scheduler.runAfter(0, internal.push.sendNotification, { notificationId });
}

const fileUrl = async (ctx: QueryCtx, id: Id<"_storage"> | undefined) => (id ? await ctx.storage.getUrl(id) : null);

async function filesOf(ctx: QueryCtx, app: Doc<"farmerApplications">) {
  return {
    idFrontUrl: await fileUrl(ctx, app.idFrontId),
    idBackUrl: await fileUrl(ctx, app.idBackId),
    documentPageUrls: (await Promise.all(app.documentPageIds.map((id) => ctx.storage.getUrl(id)))).filter(
      (u): u is string => u !== null,
    ),
    filesDeleted: app.filesDeletedAt !== undefined,
  };
}

const labelOf = <T extends Record<string, string>>(labels: T, code: string) => (code in labels ? labels[code as keyof T] : code);

const fullName = (p: { firstName: string; middleName?: string; lastName: string; nameExtension?: string }) =>
  [p.firstName, p.middleName, p.lastName, p.nameExtension].filter((s) => s && s.trim()).join(" ");

async function latestApplication(ctx: QueryCtx, userId: Id<"users">) {
  return await ctx.db.query("farmerApplications").withIndex("by_user", (q) => q.eq("userId", userId)).order("desc").first();
}

// ---------------------------------------------------------------------------------------------
// Farmer side (the app)
// ---------------------------------------------------------------------------------------------

/**
 * Step 2: personal and farm information. Also creates the profile of a brand-new account (what
 * users.createProfile does for older app builds). A verified farmer who changes their name or tenurial
 * status goes back to "unverified" and must send their documents again.
 */
export const saveDetails = mutation({
  args: {
    firstName: v.string(),
    middleName: v.optional(v.string()),
    lastName: v.string(),
    nameExtension: v.optional(v.string()),
    barangay: v.string(),
    municipality: v.string(),
    province: v.string(),
    tenurialStatus,
  },
  handler: async (ctx, args) => {
    const user = await requireActiveUser(ctx);
    if (user.farmerVerification === "pending") {
      throw new ConvexError("Your application is being checked. You can change your details after the admin decides.");
    }
    const parts = {
      firstName: args.firstName.trim(),
      middleName: args.middleName?.trim() || undefined,
      lastName: args.lastName.trim(),
      nameExtension: args.nameExtension?.trim() || undefined,
    };
    const problem = nameProblem(parts);
    if (problem) throw new ConvexError(problem);
    const barangay = args.barangay.trim();
    const municipality = args.municipality.trim();
    const province = args.province.trim();
    if (province !== "Bukidnon" || !isKnownBarangay(barangay, municipality)) {
      throw new ConvexError("Pick your province, municipality and barangay from the lists.");
    }

    const isNewAccount = user.name === undefined && user.onboardingStatus === undefined;
    const identityChanged =
      user.firstName !== parts.firstName || user.middleName !== parts.middleName || user.lastName !== parts.lastName ||
      user.nameExtension !== parts.nameExtension || user.tenurialStatus !== args.tenurialStatus;
    let farmerVerification = user.farmerVerification;
    if (isNewAccount) farmerVerification = "unverified";
    else if (user.farmerVerification === "verified" && identityChanged) farmerVerification = "unverified";

    await ctx.db.patch(user._id, {
      ...(isNewAccount ? { onboardingStatus: "fresh" as const } : {}),
      // An undefined middle name or extension clears the stored one.
      ...parts,
      name: composeDisplayName(parts),
      barangay,
      municipality,
      province,
      tenurialStatus: args.tenurialStatus,
      farmerVerification,
      role: user.role ?? "farmer",
      accountStatus: user.accountStatus ?? "active",
    });
    return { farmerVerification: farmerVerification ?? "unverified" };
  },
});

/**
 * Step 3: sends the application. Photos are uploaded first through storage.generateUploadUrl. The account
 * becomes "pending" until an admin decides.
 */
export const submit = mutation({
  args: {
    idType: v.string(),
    idFrontId: v.id("_storage"),
    idBackId: v.optional(v.id("_storage")),
    documentType: v.string(),
    documentPageIds: v.array(v.id("_storage")),
    consent: v.boolean(),
  },
  handler: async (ctx, args) => {
    const user = await requireActiveUser(ctx);
    if (user.farmerVerification === "pending") throw new ConvexError("Your application is already being checked.");
    if (user.farmerVerification === "verified") throw new ConvexError("Your account is already verified.");
    if (!user.firstName || !user.lastName || !user.tenurialStatus || !user.barangay || !user.municipality || !user.province) {
      throw new ConvexError("Fill in your personal and farm information first.");
    }
    if (!args.consent) throw new ConvexError("Agree to let CornGuard admins view your documents to continue.");
    if (!isIdType(args.idType)) throw new ConvexError("Pick the type of your ID from the list.");
    if (!isDocumentType(args.documentType)) throw new ConvexError("Pick the type of your farming document from the list.");
    if (!documentFitsTenure(args.documentType, user.tenurialStatus)) {
      throw new ConvexError("That farming document doesn't fit your tenurial status. Pick one from the list.");
    }
    const pages = args.documentPageIds;
    if (pages.length < 1) throw new ConvexError("Add a photo of your farming document.");
    if (pages.length > RULES.maxDocumentPages) {
      throw new ConvexError(`A farming document can have up to ${RULES.maxDocumentPages} pages.`);
    }
    const files = [args.idFrontId, ...(args.idBackId ? [args.idBackId] : []), ...pages];
    if (new Set(files).size !== files.length) throw new ConvexError("The same photo was added twice.");
    for (const id of files) {
      const meta = await ctx.db.system.get("_storage", id);
      if (!meta) throw new ConvexError("A photo didn't finish uploading. Please try again.");
      if (meta.size > RULES.maxPhotoBytes) throw new ConvexError("A photo is too large. Please take it again.");
      if (meta.contentType && !meta.contentType.startsWith("image/")) throw new ConvexError("Only photos can be sent.");
    }

    const earlier = await ctx.db.query("farmerApplications").withIndex("by_user", (q) => q.eq("userId", user._id)).take(100);
    const now = Date.now();
    const applicationId = await ctx.db.insert("farmerApplications", {
      userId: user._id,
      status: "pending",
      attempt: earlier.length + 1,
      firstName: user.firstName,
      middleName: user.middleName,
      lastName: user.lastName,
      nameExtension: user.nameExtension,
      barangay: user.barangay,
      municipality: user.municipality,
      province: user.province,
      tenurialStatus: user.tenurialStatus,
      idType: args.idType,
      idFrontId: args.idFrontId,
      idBackId: args.idBackId,
      documentType: args.documentType,
      documentPageIds: pages,
      consentAt: now,
    });
    await ctx.db.patch(user._id, { farmerVerification: "pending" });
    return applicationId;
  },
});

/** Steps 4, 6 and 7: the signed-in farmer's status, details and latest application. Null when signed out. */
export const mine = query({
  args: {},
  handler: async (ctx) => {
    const userId = await currentUserId(ctx);
    const user = userId ? await ctx.db.get(userId) : null;
    if (!user) return null;
    const app = await latestApplication(ctx, user._id);
    return {
      status: effectiveVerification(user),
      /** True for an account made before verification existed (it still counts while the rule allows it). */
      legacy: user.farmerVerification === undefined,
      verifiedAt: user.farmerVerifiedAt ?? null,
      accountCreatedAt: user._creationTime,
      details: {
        firstName: user.firstName ?? null,
        middleName: user.middleName ?? null,
        lastName: user.lastName ?? null,
        nameExtension: user.nameExtension ?? null,
        barangay: user.barangay ?? null,
        municipality: user.municipality ?? null,
        province: user.province ?? null,
        tenurialStatus: user.tenurialStatus ?? null,
      },
      detailsComplete: !!(user.firstName && user.lastName && user.tenurialStatus && user.barangay && user.municipality),
      application: app
        ? {
            applicationId: app._id,
            status: app.status,
            attempt: app.attempt,
            submittedAt: app._creationTime,
            decidedAt: app.decidedAt ?? null,
            idType: app.idType,
            idTypeLabel: labelOf(ID_TYPES, app.idType),
            documentType: app.documentType,
            documentTypeLabel: labelOf(DOCUMENT_TYPES, app.documentType),
            documentPages: app.documentPageIds.length,
            hasIdBack: app.idBackId !== undefined,
            rejectReason: app.rejectReason ?? null,
            rejectReasonLabel: app.rejectReason ? REJECT_REASONS[app.rejectReason].label : null,
            rejectMessage: app.rejectMessage ?? null,
            fixItems: app.status === "rejected" ? fixItemsFor(app.rejectReason) : [],
            ...(await filesOf(ctx, app)),
          }
        : null,
    };
  },
});

// ---------------------------------------------------------------------------------------------
// Admin side (the admin website)
// ---------------------------------------------------------------------------------------------

const listStatus = v.union(v.literal("pending"), v.literal("approved"), v.literal("rejected"), v.literal("all"));

/** The Farmer Verification queue. Pending: oldest first. Others: newest first. */
export const listApplications = query({
  args: { status: listStatus },
  handler: async (ctx, { status }) => {
    await requireAdmin(ctx);
    const apps =
      status === "all"
        ? await ctx.db.query("farmerApplications").order("desc").take(300)
        : await ctx.db
            .query("farmerApplications")
            .withIndex("by_status", (q) => q.eq("status", status))
            .order(status === "pending" ? "asc" : "desc")
            .take(300);
    const users = new Map<Id<"users">, Doc<"users"> | null>();
    const rows = [];
    for (const a of apps) {
      if (!users.has(a.userId)) users.set(a.userId, await ctx.db.get(a.userId));
      const u = users.get(a.userId);
      rows.push({
        applicationId: a._id,
        userId: a.userId,
        name: fullName(a),
        email: u?.email ?? null,
        barangay: a.barangay,
        municipality: a.municipality,
        tenurialStatus: a.tenurialStatus,
        idTypeLabel: labelOf(ID_TYPES, a.idType),
        documentTypeLabel: labelOf(DOCUMENT_TYPES, a.documentType),
        submittedAt: a._creationTime,
        decidedAt: a.decidedAt ?? null,
        status: a.status,
        attempt: a.attempt,
      });
    }
    return rows;
  },
});

/** For the admin sidebar badge. */
export const pendingCount = query({
  args: {},
  handler: async (ctx) => {
    await requireAdmin(ctx);
    return (await ctx.db.query("farmerApplications").withIndex("by_status", (q) => q.eq("status", "pending")).take(1000)).length;
  },
});

/** The review page: the application, its photos, the farmer's farms, automatic checks and earlier applications. */
export const application = query({
  args: { applicationId: v.string() },
  handler: async (ctx, { applicationId }) => {
    await requireAdmin(ctx);
    const id = ctx.db.normalizeId("farmerApplications", applicationId);
    const app = id ? await ctx.db.get(id) : null;
    if (!app) return null;
    const user = await ctx.db.get(app.userId);

    const farms = await ctx.db.query("farms").withIndex("by_owner", (q) => q.eq("ownerId", app.userId)).take(10);
    let openOverlaps = 0;
    for (const f of farms) {
      const links = await ctx.db.query("farmOverlaps").withIndex("by_new", (q) => q.eq("newFarmId", f._id)).take(50);
      openOverlaps += links.filter((l) => l.status === "open").length;
    }

    // Other accounts with the same first and last name (capstone scale: the users table is small).
    const key = nameKey(app.firstName, app.lastName);
    const sameName = (await ctx.db.query("users").take(5000)).filter(
      (u) => u._id !== app.userId && u.firstName && u.lastName && nameKey(u.firstName, u.lastName) === key,
    ).length;

    const history = [];
    const names = new Map<Id<"users">, string>();
    const adminName = async (adminId: Id<"users"> | undefined) => {
      if (!adminId) return null;
      if (!names.has(adminId)) names.set(adminId, (await ctx.db.get(adminId))?.name ?? "Admin");
      return names.get(adminId)!;
    };
    for (const a of await ctx.db.query("farmerApplications").withIndex("by_user", (q) => q.eq("userId", app.userId)).order("desc").take(20)) {
      if (a._id === app._id) continue;
      history.push({
        applicationId: a._id,
        attempt: a.attempt,
        status: a.status,
        submittedAt: a._creationTime,
        decidedAt: a.decidedAt ?? null,
        decidedByName: await adminName(a.decidedBy),
        rejectReasonLabel: a.rejectReason ? REJECT_REASONS[a.rejectReason].label : null,
        rejectMessage: a.rejectMessage ?? null,
      });
    }

    return {
      applicationId: app._id,
      userId: app.userId,
      status: app.status,
      attempt: app.attempt,
      submittedAt: app._creationTime,
      decidedAt: app.decidedAt ?? null,
      decidedByName: await adminName(app.decidedBy),
      rejectReasonLabel: app.rejectReason ? REJECT_REASONS[app.rejectReason].label : null,
      rejectMessage: app.rejectMessage ?? null,
      firstName: app.firstName,
      middleName: app.middleName ?? null,
      lastName: app.lastName,
      nameExtension: app.nameExtension ?? null,
      fullName: fullName(app),
      email: user?.email ?? null,
      emailConfirmed: user?.emailVerificationTime !== undefined,
      accountSuspended: user?.accountStatus === "suspended",
      barangay: app.barangay,
      municipality: app.municipality,
      province: app.province,
      tenurialStatus: app.tenurialStatus,
      idTypeLabel: labelOf(ID_TYPES, app.idType),
      documentTypeLabel: labelOf(DOCUMENT_TYPES, app.documentType),
      ...(await filesOf(ctx, app)),
      farms: farms.map((f) => ({
        farmId: f._id,
        name: f.name,
        barangay: f.barangay,
        municipality: f.municipality,
        areaSqM: f.areaSqM ?? null,
        recordedAt: f.recordedAt ?? null,
        boundary: f.boundary ?? [],
        reviewStatus: f.reviewStatus ?? null,
      })),
      checks: {
        sameNameAccounts: sameName,
        farmsWithBoundary: farms.filter((f) => (f.boundary?.length ?? 0) >= 3).length,
        farmsUnderReview: farms.filter((f) => f.reviewStatus !== undefined).length,
        openOverlaps,
        /** null = no farm recorded yet. */
        farmInAddressBarangay: farms.length === 0 ? null : farms.some((f) => f.barangay === app.barangay && f.municipality === app.municipality),
      },
      history,
    };
  },
});

/**
 * Step 6: approve or reject. A rejection needs a reason and a message for the farmer. The decision is final
 * for this application; a resubmission is a new application. The farmer is notified either way.
 */
export const decide = mutation({
  args: {
    applicationId: v.id("farmerApplications"),
    decision: v.union(v.literal("approve"), v.literal("reject")),
    reason: v.optional(rejectReason),
    message: v.optional(v.string()),
  },
  handler: async (ctx, { applicationId, decision, reason, message }) => {
    const admin = await requireAdmin(ctx);
    const app = await ctx.db.get(applicationId);
    if (!app) throw new ConvexError("Application not found.");
    if (app.status !== "pending") throw new ConvexError("This application has already been decided.");
    const user = await ctx.db.get(app.userId);
    if (!user) throw new ConvexError("The farmer's account no longer exists.");
    const now = Date.now();

    if (decision === "approve") {
      await ctx.db.patch(app._id, { status: "approved", decidedBy: admin._id, decidedAt: now });
      await ctx.db.patch(user._id, { farmerVerification: "verified", farmerVerifiedAt: now });
      // Their verified scans now count: refresh the outbreak levels of every area they reported in.
      const records = await ctx.db.query("diagnosisRecords").withIndex("by_user", (q) => q.eq("userId", user._id)).take(2000);
      const areas = new Map(records.map((r) => [`${r.barangay}|${r.municipality}|${r.diseaseCode}`, r]));
      for (const r of areas.values()) await scheduleRecompute(ctx, r);
      await notifyFarmer(
        ctx, user._id, "farmer_verified", "Your account is verified",
        "A CornGuard admin checked your ID and farming document. You are now a Verified Farmer: your shared scans count toward outbreak levels, and you can post in the community.",
      );
      return { ok: true };
    }

    const text = message?.trim() ?? "";
    if (!reason) throw new ConvexError("Pick a reason for rejecting.");
    if (text.length < RULES.minRejectMessage) {
      throw new ConvexError(`Write a message to the farmer (at least ${RULES.minRejectMessage} characters).`);
    }
    await ctx.db.patch(app._id, { status: "rejected", decidedBy: admin._id, decidedAt: now, rejectReason: reason, rejectMessage: text });
    await ctx.db.patch(user._id, { farmerVerification: "rejected" });
    await notifyFarmer(
      ctx, user._id, "farmer_rejected", "Your account wasn't approved yet",
      `${text} Open Account verification in Profile & Settings to fix it and send it again.`,
    );
    return { ok: true };
  },
});

/**
 * Daily: deletes the ID and document photos of applications decided more than `fileRetentionDays` ago.
 * The application row (who decided, when, the reason) is kept.
 */
export const purgeDecidedFiles = internalMutation({
  args: {},
  handler: async (ctx) => {
    const cutoff = Date.now() - RULES.fileRetentionDays * DAY_MS;
    let purged = 0;
    for (const status of ["approved", "rejected"] as const) {
      const apps = await ctx.db.query("farmerApplications").withIndex("by_status", (q) => q.eq("status", status)).take(500);
      for (const a of apps) {
        if (a.filesDeletedAt !== undefined || a.decidedAt === undefined || a.decidedAt > cutoff) continue;
        for (const id of [a.idFrontId, a.idBackId, ...a.documentPageIds]) {
          if (id) await ctx.storage.delete(id).catch(() => {});
        }
        await ctx.db.patch(a._id, { idFrontId: undefined, idBackId: undefined, documentPageIds: [], filesDeletedAt: Date.now() });
        purged++;
      }
    }
    return purged;
  },
});
