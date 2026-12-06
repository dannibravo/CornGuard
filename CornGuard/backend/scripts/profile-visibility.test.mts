// Unit tests for what a user profile reveals (convex/lib/profileVisibility.ts). Run: npm run test:rules
import assert from "node:assert/strict";
import { test } from "node:test";
import { profileForViewer, type ProfileSource } from "../convex/lib/profileVisibility.ts";

const OWNER_ID = "user_owner_1";
const OTHER_ID = "user_other_2";

const owner: ProfileSource = {
  _id: OWNER_ID,
  name: "Maria Santos",
  email: "maria@example.com",
  mobileNumber: "+639171234567",
  barangay: "Batangan",
  municipality: "City of Valencia",
  province: "Bukidnon",
  role: "farmer",
  accountStatus: "active",
  onboardingStatus: "done",
};

const PRIVATE_KEYS = ["email", "mobileNumber", "role", "accountStatus", "onboardingStatus", "farmIds"];
const PRIVATE_VALUES = ["maria@example.com", "+639171234567"];

test("the owner gets their own email and mobile number", () => {
  const p = profileForViewer(OWNER_ID, OWNER_ID, owner, ["farm_a"]) as Record<string, unknown>;
  assert.equal(p.email, "maria@example.com");
  assert.equal(p.mobileNumber, "+639171234567");
  assert.deepEqual(p.farmIds, ["farm_a"]);
});

test("another farmer never gets email, mobile number, role, status or farm ids", () => {
  const p = profileForViewer(OTHER_ID, OWNER_ID, owner, ["farm_a"]) as Record<string, unknown>;
  for (const key of PRIVATE_KEYS) assert.equal(key in p, false, `${key} must not be returned to another farmer`);
  const json = JSON.stringify(p);
  for (const value of PRIVATE_VALUES) assert.equal(json.includes(value), false, "contact detail leaked");
});

test("another farmer gets the display name and area only", () => {
  const p = profileForViewer(OTHER_ID, OWNER_ID, owner, []);
  assert.deepEqual(p, {
    userId: OWNER_ID,
    displayName: "Maria Santos",
    barangay: "Batangan",
    municipality: "City of Valencia",
    province: "Bukidnon",
  });
});

test("another farmer with no display name gets null, not the email", () => {
  const noName: ProfileSource = { ...owner, name: undefined };
  const p = profileForViewer(OTHER_ID, OWNER_ID, noName, []) as Record<string, unknown>;
  assert.equal(p.displayName, null);
  assert.equal(JSON.stringify(p).includes("maria@example.com"), false);
});

test("the owner's own profile without a barangay still returns empty strings, not undefined", () => {
  const bare: ProfileSource = { _id: OWNER_ID, name: "Bare" };
  const p = profileForViewer(OWNER_ID, OWNER_ID, bare, []) as Record<string, unknown>;
  assert.equal(p.barangay, "");
  assert.equal(p.email, null);
  assert.equal(p.mobileNumber, null);
});

test("the public profile echoes only the id the caller asked for", () => {
  const p = profileForViewer(OTHER_ID, OWNER_ID, owner, []) as Record<string, unknown>;
  assert.equal(p.userId, OWNER_ID);
  assert.equal(Object.keys(p).length, 5);
});
