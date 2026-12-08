/**
 * Who receives a CONFIRMED outbreak alert: farmers whose farm is near the reports behind it, not every
 * farmer in the barangay (panel revision 2, decision gate D-16, 2026-12-08). Pure functions with no
 * Convex imports, so they can be unit-tested (scripts/alert-distance.test.mts). Used by
 * outbreakAlerts.recipientsFor.
 *
 * The rule:
 * - An alert is still sent only after an admin confirms the outbreak (lib/outbreakValidation.ts).
 * - Sources: the locations of the verified reports of that disease in that barangay in the current 7
 *   days (a report shared from a farm sits at the farm's pin; diagnosisRecords.share).
 * - A farmer with at least one farm that has a location is alerted when one of their farms is within
 *   the disease's alert distance of a source (distance to the farm's walked boundary, 0 inside it, or
 *   to its pin). The message names that farm and the distance.
 * - A farmer with no located farm keeps the earlier rule: alerted when their profile barangay is the
 *   outbreak barangay or a bordering one. So nobody who registered no farm loses alerts.
 * - With no located source at all (older reports without coordinates), everyone falls back to the
 *   barangay rule.
 */

/**
 * DEVELOPMENT VALUES pending expert approval (D-16, same status as the D-07 outbreak values). Change
 * them here only, and record the approving expert in docs/OUTBREAK_ALERT_TRIGGER.md.
 *
 * No published study gives a farm-to-farm distance for these diseases (CORN_LEAF_DISEASE_RESEARCH.md
 * §2.4, §3.3, §4.2). The extension sources say Northern Leaf Blight and Gray Leaf Spot spread by rain
 * splash and wind to neighbouring plants and fields, while common rust spores ride the wind, sometimes
 * over long distances. A median Bukidnon barangay is 12.8 km² (about 4 km across, from the bundled
 * boundary file). So: 2 km (about half a barangay, the neighbouring fields) for the two residue-borne
 * diseases, and 5 km (about a barangay and its edges) for the wind-borne rust.
 */
export const ALERT_DISTANCE_KM: Readonly<Record<string, number>> = {
  northern_leaf_blight: 2,
  gray_leaf_spot: 2,
  common_rust: 5,
};
/** For a disease code without its own value (none today): the widest one, so nobody is left out. */
export const DEFAULT_ALERT_DISTANCE_KM = 5;

export function alertDistanceM(diseaseCode: string): number {
  return (ALERT_DISTANCE_KM[diseaseCode] ?? DEFAULT_ALERT_DISTANCE_KM) * 1000;
}

export type LatLng = { lat: number; lng: number };
export type FarmShape = {
  name: string;
  latitude?: number | null;
  longitude?: number | null;
  boundary?: LatLng[] | null;
};

const EARTH_RADIUS_M = 6371008.8;
const rad = (deg: number) => (deg * Math.PI) / 180;

/** A usable map point, or null for missing, non-finite or (0, 0) ("no fix" on some phones). */
export function usablePoint(lat?: number | null, lng?: number | null): LatLng | null {
  if (lat == null || lng == null || !Number.isFinite(lat) || !Number.isFinite(lng)) return null;
  if (lat === 0 && lng === 0) return null;
  return { lat, lng };
}

export function haversineM(a: LatLng, b: LatLng): number {
  const dLat = rad(b.lat - a.lat);
  const dLng = rad(b.lng - a.lng);
  const h = Math.sin(dLat / 2) ** 2 + Math.cos(rad(a.lat)) * Math.cos(rad(b.lat)) * Math.sin(dLng / 2) ** 2;
  return 2 * EARTH_RADIUS_M * Math.asin(Math.min(1, Math.sqrt(h)));
}

function inRing(p: LatLng, ring: LatLng[]): boolean {
  let inside = false;
  for (let i = 0, j = ring.length - 1; i < ring.length; j = i++) {
    const a = ring[i], b = ring[j];
    if ((a.lat > p.lat) !== (b.lat > p.lat) && p.lng < ((b.lng - a.lng) * (p.lat - a.lat)) / (b.lat - a.lat) + a.lng) {
      inside = !inside;
    }
  }
  return inside;
}

