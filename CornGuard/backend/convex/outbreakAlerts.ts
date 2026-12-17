import { v } from "convex/values";
import { internal } from "./_generated/api";
import { Doc, Id } from "./_generated/dataModel";
import { MutationCtx, QueryCtx, internalMutation, internalQuery } from "./_generated/server";
import { TEST_DOMAINS } from "./emailOtp";
import { BARANGAY_NEIGHBORS } from "./barangayNeighbors";
import {
  confirmedLevel, displayTier, nextPendingAction, validationState,
  type AlertLevel, type OutbreakDecision,
} from "./lib/outbreakValidation";
import { OUTBREAK_RULES, type OutbreakTier } from "./lib/outbreakRules";
import { countsTowardOutbreaks } from "./lib/farmerVerification";
import {
  alertDistanceM, chooseRecipients, distanceText, usablePoint, type AlertReason, type LatLng,
} from "./lib/alertDistance";

export type { AlertLevel };

/**
 * Disease-level alerts, validated by an admin before anything is announced (instructor requirement):
 *  - a barangay + disease rising to MODERATE (2x its baseline) or SEVERE (3x) is only a potential
 *    outbreak: barangayStats.recompute calls raisePending, which opens (or updates) a "pending" row
 *    and emails the admins. No farmer is notified, and the maps show the area as "Under review"
 *    instead of its level (barangayStats.getAllStats caps the level at what an admin confirmed);
 *  - an admin reviews it on the admin site (admin.outbreakReview) and confirms or rejects it
 *    (admin.approveOutbreak / admin.rejectOutbreak, with the reviewer, time and remarks recorded);
 *  - only a confirmed one is shown at its level and sent to farmers (sendOutbreak), once:
 *    MODERATE as an awareness notice ("disease_awareness"), SEVERE as an outbreak warning
 *    ("outbreak_alert").
 * The rules (one open review per barangay + disease that follows its level, 14-day confirmation,
 * 14-day hold after a rejection unless more farms report) are in lib/outbreakValidation.ts.
 * Report-level validation still happens first: only verified reports count toward a level
 * (panel requirement D-07).
 *
 * Recipients (D-16, lib/alertDistance.ts): active farmers with a farm within the disease's alert
 * distance (2 km for Northern Leaf Blight and Gray Leaf Spot, 5 km for Common Rust) of a verified
 * report behind the outbreak; the message names their nearest farm and how far it is. A farmer with
 * no located farm keeps the barangay rule: their profile is in that barangay or one that borders it
 * (BARANGAY_NEIGHBORS, generated from the boundary map, so it includes border barangays of the next
 * town). Profiles hold free-typed names ("Valencia") while outbreaks use the boundary file's
 * official ones ("City of Valencia"), so both sides are compared in a normalised form.
 *
 * Each notification carries its outbreakId, so tapping it opens the map on that outbreak
 * (alertFocus.ts, D-17).
 */

/**
 * The fixed message for each level; disease, place, how close it is to the farmer, confirmation date
 * and precautions are filled in. `near` is "1.2 km from your farm (North field)" or, for a farmer with
 * no located farm, "in or near your barangay". SEVERE says "potential outbreak": an admin has checked
 * the reports, but an official declaration belongs to the Department of Agriculture.
 */
const TEMPLATES: Record<AlertLevel, {
  type: string;
  title: (disease: string, barangay: string) => string;
  message: (disease: string, area: string, near: string) => string;
  reviewed: (date: string) => string;
}> = {
  moderate: {
    type: "disease_awareness",
    title: (disease, barangay) => `Confirmed: ${disease} cases rising in ${barangay}`,
    message: (disease, area, near) =>
      `More corn farms than usual in ${area} have reported ${disease}, ${near}. Check your field.`,
    reviewed: (date) => `Confirmed by CornGuard admins on ${date}.`,
  },
  severe: {
    type: "outbreak_alert",
    title: (disease, barangay) => `Potential outbreak: ${disease} in ${barangay}`,
    message: (disease, area, near) =>
      `A potential ${disease} outbreak was found in ${area}, ${near}. Inspect your crops and take precautions.`,
    reviewed: (date) => `Reports checked by CornGuard admins on ${date}. Not an official DA declaration.`,
  },
};

/** How close the outbreak is, for one recipient (see TEMPLATES). */
function nearText(reason: AlertReason): string {
  return reason.kind === "farm"
    ? `${distanceText(reason.distanceM)} (${reason.farmName})`
    : "in or near your barangay";
}

/** "Dec 4, 2026" in Philippine time. */
export const phDate = (ms: number) =>
  new Date(ms).toLocaleDateString("en-US", { timeZone: "Asia/Manila", month: "short", day: "numeric", year: "numeric" });

