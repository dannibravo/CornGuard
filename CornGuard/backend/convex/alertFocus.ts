import { v } from "convex/values";
import { Doc, Id } from "./_generated/dataModel";
import { query } from "./_generated/server";
import { currentUserId } from "./lib/access";
import { alertDistanceM, usablePoint } from "./lib/alertDistance";
import { countsTowardOutbreaks } from "./lib/farmerVerification";
import { publicReporterName } from "./lib/mapPrivacy";
import { OUTBREAK_RULES } from "./lib/outbreakRules";
import { DISEASE_LABEL } from "./outbreakAlerts";

const DAY_MS = 24 * 60 * 60 * 1000;
/** Same as the map's markers (barangayStats.RECENT_MS): reports stay listed for 4 weeks. */
const RECENT_MS = 28 * DAY_MS;
const MAX_POINTS = 50;

/**
 * What the map shows when a farmer taps an outbreak alert (panel revision 3, D-17): the outbreak's
 * barangay and level, the verified reports behind it (points to mark), and the latest one with its
 * photo, disease, AI confidence, date and the reporter's profile name.
 *
 * Signed-in users only, and only for a CONFIRMED outbreak (a pending one is never shown to farmers).
 * Privacy (lib/mapPrivacy.ts, widened by D-17): the latest report's photo is shown to signed-in
 * farmers here; the reporter's name follows the map rule (profile name only, never email, phone or
 * account id), and a farm is named only when it is a walked farm, which the map already shows by name.
 * Returns null when the outbreak can't be shown; the app then just opens the map.
 */
export const forOutbreak = query({
  args: { outbreakId: v.string() },
  handler: async (ctx, { outbreakId }) => {
    if (!(await currentUserId(ctx))) return null;
    const id = ctx.db.normalizeId("outbreaks", outbreakId);
    const outbreak = id ? await ctx.db.get(id) : null;
    if (!outbreak || outbreak.status !== "confirmed") return null;
    const { barangay, municipality, diseaseCode } = outbreak;

    const now = Date.now();
    const windowStart = now - OUTBREAK_RULES.windowDays * DAY_MS;
    const records = await ctx.db.query("diagnosisRecords")
      .withIndex("by_area_disease_status_time", (q) => q.eq("barangay", barangay).eq("municipality", municipality)
        .eq("diseaseCode", diseaseCode).eq("verificationStatus", "verified").gte("capturedAt", now - RECENT_MS))
      .order("desc")
      .take(300);

    const users = new Map<Id<"users">, Doc<"users"> | null>();
    const userOf = async (uid: Id<"users">) => {
      if (!users.has(uid)) users.set(uid, await ctx.db.get(uid));
      return users.get(uid)!;
    };
    const points: { latitude: number; longitude: number; capturedAt: number; active: boolean }[] = [];
    let latest: Doc<"diagnosisRecords"> | null = null;
    for (const r of records) {
      if (r.localId.startsWith("seedbase-")) continue; // seeded baseline history, not a report
      if (!countsTowardOutbreaks(await userOf(r.userId))) continue;
      const p = usablePoint(r.latitude, r.longitude);
      if (!p) continue;
      if (!latest) latest = r; // newest first
      if (points.length < MAX_POINTS) {
        points.push({ latitude: p.lat, longitude: p.lng, capturedAt: r.capturedAt, active: r.capturedAt >= windowStart });
      }
    }

    let latestOut = null;
    if (latest) {
      const farm = latest.farmId ? await ctx.db.get(latest.farmId) : null;
      const walked = !!farm && (farm.boundary?.length ?? 0) >= 3 && farm.reviewStatus === undefined;
      latestOut = {
        latitude: latest.latitude!,
        longitude: latest.longitude!,
        capturedAt: latest.capturedAt,
        confidence: latest.confidence,
        reporterName: publicReporterName(await userOf(latest.userId)),
        imageUrl: latest.imageId ? await ctx.storage.getUrl(latest.imageId) : null,
        farmName: walked ? farm!.name : null,
        verifiedBy: latest.verifiedBy ? "admin" : "auto",
      };
    }
    const stats = await ctx.db.query("barangayDiseaseStats").withIndex("by_area_disease", (q) =>
      q.eq("barangay", barangay).eq("municipality", municipality).eq("diseaseCode", diseaseCode)).unique();

    return {
      outbreakId: outbreak._id,
      barangay,
      municipality,
      diseaseCode,
      disease: DISEASE_LABEL[diseaseCode] ?? diseaseCode,
      level: outbreak.level,
      confirmedAt: outbreak.confirmedAt ?? outbreak.reviewedAt ?? outbreak.declaredAt,
      farmsThisWeek: stats?.distinctFarms ?? null,
      alertDistanceKm: alertDistanceM(diseaseCode) / 1000,
      reports: points,
      latest: latestOut,
    };
  },
});
