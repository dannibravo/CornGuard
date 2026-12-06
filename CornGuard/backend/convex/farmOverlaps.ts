import { ConvexError, v } from "convex/values";
import { internal } from "./_generated/api";
import { Doc, Id } from "./_generated/dataModel";
import { mutation, query, MutationCtx, QueryCtx } from "./_generated/server";
import { requireAdmin, requireUser } from "./lib/access";
import { bboxOf, bboxesOverlap, overlapOf, type LatLng, type OverlapKind } from "./lib/farmOverlap";
import { logVerification } from "./lib/verificationLog";
import { scheduleRecompute } from "./barangayStats";

/**
 * Stage 4: overlapping farm boundaries. The server decides; the phone only warns early.
 *  - A new farm that overlaps a farm of ANOTHER owner is saved as "pending_review" (createFarm), its scans are
 *    held out of outbreak counts, and the owners are notified in neutral terms.
 *  - An overlap with the SAME owner's other farm is only reported back as a warning; nothing is stored or held.
 *  - An admin clears (the farm becomes normal and its scans are released) or rejects (with a reason) the farm.
 *  - Nothing here decides who owns the land. A registered boundary is not proof of ownership.
 */

export type Candidate = { farm: Doc<"farms">; overlapM2: number; kind: OverlapKind };

/**
 * Every farm whose boundary overlaps [boundary] (see lib/farmOverlap.ts), ignoring farms rejected on review and
 * farms without a boundary. Farms saved before this stage have no stored box, so the boundary is read here.
 * A full read of the farms table: fine at this scale, to be indexed (by_minLat) when the table grows.
 */
export async function findOverlaps(ctx: QueryCtx | MutationCtx, boundary: LatLng[]): Promise<Candidate[]> {
  const nb = bboxOf(boundary);
  const all = await ctx.db.query("farms").collect();
  const out: Candidate[] = [];
  for (const f of all) {
    if (f.reviewStatus === "rejected" || !f.boundary || f.boundary.length < 3) continue;
    if (!bboxesOverlap(nb, f.bbox ?? bboxOf(f.boundary))) continue;
    const r = overlapOf(boundary, f.boundary);
    if (r.kind) out.push({ farm: f, overlapM2: r.overlapM2, kind: r.kind });
  }
  return out;
}

/** Puts a notification in the recipient's list and sends it as a push (when the recipient has a device). */
async function notify(ctx: MutationCtx, recipientUserId: Id<"users">, type: string, title: string, message: string) {
  const notificationId = await ctx.db.insert("notifications", {
    recipientUserId, type, title, message, deliveryStatus: "pending",
  });
  await ctx.scheduler.runAfter(0, internal.push.sendNotification, { notificationId });
}

/**
 * Called by createFarm for a farm saved as pending: one open overlap row per other-owner farm, a neutral notice
 * to each affected owner (once per owner), and a notice to the registering farmer. Shows no other farmer's
 * name, identity or coordinates.
 */
export async function recordPendingOverlaps(
  ctx: MutationCtx,
  newFarm: { _id: Id<"farms">; ownerId: Id<"users">; name: string },
  crossOwner: Candidate[],
) {
  const now = Date.now();
  const notifiedOwners = new Set<string>();
  for (const c of crossOwner) {
    await ctx.db.insert("farmOverlaps", {
      newFarmId: newFarm._id,
      existingFarmId: c.farm._id,
      newOwnerId: newFarm.ownerId,
      existingOwnerId: c.farm.ownerId,
      overlapM2: c.overlapM2,
      kind: c.kind,
      status: "open",
      createdAt: now,
    });
    if (!notifiedOwners.has(c.farm.ownerId)) {
      notifiedOwners.add(c.farm.ownerId);
      await notify(
        ctx,
        c.farm.ownerId,
        "farm_overlap_owner",
        "A farm registration overlaps yours",
        `A new farm boundary was registered that overlaps part of your farm "${c.farm.name}". ` +
          "It is pending administrator review. This does not decide who owns the land.",
      );
    }
  }
  await notify(
    ctx,
    newFarm.ownerId,
    "farm_pending_registrant",
    "Your farm is pending review",
    `Your farm "${newFarm.name}" was saved as Pending Review because its boundary overlaps a registered farm boundary. ` +
      "An administrator will check it. This does not decide who owns the land.",
  );
}

/**
 * Warning for the phone, before saving. Counts only: no names, identities or places of the other farms.
 * Sign-in required; the server's own check at save time is what counts.
 */
export const checkFarmOverlap = query({
  args: { boundary: v.array(v.object({ lat: v.number(), lng: v.number() })) },
  handler: async (ctx, { boundary }) => {
    const me = await requireUser(ctx);
    if (boundary.length < 3) return { crossOwner: 0, sameOwner: 0 };
    const found = await findOverlaps(ctx, boundary);
    return {
      crossOwner: found.filter((c) => c.farm.ownerId !== me._id).length,
      sameOwner: found.filter((c) => c.farm.ownerId === me._id).length,
    };
  },
});

/**
 * Scans filed at a pending or rejected farm are released when the farm is cleared: each goes back to the status
 * it had before the hold (only if it was verified, the count is restored). Rejected farms keep their scans held.
 */