/** The first one or two sentences of the disease's prevention steps (treatment guides), for the alert. */
async function precautionsFor(ctx: QueryCtx, diseaseCode: string): Promise<string | null> {
  const guide = await ctx.db.query("diseaseReferences").withIndex("by_code", (q) => q.eq("diseaseCode", diseaseCode)).unique();
  const text = guide?.preventionSteps.replace(/^\s*(\d+[.)]|[-•*])\s*/gm, "").replace(/\s+/g, " ").trim();
  if (!text) return null;
  const sentences = text.match(/[^.!?]+[.!?]+/g) ?? [text];
  let out = "";
  for (const sentence of sentences) {
    if (out && (out + sentence).length > 220) break;
    out += sentence;
  }
  return out.trim();
}

export const toDecision = (o: Doc<"outbreaks">): OutbreakDecision => ({
  id: o._id, status: o.status, level: o.level,
  confirmedAt: o.confirmedAt, reviewedAt: o.reviewedAt, farmsAtReview: o.farmsAtReview,
});

/** Outbreak rows of one barangay + disease, as the validation rules read them. */
export async function decisionsFor(ctx: QueryCtx, barangay: string, municipality: string, diseaseCode: string) {
  const rows = await ctx.db.query("outbreaks")
    .withIndex("by_area_disease", (q) => q.eq("barangay", barangay).eq("municipality", municipality).eq("diseaseCode", diseaseCode))
    .collect();
  // CLI test alerts ("manual") are not admin decisions.
  return rows.filter((o) => o.source === "automatic").map(toDecision);
}

/**
 * For the maps: the level each barangay + disease may show (capped at what an admin confirmed) and
 * whether it is under review.
 */
export async function validationIndex(ctx: QueryCtx) {
  const now = Date.now();
  const byKey = new Map<string, OutbreakDecision[]>();
  for (const o of await ctx.db.query("outbreaks").collect()) {
    if (o.source !== "automatic") continue; // CLI test alerts are not admin decisions
    const key = `${o.barangay}||${o.municipality}||${o.diseaseCode}`;
    byKey.set(key, [...(byKey.get(key) ?? []), toDecision(o)]);
  }
  return (barangay: string, municipality: string, diseaseCode: string, computed: OutbreakTier) => {
    const rows = byKey.get(`${barangay}||${municipality}||${diseaseCode}`) ?? [];
    const confirmed = confirmedLevel(rows, now);
    const pending = rows.find((r) => r.status === "pending");
    return {
      tier: displayTier(computed, confirmed),
      validation: validationState(computed, confirmed, !!pending),
      pendingLevel: pending?.level ?? null,
    };
  };
}

export const DISEASE_LABEL: Record<string, string> = {
  northern_leaf_blight: "Northern Leaf Blight",
  common_rust: "Common Rust",
  gray_leaf_spot: "Gray Leaf Spot",
};

const clean = (s: string) =>
  s.toLowerCase().replace(/\(pob\.?\)|\(capital\)/g, " ").replace(/[^a-z0-9ñ]+/g, " ").trim();

const normalizeMunicipality = (s: string) =>
  clean(s).replace(/^city of /, "").replace(/ city$/, "").trim();

/** Normalised "barangay|municipality" key used to match profiles against boundary names. */
export const areaKey = (barangay: string, municipality: string) =>
  `${clean(barangay)}|${normalizeMunicipality(municipality)}`;

/** True if the barangay exists in the bundled Bukidnon boundaries. */
export const isKnownBarangay = (barangay: string, municipality: string) =>
  `${barangay}||${municipality}` in BARANGAY_NEIGHBORS;

/** Joins disease names: "A", "A and B", "A, B and C". */
export function diseaseList(codes: string[]) {
  const names = codes.map((c) => DISEASE_LABEL[c] ?? c);
  return names.length <= 1 ? names.join("") : `${names.slice(0, -1).join(", ")} and ${names[names.length - 1]}`;
}

/**
 * Where the outbreak's evidence is: the locations of the verified reports of this disease in this
 * barangay in the current 7 days, from farmers who count toward outbreaks (the same reports that
 * raised the level). A report shared from a farm sits at the farm's pin. Seeded baseline history is
 * left out, as on the map.
 */
