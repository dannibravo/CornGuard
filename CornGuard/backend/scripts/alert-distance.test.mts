// Unit tests for who receives a confirmed outbreak alert (convex/lib/alertDistance.ts, D-16).
// Run: npm run test:rules
import assert from "node:assert/strict";
import { test } from "node:test";
import {
  ALERT_DISTANCE_KM, alertDistanceM, chooseRecipients, distanceText, distanceToFarmM, haversineM, usablePoint,
  type FarmShape, type LatLng,
} from "../convex/lib/alertDistance.ts";

// Near Poblacion, City of Valencia. 0.001° of latitude ≈ 111 m.
const ORIGIN: LatLng = { lat: 7.9, lng: 125.09 };
const north = (km: number): LatLng => ({ lat: ORIGIN.lat + km / 111.195, lng: ORIGIN.lng });
/** A square farm of side `sideM` metres whose middle is `km` north of ORIGIN. */
function squareFarm(name: string, km: number, sideM = 100): FarmShape {
  const c = north(km);
  const dLat = sideM / 2 / 111195;
  const dLng = dLat / Math.cos((c.lat * Math.PI) / 180);
  return {
    name,
    latitude: c.lat,
    longitude: c.lng,
    boundary: [
      { lat: c.lat - dLat, lng: c.lng - dLng }, { lat: c.lat - dLat, lng: c.lng + dLng },
      { lat: c.lat + dLat, lng: c.lng + dLng }, { lat: c.lat + dLat, lng: c.lng - dLng },
    ],
  };
}

test("distances: 2 km for Northern Leaf Blight and Gray Leaf Spot, 5 km for Common Rust", () => {
  assert.equal(alertDistanceM("northern_leaf_blight"), 2000);
  assert.equal(alertDistanceM("gray_leaf_spot"), 2000);
  assert.equal(alertDistanceM("common_rust"), 5000);
  assert.deepEqual(Object.keys(ALERT_DISTANCE_KM).sort(), ["common_rust", "gray_leaf_spot", "northern_leaf_blight"]);
});

test("distances: an unknown disease code gets the widest distance, so nobody is left out", () => {
  assert.equal(alertDistanceM("something_new"), 5000);
});

test("haversineM: 1 km north is about 1000 m", () => {
  assert.ok(Math.abs(haversineM(ORIGIN, north(1)) - 1000) < 1);
});

test("distanceToFarmM: 0 inside a walked boundary, distance to the edge outside it", () => {
  const farm = squareFarm("A", 0, 200); // edges 100 m from the middle
  assert.equal(distanceToFarmM(ORIGIN, farm), 0);
  const d = distanceToFarmM(north(0.5), farm)!;
  assert.ok(Math.abs(d - 400) < 2, `expected ~400 m to the north edge, got ${d}`);
});

test("distanceToFarmM: a pin-only farm is measured to its pin; no location gives null", () => {
  const pin = { name: "Pin", latitude: north(1).lat, longitude: north(1).lng };
  assert.ok(Math.abs(distanceToFarmM(ORIGIN, pin)! - 1000) < 1);
  assert.equal(distanceToFarmM(ORIGIN, { name: "Nowhere" }), null);
  assert.equal(distanceToFarmM(ORIGIN, { name: "No fix", latitude: 0, longitude: 0 }), null);
});

test("usablePoint: (0, 0), missing and non-finite values are not places", () => {
  assert.equal(usablePoint(0, 0), null);
  assert.equal(usablePoint(undefined, 125), null);
  assert.equal(usablePoint(Number.NaN, 125), null);
  assert.deepEqual(usablePoint(7.9, 125.09), { lat: 7.9, lng: 125.09 });
});

test("chooseRecipients: a farm within the distance is alerted, with its name and distance", () => {
  const out = chooseRecipients({
    sources: [ORIGIN],
    distanceM: 2000,
    candidates: [{ userId: "u1", farms: [squareFarm("North field", 1.5)], inAlertArea: false }],
  });
  assert.equal(out.length, 1);
  assert.equal(out[0].userId, "u1");
  assert.equal(out[0].reason.kind, "farm");
  if (out[0].reason.kind === "farm") {
    assert.equal(out[0].reason.farmName, "North field");
    assert.ok(Math.abs(out[0].reason.distanceM - 1450) < 3); // 1.5 km to the middle, 50 m less to the edge
  }
});

test("chooseRecipients: a farmer whose farms are all too far is NOT alerted, even in the same barangay", () => {
  const out = chooseRecipients({
    sources: [ORIGIN],
    distanceM: 2000,
    candidates: [{ userId: "u1", farms: [squareFarm("Far field", 3)], inAlertArea: true }],
  });
  assert.deepEqual(out, []);
});

test("chooseRecipients: the same farm 3 km away is alerted for Common Rust (5 km) but not for blight (2 km)", () => {
  const candidates = [{ userId: "u1", farms: [squareFarm("Far field", 3)], inAlertArea: false }];
  assert.equal(chooseRecipients({ sources: [ORIGIN], distanceM: alertDistanceM("common_rust"), candidates }).length, 1);
  assert.equal(chooseRecipients({ sources: [ORIGIN], distanceM: alertDistanceM("northern_leaf_blight"), candidates }).length, 0);
});

test("chooseRecipients: the nearest of several farms and several reports is named", () => {
  const out = chooseRecipients({
    sources: [ORIGIN, north(4)],
    distanceM: 2000,
    candidates: [{ userId: "u1", farms: [squareFarm("South", -1.8), squareFarm("Middle", 3.5)], inAlertArea: false }],
  });
  assert.equal(out.length, 1);
  assert.equal(out[0].reason.kind === "farm" && out[0].reason.farmName, "Middle"); // 0.45 km from the report 4 km north
});

test("chooseRecipients: a farmer with no located farm keeps the barangay rule", () => {
  const out = chooseRecipients({
    sources: [ORIGIN],
    distanceM: 2000,
    candidates: [
      { userId: "inArea", farms: [], inAlertArea: true },
      { userId: "outside", farms: [], inAlertArea: false },
      { userId: "unlocated", farms: [{ name: "No location" }], inAlertArea: true },
    ],
  });
  assert.deepEqual(out.map((r) => [r.userId, r.reason.kind]), [["inArea", "area"], ["unlocated", "area"]]);
});

test("chooseRecipients: with no located report, everyone falls back to the barangay rule", () => {
  const out = chooseRecipients({
    sources: [{ lat: 0, lng: 0 }],
    distanceM: 2000,
    candidates: [
      { userId: "farmInArea", farms: [squareFarm("Far", 30)], inAlertArea: true },
      { userId: "farmElsewhere", farms: [squareFarm("Near", 0)], inAlertArea: false },
    ],
  });
  assert.deepEqual(out.map((r) => r.userId), ["farmInArea"]);
});

test("distanceText: on the farm, metres, then kilometres", () => {
  assert.equal(distanceText(0), "on your farm");
  assert.equal(distanceText(347), "350 m from your farm");
  assert.equal(distanceText(4), "10 m from your farm"); // never "0 m" just outside the edge
  assert.equal(distanceText(1234), "1.2 km from your farm");
});
