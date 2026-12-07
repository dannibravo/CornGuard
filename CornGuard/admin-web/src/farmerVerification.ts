// Verified Farmer flow labels. KEEP IN SYNC with backend/convex/lib/farmerVerification.ts.

export type ApplicationStatus = 'pending' | 'approved' | 'rejected';
export type TenurialStatus = 'owner' | 'tenant' | 'lessee';

export const TENURE_LABEL: Record<TenurialStatus, string> = { owner: 'Owner', tenant: 'Tenant', lessee: 'Lessee' };

export const APPLICATION_STATUS_LABEL: Record<ApplicationStatus, string> = {
  pending: 'Pending verification',
  approved: 'Approved',
  rejected: 'Rejected',
};

export const APPLICATION_STATUS_BADGE: Record<ApplicationStatus, string> = {
  pending: 'badge-blue',
  approved: 'badge-green',
  rejected: 'badge-red',
};

export const REJECT_REASONS = [
  { id: 'id_unclear', label: 'ID photo is unclear' },
  { id: 'name_mismatch', label: "Name doesn't match the ID" },
  { id: 'id_expired', label: 'ID is expired' },
  { id: 'document_mismatch', label: "Farming document doesn't support the tenurial status" },
  { id: 'other', label: 'Other' },
] as const;
export type RejectReason = (typeof REJECT_REASONS)[number]['id'];

export const MIN_REJECT_MESSAGE = 10;

/** "Waiting 5 hours" / "Waiting 2 days". */
export function waitingFor(since: number, now: number) {
  const hours = Math.max(0, Math.floor((now - since) / 3_600_000));
  if (hours < 1) return 'Waiting less than an hour';
  if (hours < 24) return `Waiting ${hours} hour${hours === 1 ? '' : 's'}`;
  const days = Math.floor(hours / 24);
  return `Waiting ${days} day${days === 1 ? '' : 's'}`;
}
