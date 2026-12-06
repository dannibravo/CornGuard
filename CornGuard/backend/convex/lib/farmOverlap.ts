/**
 * Farm boundary overlap (Stage 4). Pure functions, no database types, so they are unit-tested directly
 * (scripts/farm-overlap.test.mts). The phone's copy (android/.../location/FarmOverlap.kt) mirrors this
 * file exactly. KEEP IN SYNC. The server is authoritative; the phone's check is only an early warning.
 *
 * How it decides: both boundaries are projected to metres around the first farm. The overlap is the area
 * of points that lie inside BOTH farms and at least TOLERANCE_M away from either boundary. That rule means:
 *  - GPS jitter and shared edges (a sliver no more than about 1 m wide) produce no overlap;
 *  - a real overlap counts even when it is narrow, as long as it is at least about 2 m wide and its
 *    area reaches MIN_OVERLAP_M2. (A strip narrower than about 2 m is indistinguishable from GPS noise.)
 */

export type LatLng = { lat: number; lng: number };
export type Bbox = { minLat: number; maxLat: number; minLng: number; maxLng: number };
export type OverlapKind = "partial" | "contained" | "contains" | "same_area";
export type OverlapResult = { overlapM2: number; kind: OverlapKind | null };

/** A point closer than this to a boundary is treated as on the boundary (GPS noise, shared edges). */
export const TOLERANCE_M = 1;
/** Overlaps with less deep area than this are not flagged. */
export const MIN_OVERLAP_M2 = 10;
/** Share of a farm's area the overlap must cover before it counts as one farm lying inside the other. */
const CONTAIN_SHARE = 0.75;
/** Boundaries are simplified by at most this much before comparing, which keeps the check fast. */
const SIMPLIFY_M = 0.3;
/** The sampling grid never exceeds this many points, so a large farm can't make the check slow. */
const MAX_SAMPLES = 50_000;
const M_PER_DEG_LAT = 111_320;

export function bboxOf(points: LatLng[]): Bbox {
  let minLat = Infinity, maxLat = -Infinity, minLng = Infinity, maxLng = -Infinity;
  for (const p of points) {
    minLat = Math.min(minLat, p.lat);
    maxLat = Math.max(maxLat, p.lat);
    minLng = Math.min(minLng, p.lng);
    maxLng = Math.max(maxLng, p.lng);
  }
  return { minLat, maxLat, minLng, maxLng };
}

/** True when the two boxes share any area (touching edges count as touching). */
export function bboxesOverlap(a: Bbox, b: Bbox): boolean {
  return a.minLat <= b.maxLat && b.minLat <= a.maxLat && a.minLng <= b.maxLng && b.minLng <= a.maxLng;
}

type XY = { x: number; y: number };

function project(points: LatLng[], origin: LatLng): XY[] {
  const cosLat = Math.cos((origin.lat * Math.PI) / 180);
  return points.map((p) => ({
    x: (p.lng - origin.lng) * cosLat * M_PER_DEG_LAT,
    y: (p.lat - origin.lat) * M_PER_DEG_LAT,
  }));
}

function ringArea(ring: XY[]): number {
  let sum = 0;
  for (let i = 0; i < ring.length; i++) {
    const a = ring[i], b = ring[(i + 1) % ring.length];
    sum += a.x * b.y - b.x * a.y;
  }
  return Math.abs(sum) / 2;
}

function distToSegment(p: XY, a: XY, b: XY): number {
  const dx = b.x - a.x, dy = b.y - a.y;
  const len2 = dx * dx + dy * dy;
  let t = len2 === 0 ? 0 : ((p.x - a.x) * dx + (p.y - a.y) * dy) / len2;
  t = Math.max(0, Math.min(1, t));
  const ex = a.x + t * dx - p.x, ey = a.y + t * dy - p.y;
  return Math.sqrt(ex * ex + ey * ey);
}

function distToRing(p: XY, ring: XY[]): number {
  let best = Infinity;
  for (let i = 0; i < ring.length; i++) {
    best = Math.min(best, distToSegment(p, ring[i], ring[(i + 1) % ring.length]));
  }
  return best;
}

