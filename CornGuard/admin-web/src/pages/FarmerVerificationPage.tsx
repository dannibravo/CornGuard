import { useState } from 'react';
import { useQuery } from 'convex/react';
import { useNavigate } from 'react-router-dom';
import { api } from '../convex';
import { DataTable, type Column } from '../components/DataTable';
import { Tabs } from '../components/Tabs';
import { Button, PageSection } from '../components/ui';
import { date } from '../labels';
import {
  APPLICATION_STATUS_BADGE, APPLICATION_STATUS_LABEL, TENURE_LABEL, waitingFor,
  type ApplicationStatus, type TenurialStatus,
} from '../farmerVerification';

/**
 * Verified Farmer queue (verification.listApplications): applications with the farmer's valid ID and farming
 * document. Pending ones are oldest first. "Review" opens the application, where the admin approves or rejects.
 */
type Row = {
  applicationId: string;
  name: string;
  email: string | null;
  barangay: string;
  municipality: string;
  tenurialStatus: TenurialStatus;
  idTypeLabel: string;
  documentTypeLabel: string;
  submittedAt: number;
  decidedAt: number | null;
  status: ApplicationStatus;
  attempt: number;
};

type Filter = ApplicationStatus | 'all';

export default function FarmerVerificationPage() {
  const [filter, setFilter] = useState<Filter>('pending');
  const rows = useQuery(api.verification.listApplications, { status: filter }) as Row[] | undefined;
  const pending = useQuery(api.verification.pendingCount);
  const navigate = useNavigate();
  const now = Date.now();
  const open = (r: Row) => navigate(`/verification/${r.applicationId}`);

  const columns: Column<Row>[] = [
    { key: 'name', header: 'Applicant', sortable: true, render: (r) => (
      <div><strong>{r.name}</strong><div className="cell-sub">{r.email ?? '—'}</div></div>
    ) },
    { key: 'barangay', header: 'Location', sortable: true, render: (r) => (
      <div>{r.barangay}<div className="cell-sub">{r.municipality}</div></div>
    ) },
    { key: 'tenurialStatus', header: 'Tenurial status', sortable: true, hideBelow: 'md', render: (r) => TENURE_LABEL[r.tenurialStatus] },
    { key: 'idTypeLabel', header: 'Documents', hideBelow: 'lg', render: (r) => (
      <div>{r.idTypeLabel}<div className="cell-sub">{r.documentTypeLabel}</div></div>
    ) },
    { key: 'submittedAt', header: 'Submitted', sortable: true, nowrap: true, render: (r) => (
      <div>{date(r.submittedAt)}<div className="cell-sub">
        {r.status === 'pending' ? waitingFor(r.submittedAt, now) : `Decided ${date(r.decidedAt)}`}
      </div></div>
    ) },
    { key: 'status', header: 'Status', sortable: true, render: (r) => (
      <div className="badge-col">
        <span className={`badge ${APPLICATION_STATUS_BADGE[r.status]}`}>{APPLICATION_STATUS_LABEL[r.status]}</span>
        {r.attempt > 1 && <span className="badge badge-gray">Resubmitted</span>}
      </div>
    ) },
    { key: 'applicationId', header: '', align: 'right', render: (r) => (
      <Button variant={r.status === 'pending' ? 'primary' : 'secondary'} size="sm"
        onClick={(e) => { e.stopPropagation(); open(r); }}>
        {r.status === 'pending' ? 'Review' : 'View'}
      </Button>
    ) },
  ];

  return (
    <PageSection
      title="Farmer Verification"
      description="Check each applicant's valid ID and farming document, then approve or reject. Documents are never shown to other farmers."
      flush
    >
      <div className="card-intro card-intro-tabs">
        <Tabs
          value={filter}
          onChange={(v) => setFilter(v as Filter)}
          label="Application status"
          tabs={[
            { id: 'pending', label: 'Pending', count: pending },
            { id: 'approved', label: 'Approved' },
            { id: 'rejected', label: 'Rejected' },
            { id: 'all', label: 'All' },
          ]}
        />
      </div>
      <DataTable
        data={rows ?? []}
        loading={rows === undefined}
        columns={columns}
        keyField="applicationId"
        onRowClick={open}
        searchKeys={['name', 'email', 'barangay', 'municipality']}
        searchPlaceholder="Search name, email or barangay"
        emptyTitle={filter === 'pending' ? 'No applications waiting' : 'No applications'}
        emptyMessage={filter === 'pending' ? 'New applications appear here when farmers send their documents.' : 'Nothing matches this filter yet.'}
      />
    </PageSection>
  );
}
