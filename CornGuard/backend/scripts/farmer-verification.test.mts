// Verified Farmer rules (convex/lib/farmerVerification.ts). Run: npm run test:rules
import assert from "node:assert/strict";
import { test } from "node:test";
import {
  DOCUMENTS_BY_TENURE,
  actsAsVerified,
  canPostInCommunity,
  composeDisplayName,
  countsTowardOutbreaks,
  documentFitsTenure,
  effectiveVerification,
  fixItemsFor,
  isGeneralPost,
  nameKey,
  nameProblem,
} from "../convex/lib/farmerVerification.ts";

test("only a verified farmer, an admin or (while allowed) a legacy account acts as verified", () => {
  assert.equal(actsAsVerified({ farmerVerification: "verified" }), true);
  for (const s of ["unverified", "pending", "rejected"] as const) assert.equal(actsAsVerified({ farmerVerification: s }), false);
  assert.equal(actsAsVerified({ role: "admin", farmerVerification: "unverified" }), true);
  assert.equal(actsAsVerified({}), true, "legacy accounts count while legacyAccountsCount is on");
  assert.equal(actsAsVerified({}, { legacyAccountsCount: false }), false);
});

test("suspended or missing accounts never count toward outbreaks", () => {
  assert.equal(countsTowardOutbreaks(null), false);
  assert.equal(countsTowardOutbreaks({ accountStatus: "suspended", farmerVerification: "verified" }), false);
  assert.equal(countsTowardOutbreaks({ accountStatus: "active", farmerVerification: "verified" }), true);
  assert.equal(countsTowardOutbreaks({ accountStatus: "active", farmerVerification: "pending" }), false);
});

test("a legacy account reads as unverified to the farmer", () => {
  assert.equal(effectiveVerification({}), "unverified");
  assert.equal(effectiveVerification({ farmerVerification: "pending" }), "pending");
});

test("farming documents depend on the tenurial status", () => {
  assert.equal(documentFitsTenure("tax_declaration", "owner"), true);
  assert.equal(documentFitsTenure("tax_declaration", "tenant"), false);
  assert.equal(documentFitsTenure("lease_contract", "lessee"), true);
  assert.equal(documentFitsTenure("lease_contract", "owner"), false);
  for (const docs of Object.values(DOCUMENTS_BY_TENURE)) assert.ok(docs.length > 0);
});

test("display name uses the middle initial and the extension", () => {
  assert.equal(composeDisplayName({ firstName: "Juan", middleName: "santos", lastName: "Dela Cruz", nameExtension: "Jr." }), "Juan S. Dela Cruz Jr.");
  assert.equal(composeDisplayName({ firstName: " Maria ", lastName: "Santos" }), "Maria Santos");
});

test("name checks", () => {
  assert.equal(nameProblem({ firstName: "Juan", lastName: "Dela Cruz" }), null);
  assert.match(nameProblem({ firstName: "", lastName: "Dela Cruz" }) ?? "", /first name/);
  assert.match(nameProblem({ firstName: "Juan", lastName: " " }) ?? "", /last name/);
  assert.match(nameProblem({ firstName: "Juan", lastName: "Cruz", nameExtension: "Esq." }) ?? "", /extension/);
  assert.equal(nameKey("Juan ", "Dela  Cruz"), nameKey("juan", "dela cruz"));
});

test("rejection reasons say what to fix", () => {
  assert.deepEqual(fixItemsFor("id_unclear"), ["id"]);
  assert.deepEqual(fixItemsFor("name_mismatch"), ["details"]);
  assert.deepEqual(fixItemsFor("document_mismatch"), ["document"]);
  assert.deepEqual(fixItemsFor("other"), []);
  assert.deepEqual(fixItemsFor(undefined), []);
});

test("any active farmer can post in the community while verification is not required (D-14)", () => {
  for (const s of ["unverified", "pending", "rejected", "verified"] as const) {
    assert.equal(canPostInCommunity({ farmerVerification: s }), true, s);
  }
  assert.equal(canPostInCommunity({}), true);
  const strict = { legacyAccountsCount: true, communityRequiresVerification: true };
  for (const s of ["unverified", "pending", "rejected"] as const) assert.equal(canPostInCommunity({ farmerVerification: s }, strict), false, s);
  assert.equal(canPostInCommunity({ farmerVerification: "verified" }, strict), true);
  assert.equal(canPostInCommunity({ role: "admin", farmerVerification: "unverified" }, strict), true);
});

test("a post with no disease tag is a general post, not a disease report", () => {
  assert.equal(isGeneralPost({ diseaseTag: "" }), true);
  assert.equal(isGeneralPost({ diseaseTag: "  " }), true);
  assert.equal(isGeneralPost({ diseaseTag: "common_rust" }), false);
});
