/**
 * How many farms one farmer account may register. KEEP IN SYNC with the app's FarmLimit.MAX
 * (android/.../data/model/FarmLimit.kt), which drives the Add Farm button and the screens' messages.
 */
export const MAX_FARMS_PER_ACCOUNT = 10;

/** True when an account that already has `count` farms may not register another one. */
export function farmLimitReached(count: number): boolean {
  return count >= MAX_FARMS_PER_ACCOUNT;
}
