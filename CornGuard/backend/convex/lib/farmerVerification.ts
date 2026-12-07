/**
 * Verified Farmer rules: pure functions and lists with no Convex imports, so they can be unit-tested
 * (scripts/farmer-verification.test.mts). Used by verification.ts, barangayStats, diagnosisRecords and posts.
 *
 * A farmer submits personal and farm information, a valid ID and a farming document; an admin approves or
 * rejects. Only a Verified Farmer's shared scans count toward outbreak levels. Any active farmer can post and
 * comment in the Community (D-14), unless `communityRequiresVerification` is turned back on.
 *
 * KEEP IN SYNC with the app's data/model/FarmerVerification.kt and admin-web's src/farmerVerification.ts.
 */

/**
 * DEVELOPMENT VALUES pending the adviser's approval (accepted IDs and documents, retention, legacy accounts).
 */
export const FARMER_VERIFICATION_RULES = {
  /**
   * Accounts made before verification existed (no `farmerVerification` field) keep counting toward outbreak
   * levels and keep Community access, so existing data, demos and test scripts behave as before. Set to false
   * to require every account to be verified (adviser question 5).
   */
  legacyAccountsCount: true,
  /**
   * Whether posting and commenting in the Community needs a Verified Farmer (D-14, 2026-12-07: off, so any
   * active farmer can share tips and questions). Posts never count toward outbreak levels (D-08).
   */
  communityRequiresVerification: false,
  /** Pages of one farming document. */
  maxDocumentPages: 5,
  /** Largest photo accepted (bytes). The app shrinks photos well below this. */
  maxPhotoBytes: 10 * 1024 * 1024,
  /** ID and document photos are deleted this long after the decision; the decision record stays. */
  fileRetentionDays: 30,
  /** A rejection message must say at least this much. */
  minRejectMessage: 10,
} as const;

export type FarmerVerification = "unverified" | "pending" | "verified" | "rejected";
export type TenurialStatus = "owner" | "tenant" | "lessee";

export const TENURIAL_STATUSES: readonly TenurialStatus[] = ["owner", "tenant", "lessee"];

/** Accepted valid IDs, in the order the app lists them. */
export const ID_TYPES = {
  philsys: "PhilSys National ID (PhilID / ePhilID)",
  drivers_license: "Driver's license",
  umid: "UMID",
  passport: "Passport",
  voters_id: "Voter's ID",
  postal_id: "Postal ID",
  prc_id: "PRC ID",
  senior_citizen_id: "Senior citizen ID",
} as const;
export type IdType = keyof typeof ID_TYPES;

export const DOCUMENT_TYPES = {
  land_title: "Land title",
  tax_declaration: "Tax declaration",
  cloa: "CLOA",
  rsbsa_stub: "RSBSA enrollment stub",
  landowner_certification: "Certification from the landowner",
  barangay_mao_certification: "Barangay or MAO certification",
  lease_contract: "Lease contract",
} as const;
export type DocumentType = keyof typeof DOCUMENT_TYPES;

/** Which farming documents fit each tenurial status. */
export const DOCUMENTS_BY_TENURE: Record<TenurialStatus, readonly DocumentType[]> = {
  owner: ["land_title", "tax_declaration", "cloa", "rsbsa_stub"],
  tenant: ["landowner_certification", "barangay_mao_certification", "rsbsa_stub"],
  lessee: ["lease_contract", "barangay_mao_certification"],
};

/** What the farmer fixes after a rejection: their details (step 2), the ID or the farming document (step 3). */
export type FixItem = "details" | "id" | "document";

export const REJECT_REASONS = {
  id_unclear: { label: "ID photo is unclear", fix: ["id"] as FixItem[] },
  name_mismatch: { label: "Name doesn't match the ID", fix: ["details"] as FixItem[] },
  id_expired: { label: "ID is expired", fix: ["id"] as FixItem[] },
  document_mismatch: { label: "Farming document doesn't support the tenurial status", fix: ["document"] as FixItem[] },
  other: { label: "Other", fix: [] as FixItem[] },
} as const;
export type RejectReason = keyof typeof REJECT_REASONS;