async function releaseFarmScans(ctx: MutationCtx, farmId: Id<"farms">, adminId: Id<"users">) {
  const records = await ctx.db.query("diagnosisRecords").withIndex("by_farm", (q) => q.eq("farmId", farmId)).collect();
  for (const r of records) {
    if (!r.heldFromStatus) continue;
    const restored = r.heldFromStatus;
    await ctx.db.patch(r._id, { verificationStatus: restored, heldFromStatus: undefined });
    // A person (the admin who cleared the farm) caused this, so the event names them.
    await logVerification(ctx, {
      targetType: "diagnosisRecord", targetId: r._id, fromStatus: "unverified", toStatus: restored,
      reason: "farm_review_cleared", actorId: adminId,
    });
    if (restored === "verified") await scheduleRecompute(ctx, r);
  }
}

/** Admin queue: farms waiting for review, with the overlaps found and the boundaries (for a map). */
export const listFarmOverlaps = query({
  args: {},
  handler: async (ctx) => {
    await requireAdmin(ctx);
    const pending = (await ctx.db.query("farms").collect()).filter((f) => f.reviewStatus === "pending_review");
    const rows = [];
    for (const f of pending) {
      const links = await ctx.db.query("farmOverlaps").withIndex("by_new", (q) => q.eq("newFarmId", f._id)).collect();
      const open = links.filter((l) => l.status === "open");
      const owner = await ctx.db.get(f.ownerId);
      const overlaps = [];
      for (const l of open) {
        const existing = await ctx.db.get(l.existingFarmId);
        const existingOwner = await ctx.db.get(l.existingOwnerId);
        overlaps.push({
          overlapId: l._id,
          kind: l.kind,
          overlapM2: l.overlapM2,
          existingFarm: existing ? { name: existing.name, boundary: existing.boundary ?? [], areaSqM: existing.areaSqM ?? null } : null,
          existingOwnerName: existingOwner?.name ?? "Farmer",
        });
      }
      rows.push({
        farmId: f._id,
        name: f.name,
        barangay: f.barangay,
        municipality: f.municipality,
        areaSqM: f.areaSqM ?? null,
        boundary: f.boundary ?? [],
        ownerName: owner?.name ?? "Farmer",
        registeredAt: f._creationTime,
        overlaps,
      });
    }
    return rows;
  },
});

/** Count for the admin sidebar: farms waiting for review. */
export const pendingFarmReviewCount = query({
  args: {},
  handler: async (ctx) => {
    await requireAdmin(ctx);
    return (await ctx.db.query("farms").collect()).filter((f) => f.reviewStatus === "pending_review").length;
  },
});

/**
 * Admin decision on a pending farm. "clear": the farm is normal again and its scans are released.
 * "reject": the farm stays hidden and its scans stay out of counts; the reason is required and shown to the farmer.
 * Nothing is deleted. Both sides get a neutral notice.
 */
export const resolveFarmOverlap = mutation({
  args: {
    farmId: v.string(),
    action: v.union(v.literal("clear"), v.literal("reject")),
    note: v.optional(v.string()),
  },
  handler: async (ctx, { farmId, action, note }) => {
    const admin = await requireAdmin(ctx);
    const id = ctx.db.normalizeId("farms", farmId);
    const farm = id ? await ctx.db.get(id) : null;
    if (!farm || farm.reviewStatus !== "pending_review") throw new ConvexError("This farm is not waiting for review.");
    const reason = note?.trim() ?? "";
    if (action === "reject" && reason.length < 10) {
      throw new ConvexError("Give the farmer a reason for rejecting (at least 10 characters).");
    }
    const now = Date.now();
    const links = await ctx.db.query("farmOverlaps").withIndex("by_new", (q) => q.eq("newFarmId", farm._id)).collect();
    const owners = new Set<string>();
    for (const l of links) {
      if (l.status !== "open") continue;
      await ctx.db.patch(l._id, {
        status: action === "clear" ? "cleared" : "rejected",
        resolvedBy: admin._id,
        resolvedAt: now,
      });
      owners.add(l.existingOwnerId);
    }
    if (action === "clear") {
      await ctx.db.patch(farm._id, { reviewStatus: undefined, reviewNote: undefined, reviewedBy: admin._id, reviewedAt: now });
      await releaseFarmScans(ctx, farm._id, admin._id);
      await notify(
        ctx,
        farm.ownerId,
        "farm_review_cleared",
        "Your farm has been checked",
        `Your farm "${farm.name}" has been reviewed and is now in use. This does not decide who owns the land.`,
      );
    } else {
      await ctx.db.patch(farm._id, { reviewStatus: "rejected", reviewNote: reason, reviewedBy: admin._id, reviewedAt: now });
      await notify(
        ctx,
        farm.ownerId,
        "farm_review_rejected",
        "Your farm was not accepted",
        `Your farm "${farm.name}" was reviewed and not accepted: ${reason} ` +
          "It is hidden from verified displays and its scans are not counted. This does not decide who owns the land.",
      );
    }
    for (const ownerId of owners) {
      if (ownerId === farm.ownerId) continue;
      await notify(
        ctx,
        ownerId as Id<"users">,
        "farm_overlap_closed",
        "An overlap review is complete",
        "A review of an overlapping farm registration is complete. Your farm was not changed. This does not decide who owns the land.",
      );
    }
    return { ok: true };
  },
});
