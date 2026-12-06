// Unit tests for the farm limit (convex/lib/farmLimit.ts), used by users.createFarm. Run: npm run test:rules
import assert from "node:assert/strict";
import { test } from "node:test";
import { farmLimitReached, MAX_FARMS_PER_ACCOUNT } from "../convex/lib/farmLimit.ts";

test("the limit is 10 farms per account", () => {
  assert.equal(MAX_FARMS_PER_ACCOUNT, 10);
});

test("an account with 4 farms can add another", () => {
  assert.equal(farmLimitReached(4), false);
});

test("an account with 9 farms can add the 10th", () => {
  assert.equal(farmLimitReached(9), false);
});

test("an account with 10 farms cannot add an 11th", () => {
  assert.equal(farmLimitReached(10), true);
});

test("an account above the limit stays blocked", () => {
  assert.equal(farmLimitReached(11), true);
});

test("an account with no farms can add one", () => {
  assert.equal(farmLimitReached(0), false);
});