/** Shortest distance from a point to a closed ring's edges, in metres (local flat projection; farms are small). */
function distanceToRingM(p: LatLng, ring: LatLng[]): number {
  const mx = rad(1) * EARTH_RADIUS_M * Math.cos(rad(p.lat));
  const my = rad(1) * EARTH_RADIUS_M;
  let best = Infinity;
  for (let i = 0; i < ring.length; i++) {
    const a = ring[i], b = ring[(i + 1) % ring.length];
    const ax = (a.lng - p.lng) * mx, ay = (a.lat - p.lat) * my;
    const bx = (b.lng - p.lng) * mx, by = (b.lat - p.lat) * my;
    const dx = bx - ax, dy = by - ay;
    const len2 = dx * dx + dy * dy;
    const t = len2 === 0 ? 0 : Math.max(0, Math.min(1, -(ax * dx + ay * dy) / len2));
    best = Math.min(best, Math.hypot(ax + t * dx, ay + t * dy));
  }
  return best;
}

/**
 * Distance in metres from a point to a farm: to its walked boundary (0 when inside), else to its pin.
 * Null when the farm has no usable location.
 */
export function distanceToFarmM(p: LatLng, farm: FarmShape): number | null {
  const ring = (farm.boundary ?? []).filter((q) => usablePoint(q.lat, q.lng) !== null);
  if (ring.length >= 3) return inRing(p, ring) ? 0 : distanceToRingM(p, ring);
  const pin = usablePoint(farm.latitude, farm.longitude);
  return pin ? haversineM(p, pin) : null;
}

export function hasLocation(farm: FarmShape): boolean {
  return (farm.boundary?.length ?? 0) >= 3 || usablePoint(farm.latitude, farm.longitude) !== null;
}

/** One farmer who could receive the alert. */
export type AlertCandidate<Id extends string = string> = {
  userId: Id;
  farms: FarmShape[];
  /** Profile barangay is the outbreak barangay or a bordering one (the earlier rule). */
  inAlertArea: boolean;
};

/** Why a farmer is alerted: a farm within the distance (nearest one named), or the barangay rule. */
export type AlertReason =
  | { kind: "farm"; farmName: string; distanceM: number }
  | { kind: "area" };

/**
 * The farmers to alert, each with the reason. See the rule at the top of this file. [distanceM] is
 * alertDistanceM(diseaseCode).
 */
export function chooseRecipients<Id extends string>(
  { sources, distanceM, candidates }: { sources: LatLng[]; distanceM: number; candidates: AlertCandidate<Id>[] },
): { userId: Id; reason: AlertReason }[] {
  const points = sources.filter((s) => usablePoint(s.lat, s.lng) !== null);
  const out: { userId: Id; reason: AlertReason }[] = [];
  for (const c of candidates) {
    const located = c.farms.filter(hasLocation);
    if (points.length === 0 || located.length === 0) {
      if (c.inAlertArea) out.push({ userId: c.userId, reason: { kind: "area" } });
      continue;
    }
    let nearest: { farmName: string; distanceM: number } | null = null;
    for (const farm of located) {
      for (const p of points) {
        const d = distanceToFarmM(p, farm);
        if (d !== null && (nearest === null || d < nearest.distanceM)) nearest = { farmName: farm.name, distanceM: d };
      }
    }
    if (nearest && nearest.distanceM <= distanceM) out.push({ userId: c.userId, reason: { kind: "farm", ...nearest } });
  }
  return out;
}

/** "350 m" / "1.2 km" / "on your farm", for the alert text. */
export function distanceText(distanceM: number): string {
  if (distanceM < 1) return "on your farm";
  if (distanceM < 1000) return `${Math.max(10, Math.round(distanceM / 10) * 10)} m from your farm`;
  return `${(distanceM / 1000).toFixed(1)} km from your farm`;
}