/** Ray casting. Points exactly on the boundary may go either way; the tolerance keeps them out of the overlap. */
function insideRing(p: XY, ring: XY[]): boolean {
  let inside = false;
  for (let i = 0, j = ring.length - 1; i < ring.length; j = i++) {
    const a = ring[i], b = ring[j];
    if ((a.y > p.y) !== (b.y > p.y) && p.x < ((b.x - a.x) * (p.y - a.y)) / (b.y - a.y) + a.x) {
      inside = !inside;
    }
  }
  return inside;
}

/** Douglas-Peucker simplification of a closed ring, within [tolerance] metres. Keeps at least 3 points. */
function simplifyRing(ring: XY[], tolerance: number): XY[] {
  if (ring.length <= 3) return ring;
  const closed = [...ring, ring[0]];
  const keep = new Array<boolean>(closed.length).fill(false);
  keep[0] = true;
  keep[closed.length - 1] = true;
  const stack: Array<[number, number]> = [[0, closed.length - 1]];
  while (stack.length) {
    const [s, e] = stack.pop()!;
    let maxD = 0, idx = -1;
    for (let i = s + 1; i < e; i++) {
      const d = distToSegment(closed[i], closed[s], closed[e]);
      if (d > maxD) { maxD = d; idx = i; }
    }
    if (idx !== -1 && maxD > tolerance) {
      keep[idx] = true;
      stack.push([s, idx], [idx, e]);
    }
  }
  const out = closed.filter((_, i) => keep[i]).slice(0, -1);
  return out.length >= 3 ? out : ring;
}

/**
 * How two farm boundaries overlap. [newFarm] is the farm being registered, [existing] the one already
 * on the map. kind "contained" means the new farm lies inside the existing one; "contains" the reverse.
 * Returns overlapM2 = 0 and kind = null when the overlap is below MIN_OVERLAP_M2 (edge contact, GPS noise).
 */
export function overlapOf(newFarm: LatLng[], existing: LatLng[]): OverlapResult {
  if (newFarm.length < 3 || existing.length < 3) return { overlapM2: 0, kind: null };
  const origin = { lat: newFarm[0].lat, lng: newFarm[0].lng };
  const a = simplifyRing(project(newFarm, origin), SIMPLIFY_M);
  const b = simplifyRing(project(existing, origin), SIMPLIFY_M);

  const ax0 = Math.min(...a.map((p) => p.x)), ax1 = Math.max(...a.map((p) => p.x));
  const ay0 = Math.min(...a.map((p) => p.y)), ay1 = Math.max(...a.map((p) => p.y));
  const bx0 = Math.min(...b.map((p) => p.x)), bx1 = Math.max(...b.map((p) => p.x));
  const by0 = Math.min(...b.map((p) => p.y)), by1 = Math.max(...b.map((p) => p.y));
  const x0 = Math.max(ax0, bx0), x1 = Math.min(ax1, bx1);
  const y0 = Math.max(ay0, by0), y1 = Math.min(ay1, by1);
  if (x1 <= x0 || y1 <= y0) return { overlapM2: 0, kind: null };

  // Sampling grid over the shared box, coarse enough to stay within MAX_SAMPLES.
  const step = Math.max(0.5, Math.sqrt(((x1 - x0) * (y1 - y0)) / MAX_SAMPLES));
  let deep = 0;
  for (let x = x0 + step / 2; x < x1; x += step) {
    for (let y = y0 + step / 2; y < y1; y += step) {
      const p = { x, y };
      if (!insideRing(p, a) || !insideRing(p, b)) continue;
      if (distToRing(p, a) < TOLERANCE_M || distToRing(p, b) < TOLERANCE_M) continue;
      deep++;
    }
  }
  const overlapM2 = deep * step * step;
  if (overlapM2 < MIN_OVERLAP_M2) return { overlapM2: 0, kind: null };

  // Containment: the overlap covers at least CONTAIN_SHARE of a farm's area. The 1 m boundary rim is left out
  // of the overlap, so a small farm lying inside a larger one still reaches this share.
  const areaA = ringArea(a), areaB = ringArea(b);
  const fa = overlapM2 / areaA, fb = overlapM2 / areaB;
  let kind: OverlapKind;
  if (fa >= CONTAIN_SHARE && fb >= CONTAIN_SHARE) kind = "same_area";
  else if (fa >= CONTAIN_SHARE) kind = "contained";
  else if (fb >= CONTAIN_SHARE) kind = "contains";
  else kind = "partial";
  return { overlapM2: Math.round(overlapM2 * 10) / 10, kind };
}