export async function outbreakSources(ctx: QueryCtx, barangay: string, municipality: string, diseaseCode: string) {
  const since = Date.now() - OUTBREAK_RULES.windowDays * 24 * 60 * 60 * 1000;
  const records = await ctx.db.query("diagnosisRecords")
    .withIndex("by_area_disease_status_time", (q) => q.eq("barangay", barangay).eq("municipality", municipality)
      .eq("diseaseCode", diseaseCode).eq("verificationStatus", "verified").gte("capturedAt", since))
    .take(500);
  const counts = new Map<Id<"users">, boolean>();
  const sources: LatLng[] = [];
  for (const r of records) {
    if (r.localId.startsWith("seedbase-")) continue;
    if (!counts.has(r.userId)) counts.set(r.userId, countsTowardOutbreaks(await ctx.db.get(r.userId)));
    if (!counts.get(r.userId)) continue;
    const p = usablePoint(r.latitude, r.longitude);
    if (p) sources.push(p);
  }
  return sources;
}

/**
 * Who is alerted about a confirmed outbreak, and why (D-16, lib/alertDistance.ts): farmers with a farm
 * within the disease's alert distance of the outbreak's reports, plus farmers with no located farm whose
 * profile is in the barangay or a bordering one. `withDevice` are those who can receive a push.
 */
export async function recipientsFor(ctx: QueryCtx, barangay: string, municipality: string, diseaseCode: string) {
  const neighbours = BARANGAY_NEIGHBORS[`${barangay}||${municipality}`] ?? [];
  const targets = new Set([
    areaKey(barangay, municipality),
    ...neighbours.map((key) => {
      const [b, m] = key.split("||");
      return areaKey(b, m);
    }),
  ]);
  // Full scans: the user and farm tables are small, and matching needs the normalised names anyway.
  const users = (await ctx.db.query("users").collect()).filter((u) => u.accountStatus !== "suspended");
  const farmsByOwner = new Map<Id<"users">, Doc<"farms">[]>();
  for (const f of await ctx.db.query("farms").take(5000)) {
    if (f.reviewStatus === "rejected") continue; // not accepted as the farmer's farm
    farmsByOwner.set(f.ownerId, [...(farmsByOwner.get(f.ownerId) ?? []), f]);
  }
  const sources = await outbreakSources(ctx, barangay, municipality, diseaseCode);
  const chosen = chooseRecipients({
    sources,
    distanceM: alertDistanceM(diseaseCode),
    candidates: users.map((u) => ({
      userId: u._id,
      farms: (farmsByOwner.get(u._id) ?? []).map((f) => ({
        name: f.name, latitude: f.latitude, longitude: f.longitude, boundary: f.boundary,
      })),
      inAlertArea: !!u.barangay && targets.has(areaKey(u.barangay, u.municipality ?? "")),
    })),
  });
  const withDevice: { user: Id<"users">; reason: AlertReason }[] = [];
  for (const { userId, reason } of chosen) {
    const devices = await ctx.db
      .query("deviceTokens")
      .withIndex("by_user", (q) => q.eq("userId", userId))
      .collect();
    if (devices.some((d) => d.active)) withDevice.push({ user: userId, reason });
  }
  return { nearby: chosen, withDevice, sources: sources.length };
}

/** The numbers behind a review, stored on it as `trigger` (the stats row keeps rolling afterwards). */
export type AlertSnapshot = {
  farms: number; farmers: number; baselineFarms: number; threshold: number; monitoringStatus: string; baselineSource?: string;
};

/**
 * Called by barangayStats.recompute on every recompute of a barangay + disease. Opens a review when
 * the level rises above what an admin confirmed, keeps an open review at the current level, or
 * expires it when the level drops back to Mild. Never notifies farmers.
 */
export async function raisePending(
  ctx: MutationCtx,
  { barangay, municipality, diseaseCode, tier, farms, snapshotFor }: {
    barangay: string; municipality: string; diseaseCode: string; tier: OutbreakTier; farms: number;
    snapshotFor: (level: AlertLevel) => AlertSnapshot;
  },
) {
  const rows = await decisionsFor(ctx, barangay, municipality, diseaseCode);
  const action = nextPendingAction({ computedTier: tier, farms, rows, now: Date.now() });
  if (action.kind === "none") return;
  if (action.kind === "expire") {
    await ctx.db.patch(action.id as Id<"outbreaks">, { status: "expired" });
    return;
  }
  const trigger = [{ diseaseCode, ...snapshotFor(action.level) }];
  if (action.kind === "update") {
    const id = action.id as Id<"outbreaks">;
    const before = await ctx.db.get(id);
    await ctx.db.patch(id, { level: action.level, trigger });
    // An upgrade to Severe is news for the reviewers; a downgrade isn't.
    if (action.level === "severe" && before?.level !== "severe") await emailReviewers(ctx, id);
    return;
  }
  const outbreakId = await ctx.db.insert("outbreaks", {
    barangay, municipality, diseaseCode, diseaseCodes: [diseaseCode], level: action.level,
    status: "pending", source: "automatic", declaredAt: Date.now(), trigger,
  });
  await emailReviewers(ctx, outbreakId);
}