export const isIdType = (s: string): s is IdType => s in ID_TYPES;
export const isDocumentType = (s: string): s is DocumentType => s in DOCUMENT_TYPES;
export const documentFitsTenure = (doc: DocumentType, tenure: TenurialStatus) => DOCUMENTS_BY_TENURE[tenure].includes(doc);
export const fixItemsFor = (reason: RejectReason | undefined): FixItem[] => (reason ? [...REJECT_REASONS[reason].fix] : []);

type Account = {
  role?: string;
  accountStatus?: string;
  farmerVerification?: FarmerVerification;
};

/** The status the farmer sees. A legacy account (no field) reads as "unverified" so the app offers verification. */
export const effectiveVerification = (user: Account): FarmerVerification => user.farmerVerification ?? "unverified";

/**
 * Whether the account acts as a Verified Farmer: an admin, a verified farmer, or (while
 * `legacyAccountsCount` is on) an account made before verification existed. Suspension is checked separately.
 */
export function actsAsVerified(user: Account, rules: { legacyAccountsCount: boolean } = FARMER_VERIFICATION_RULES) {
  if (user.role === "admin") return true;
  if (user.farmerVerification === undefined) return rules.legacyAccountsCount;
  return user.farmerVerification === "verified";
}

/** Whether this account's verified scans count toward outbreak levels, the map and alerts. */
export function countsTowardOutbreaks(user: Account | null, rules: { legacyAccountsCount: boolean } = FARMER_VERIFICATION_RULES) {
  if (!user || user.accountStatus === "suspended") return false;
  return actsAsVerified(user, rules);
}

/**
 * Whether the account may post and comment in the Community. Suspension is checked separately
 * (`requireActiveUser`).
 */
export function canPostInCommunity(
  user: Account,
  rules: { legacyAccountsCount: boolean; communityRequiresVerification: boolean } = FARMER_VERIFICATION_RULES,
) {
  return !rules.communityRequiresVerification || actsAsVerified(user, rules);
}

/**
 * A post with no disease tag is a general post (a tip or a question), not a disease report (D-14): it stays
 * off the map's Nearby Reports and out of the admin's verify/reject review; it is still moderated.
 */
export const isGeneralPost = (post: { diseaseTag: string }) => post.diseaseTag.trim() === "";

/** Display name from the name parts: "Juan S. Dela Cruz Jr." (middle name as an initial). */
export function composeDisplayName(parts: { firstName: string; middleName?: string; lastName: string; nameExtension?: string }) {
  const middle = parts.middleName?.trim();
  return [
    parts.firstName.trim(),
    middle ? `${middle.charAt(0).toUpperCase()}.` : "",
    parts.lastName.trim(),
    parts.nameExtension?.trim() ?? "",
  ].filter(Boolean).join(" ");
}

/** Same person's name, ignoring case, spaces and the middle name (for the "same name" check). */
export const nameKey = (firstName: string, lastName: string) =>
  `${firstName.trim().toLowerCase().replace(/\s+/g, " ")}|${lastName.trim().toLowerCase().replace(/\s+/g, " ")}`;

export const NAME_EXTENSIONS = ["Jr.", "Sr.", "II", "III", "IV", "V"] as const;

/** Returns an error message, or null when the name parts are acceptable. */
export function nameProblem(parts: { firstName: string; middleName?: string; lastName: string; nameExtension?: string }): string | null {
  const first = parts.firstName.trim();
  const last = parts.lastName.trim();
  if (!first) return "Enter your first name.";
  if (!last) return "Enter your last name.";
  for (const [label, value] of [["First name", first], ["Middle name", parts.middleName?.trim() ?? ""], ["Last name", last]] as const) {
    if (value.length > 60) return `${label} is too long (up to 60 characters).`;
  }
  const ext = parts.nameExtension?.trim();
  if (ext && !(NAME_EXTENSIONS as readonly string[]).includes(ext)) return "Pick a name extension from the list.";
  return null;
}
