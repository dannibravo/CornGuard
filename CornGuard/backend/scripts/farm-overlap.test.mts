// Unit tests for farm boundary overlap (convex/lib/farmOverlap.ts). Run: npm run test:rules
import assert from "node:assert/strict";
import { test } from "node:test";
import { overlapOf, bboxOf, bboxesOverlap, type LatLng } from "../convex/lib/farmOverlap.ts";

const ORIGIN = { lat: 8.47, lng: 124.61 };
const M_LAT = 111_320;
const M_LNG = 111_320 * Math.cos((ORIGIN.lat * Math.PI) / 180);

/** An axis-aligned rectangle in metres east (x) and north (y) of ORIGIN, as lat/lng points. */
function rect(x0: number, y0: number, x1: number, y1: number): LatLng[] {
  const toLL = (x: number, y: number): LatLng => ({ lat: ORIGIN.lat + y / M_LAT, lng: ORIGIN.lng + x / M_LNG });
  return [toLL(x0, y0), toLL(x1, y0), toLL(x1, y1), toLL(x0, y1)];
}

test("far apart farms do not overlap", () => {
  const r = overlapOf(rect(0, 0, 100, 100), rect(1000, 0, 1100, 100));
  assert.equal(r.kind, null);
  assert.equal(r.overlapM2, 0);
});

test("farms that only share an edge do not overlap", () => {
  assert.equal(overlapOf(rect(0, 0, 100, 100), rect(100, 0, 200, 100)).kind, null);
});

test("GPS jitter along a shared edge (0.5 m) is not an overlap", () => {
  assert.equal(overlapOf(rect(0, 0, 100, 100), rect(99.5, 0, 200, 100)).kind, null);
});

test("a sliver 1 m wide along a shared edge is not an overlap", () => {
  assert.equal(overlapOf(rect(0, 0, 100, 100), rect(99, 0, 200, 100)).kind, null);
});

test("a small corner overlap (1 m x 1 m) is not flagged", () => {
  assert.equal(overlapOf(rect(0, 0, 10, 10), rect(9, 9, 20, 20)).kind, null);
});

test("partial overlap is flagged as partial", () => {
  const r = overlapOf(rect(0, 0, 100, 100), rect(50, 0, 150, 100));
  assert.equal(r.kind, "partial");
  assert.ok(r.overlapM2 > 4000 && r.overlapM2 < 5000, `overlap ${r.overlapM2} m2`);
});

test("a narrow but substantial overlap is not ignored", () => {
  // A 3 m wide strip, 100 m long: about 1 m of it is at least 1 m from both boundaries, over 100 m.
  const r = overlapOf(rect(0, 0, 100, 100), rect(97, 0, 200, 100));
  assert.equal(r.kind, "partial");
  assert.ok(r.overlapM2 >= 10, `overlap ${r.overlapM2} m2`);
});

test("a new farm inside an existing farm is 'contained'", () => {
  assert.equal(overlapOf(rect(30, 30, 50, 50), rect(0, 0, 100, 100)).kind, "contained");
});

test("a new farm that contains an existing farm is 'contains'", () => {
  assert.equal(overlapOf(rect(0, 0, 100, 100), rect(30, 30, 50, 50)).kind, "contains");
});

test("identical farms are 'same_area'", () => {
  assert.equal(overlapOf(rect(0, 0, 100, 100), rect(0, 0, 100, 100)).kind, "same_area");
});

test("bounding boxes: overlapping and separate", () => {
  const a = bboxOf(rect(0, 0, 100, 100));
  assert.equal(bboxesOverlap(a, bboxOf(rect(50, 50, 150, 150))), true);
  assert.equal(bboxesOverlap(a, bboxOf(rect(500, 500, 600, 600))), false);
});

test("fewer than three corners never overlap", () => {
  assert.equal(overlapOf(rect(0, 0, 100, 100).slice(0, 2), rect(0, 0, 100, 100)).kind, null);
});