async function emailReviewers(ctx: MutationCtx, outbreakId: Id<"outbreaks">) {
  await ctx.scheduler.runAfter(0, internal.sendEmail.sendOutbreakReview, { outbreakId });
}

/** Test cleanup (CLI only): `npx convex run outbreakAlerts:deleteOutbreaks "{outbreakIds:[...]}"`. */
export const deleteOutbreaks = internalMutation({
  args: { outbreakIds: v.array(v.string()) },
  handler: async (ctx, { outbreakIds }) => {
    for (const raw of outbreakIds) {
      const id = ctx.db.normalizeId("outbreaks", raw);
      if (id && (await ctx.db.get(id))) await ctx.db.delete(id);
    }
  },
});

/**
 * Notifies the farmers near a CONFIRMED outbreak (recipientsFor: farms within the alert distance, else
 * the barangay rule), using its level's template, how close it is to each farmer's farm, the
 * confirmation date and the disease's precautions. Scheduled by admin.approveOutbreak (and
 * devAccounts.sendTestAlert). Runs at most once per outbreak: `announcedAt` is set here, and a second
 * call does nothing.
 */
export const sendOutbreak = internalMutation({
  args: { outbreakId: v.id("outbreaks") },
  handler: async (ctx, { outbreakId }) => {
    const outbreak = await ctx.db.get(outbreakId);
    if (!outbreak || outbreak.status !== "confirmed" || outbreak.announcedAt !== undefined) return;
    const { barangay, municipality, diseaseCode, level } = outbreak;
    const template = TEMPLATES[level];
    const { nearby, withDevice, sources } = await recipientsFor(ctx, barangay, municipality, diseaseCode);

    const disease = DISEASE_LABEL[diseaseCode] ?? diseaseCode;
    const area = `${barangay}, ${municipality}`;
    const title = template.title(disease, barangay);
    const precautions = await precautionsFor(ctx, diseaseCode);
    const messageFor = (reason: AlertReason) => outbreak.message?.trim() || [
      template.message(disease, area, nearText(reason)),
      template.reviewed(phDate(outbreak.confirmedAt ?? Date.now())),
      "Tap to see the reports on the map.",
      precautions ? `Precautions: ${precautions}` : null,
      "Open CornGuard > Guides for the full steps.",
    ].filter(Boolean).join(" ");
    for (const { user, reason } of withDevice) {
      const notificationId: Id<"notifications"> = await ctx.db.insert("notifications", {
        recipientUserId: user,
        type: template.type,
        title,
        message: messageFor(reason),
        diseaseCode,
        outbreakId,
        deliveryStatus: "pending",
      });
      await ctx.scheduler.runAfter(0, internal.push.sendNotification, { notificationId });
    }
    await ctx.db.patch(outbreakId, { recipientsNotified: withDevice.length, announcedAt: Date.now() });
    const byFarm = nearby.filter((r) => r.reason.kind === "farm").length;
    console.log(`${level} outbreak confirmed: ${disease} in ${area} (${sources} located report(s), ` +
      `${alertDistanceM(diseaseCode) / 1000} km) -> ${byFarm} farmer(s) with a farm in range, ` +
      `${nearby.length - byFarm} by barangay, ${withDevice.length} notified`);
  },
});

/** Data for the "needs review" email to admins (sendEmail.sendOutbreakReview). */
export const reviewEmailData = internalQuery({
  args: { outbreakId: v.id("outbreaks") },
  handler: async (ctx, { outbreakId }) => {
    const o = await ctx.db.get(outbreakId);
    if (!o || o.status !== "pending") return null;
    const admins = (await ctx.db.query("users").collect())
      .filter((u) => u.role === "admin" && u.accountStatus !== "suspended" && !!u.email)
      .map((u) => u.email!.toLowerCase())
      // Demo / test addresses can't receive mail.
      .filter((e) => !TEST_DOMAINS.includes(e.split("@")[1] ?? ""));
    const t = o.trigger?.[0];
    return {
      admins,
      disease: DISEASE_LABEL[o.diseaseCode] ?? o.diseaseCode,
      barangay: o.barangay,
      municipality: o.municipality,
      level: o.level,
      detectedAt: phDate(o.declaredAt),
      farms: t?.farms ?? null,
      farmers: t?.farmers ?? null,
      baselineFarms: t?.baselineFarms ?? null,
      threshold: t?.threshold ?? null,
    };
  },
});
