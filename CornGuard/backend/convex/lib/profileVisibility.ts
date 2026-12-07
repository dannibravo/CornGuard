/**
 * What a user profile reveals, and to whom. Pure functions with no Convex imports, so the rules can be
 * unit-tested directly (scripts/profile-visibility.test.mts).
 *
 * - A user sees their own full profile: email, mobile number, role, status and farm ids.
 * - Any other signed-in farmer sees only the public part: the owner's display name, and the barangay,
 *   municipality and province they gave. Never email, mobile number, role, account status or farm ids.
 *   The requested id is echoed back (the caller already has it); no other account id is added.
 */

export type ProfileSource = {
  _id: string;
  name?: string;
  email?: string;
  mobileNumber?: string;
  barangay?: string;
  municipality?: string;
  province?: string;
  role?: string;
  accountStatus?: string;
  onboardingStatus?: string;
  firstName?: string;
  middleName?: string;
  lastName?: string;
  nameExtension?: string;
  tenurialStatus?: string;
  farmerVerification?: string;
};

/** The owner's full profile, for the owner only. */
export function ownProfile(user: ProfileSource, farmIds: string[]) {
  return {
    // Verified Farmer flow (verification.ts). A legacy account without the field reads as "unverified".
    firstName: user.firstName ?? null,
    middleName: user.middleName ?? null,
    lastName: user.lastName ?? null,
    nameExtension: user.nameExtension ?? null,
    tenurialStatus: user.tenurialStatus ?? null,
    farmerVerification: user.farmerVerification ?? "unverified",
    userId: user._id,
    email: user.email ?? null,
    displayName: user.name ?? null,
    mobileNumber: user.mobileNumber ?? null,
    barangay: user.barangay ?? "",
    municipality: user.municipality ?? "",
    province: user.province ?? "",
    role: user.role ?? "farmer",
    accountStatus: user.accountStatus ?? "active",
    onboardingStatus: user.onboardingStatus ?? "done",
    farmIds,
  };
}

/** Another farmer's public profile. Only these fields; everything else stays private. */
export function publicProfile(requestedUserId: string, user: ProfileSource) {
  return {
    userId: requestedUserId,
    displayName: user.name ?? null,
    barangay: user.barangay ?? "",
    municipality: user.municipality ?? "",
    province: user.province ?? "",
  };
}

/** The profile a viewer may receive for `user`: full for themselves, public for anyone else. */
export function profileForViewer(
  viewerId: string,
  requestedUserId: string,
  user: ProfileSource,
  farmIds: string[],
) {
  return user._id === viewerId ? ownProfile(user, farmIds) : publicProfile(requestedUserId, user);
}
