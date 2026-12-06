import { useState } from 'react';
import { useMutation, useQuery } from 'convex/react';
import { api } from '../convex';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { Alert, Button, PageLoader, PageSection } from '../components/ui';
import { date } from '../labels';

/**
 * Stage 4: farms waiting for an overlap review. An admin clears a farm (it becomes normal and its scans are
 * released) or rejects it with a reason shown to the farmer. Nothing is deleted here, and nothing here decides
 * who owns the land: a registered boundary is not proof of ownership.
 */

const KIND_LABEL: Record<string, string> = {
  partial: 'Partial overlap',
  contained: 'This farm lies inside the other farm',
  contains: 'This farm contains the other farm',
  same_area: 'Same area',
};

const MIN_REASON = 10;

export function FarmOverlapPage() {
  const rows = useQuery(api.farmOverlaps.listFarmOverlaps);
  if (rows === undefined) return <PageLoader label="Loading farm reviews…" />;
  return (
    <PageSection
      title="Farm overlap review"
      description="Farms whose boundary overlaps another farmer's farm. Pending farms are excluded from verified displays and outbreak counts until cleared. Clearing a farm does not decide who owns the land."
    >
      {rows.length === 0 ? (
        <Alert variant="info">No farms are waiting for review.</Alert>
      ) : (
        rows.map((row: ReviewRow) => <FarmReviewCard key={row.farmId} row={row} />)
      )}
    </PageSection>
  );
}

type ReviewRow = {
  farmId: string;
  name: string;
  barangay: string;
  municipality: string;
  areaSqM: number | null;
  ownerName: string;
  registeredAt: number;
  overlaps: {
    overlapId: string;
    kind: string;
    overlapM2: number;
    existingFarm: { name: string; areaSqM: number | null } | null;
    existingOwnerName: string;
  }[];
};

function FarmReviewCard({ row }: { row: ReviewRow }) {
  const resolve = useMutation(api.farmOverlaps.resolveFarmOverlap);
  const [reason, setReason] = useState('');
  const [decision, setDecision] = useState<'clear' | 'reject' | null>(null);
  const [error, setError] = useState<string | null>(null);

  const reasonOk = reason.trim().length >= MIN_REASON;

  async function confirm() {
    setError(null);
    try {
      await resolve({
        farmId: row.farmId,
        action: decision === 'reject' ? 'reject' : 'clear',
        note: decision === 'reject' ? reason.trim() : undefined,
      });
      setDecision(null);
      setReason('');
    } catch (e) {
      setError(e instanceof Error ? e.message : 'The decision could not be saved.');
      setDecision(null);
    }
  }

  return (
    <div className="card" style={{ padding: 16, marginBottom: 16 }}>
      <h3 style={{ margin: '0 0 4px' }}>{row.name}</h3>
      <div className="muted">
        Owner: {row.ownerName} · {[row.barangay, row.municipality].filter(Boolean).join(', ') || 'Outside supported barangay coverage'}
        {' · '}{row.areaSqM != null ? `${(row.areaSqM / 10_000).toFixed(2)} ha` : 'area unknown'}
        {' · '}registered {date(row.registeredAt)}
      </div>

      <div style={{ marginTop: 12 }}>
        <strong>Overlaps with</strong>
        <ul style={{ margin: '4px 0 0', paddingLeft: 18 }}>
          {row.overlaps.map((o) => (
            <li key={o.overlapId}>
              {o.existingFarm?.name ?? 'A farm'} (owner: {o.existingOwnerName}) · {KIND_LABEL[o.kind] ?? o.kind} · about{' '}
              {Math.round(o.overlapM2).toLocaleString()} m²
            </li>
          ))}
        </ul>
      </div>

      {error && <Alert variant="error">{error}</Alert>}

      <label style={{ display: 'block', marginTop: 12 }}>
        <span className="muted">Reason shown to the farmer if you reject (at least {MIN_REASON} characters)</span>
        <textarea
          value={reason}
          onChange={(e) => setReason(e.target.value)}
          rows={2}
          style={{ width: '100%', marginTop: 4 }}
          aria-label="Reason for rejection"
        />
      </label>

      <div style={{ display: 'flex', gap: 8, marginTop: 12, flexWrap: 'wrap' }}>
        <Button variant="primary" onClick={() => setDecision('clear')}>Clear farm</Button>
        <Button variant="danger" disabled={!reasonOk} onClick={() => setDecision('reject')}>Reject farm</Button>
      </div>

      <ConfirmDialog
        isOpen={decision !== null}
        onClose={() => setDecision(null)}
        onConfirm={confirm}
        variant={decision === 'reject' ? 'danger' : 'primary'}
        title={decision === 'reject' ? 'Reject this farm?' : 'Clear this farm?'}
        message={
          decision === 'reject'
            ? 'The farm stays hidden from verified displays and its scans stay out of outbreak counts. The farmer is told the reason you wrote. Nothing is deleted.'
            : 'The farm becomes a normal farm again and its held scans are counted. This does not decide who owns the land.'
        }
        confirmText={decision === 'reject' ? 'Reject' : 'Clear'}
      />
    </div>
  );
}
