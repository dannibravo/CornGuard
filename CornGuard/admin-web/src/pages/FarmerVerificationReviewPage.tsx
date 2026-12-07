import { Fragment, useEffect, useMemo, useState, type ReactNode } from 'react';
import { useMutation, useQuery } from 'convex/react';
import { Link, useParams } from 'react-router-dom';
import { MapContainer, Polygon, TileLayer, useMap } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { api } from '../convex';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { Icon } from '../components/Icon';
import { Alert, Button, PageLoader, PageSection } from '../components/ui';
import { date } from '../labels';
import {
  APPLICATION_STATUS_BADGE, APPLICATION_STATUS_LABEL, MIN_REJECT_MESSAGE, REJECT_REASONS, TENURE_LABEL,
  type ApplicationStatus, type RejectReason, type TenurialStatus,
} from '../farmerVerification';

/**
 * One Verified Farmer application (verification.application): the farmer's details, their farm on a map,
 * automatic checks, the ID and farming document photos, a checklist, and the decision. Approving makes the
 * account a Verified Farmer; rejecting needs a reason and a message the farmer sees. Both notify the farmer
 * and are recorded with the admin and the time.
 */
type Application = {
  applicationId: string;
  status: ApplicationStatus;
  attempt: number;
  submittedAt: number;
  decidedAt: number | null;
  decidedByName: string | null;
  rejectReasonLabel: string | null;
  rejectMessage: string | null;
  firstName: string;
  middleName: string | null;
  lastName: string;
  nameExtension: string | null;
  fullName: string;
  email: string | null;
  emailConfirmed: boolean;
  accountSuspended: boolean;
  barangay: string;
  municipality: string;
  province: string;
  tenurialStatus: TenurialStatus;
  idTypeLabel: string;
  documentTypeLabel: string;
  idFrontUrl: string | null;
  idBackUrl: string | null;
  documentPageUrls: string[];
  filesDeleted: boolean;
  farms: {
    farmId: string; name: string; barangay: string; municipality: string; areaSqM: number | null;
    recordedAt: number | null; boundary: { lat: number; lng: number }[]; reviewStatus: string | null;
  }[];
  checks: {
    sameNameAccounts: number; farmsWithBoundary: number; farmsUnderReview: number; openOverlaps: number;
    farmInAddressBarangay: boolean | null;
  };
  history: {
    applicationId: string; attempt: number; status: ApplicationStatus; submittedAt: number; decidedAt: number | null;
    decidedByName: string | null; rejectReasonLabel: string | null; rejectMessage: string | null;
  }[];
};

const hectares = (m2: number | null) => (m2 == null ? 'area unknown' : `${(m2 / 10_000).toFixed(2)} ha`);

function FitTo({ bounds }: { bounds: L.LatLngBounds | null }) {
  const map = useMap();
  useEffect(() => { if (bounds?.isValid()) map.fitBounds(bounds, { padding: [24, 24], maxZoom: 17 }); }, [bounds, map]);
  return null;
}

function Check({ ok, warn, children }: { ok: boolean; warn?: boolean; children: ReactNode }) {
  return (
    <li className={`verify-check ${ok ? 'ok' : warn ? 'warn' : 'bad'}`}>
      <Icon name={ok ? 'checkCircle' : 'warning'} size={18} />
      <span>{children}</span>
    </li>
  );
}

function Photo({ url, label }: { url: string | null; label: string }) {
  return (
    <figure className="verify-photo">
      {url ? (
        <a href={url} target="_blank" rel="noreferrer" title="Open full size in a new tab">
          <img src={url} alt={label} />
        </a>
      ) : (
        <div className="verify-photo-missing"><Icon name="imageOff" size={28} /><span>Not sent</span></div>
      )}
      <figcaption>
        <span>{label}</span>
        {url && <a href={url} target="_blank" rel="noreferrer">Open full size</a>}
      </figcaption>
    </figure>
  );
}

export default function FarmerVerificationReviewPage() {
  const { applicationId = '' } = useParams();
  const app = useQuery(api.verification.application, { applicationId }) as Application | null | undefined;
  const decide = useMutation(api.verification.decide);
  const [ticks, setTicks] = useState([false, false, false, false]);
  const [rejecting, setRejecting] = useState(false);
  const [reason, setReason] = useState<RejectReason>('id_unclear');
  const [message, setMessage] = useState('');
  const [confirming, setConfirming] = useState<'approve' | 'reject' | null>(null);
  const [error, setError] = useState('');

  const polygons = useMemo(
    () => (app?.farms ?? []).filter((f) => f.boundary.length >= 3).map((f) => ({ ...f, latlngs: f.boundary.map((p) => [p.lat, p.lng] as [number, number]) })),
    [app],
  );
  const bounds = useMemo(() => {
    if (polygons.length === 0) return null;
    return L.latLngBounds(polygons.flatMap((p) => p.latlngs));
  }, [polygons]);

  if (app === undefined) return <PageLoader label="Loading application…" />;
  if (app === null) {
    return (
      <div className="page-stack">
        <div><Link to="/verification" className="back-link">← Farmer Verification</Link></div>
        <Alert variant="warning">This application doesn't exist.</Alert>
      </div>
    );
  }

  const pending = app.status === 'pending';
  const checklist = [
    'The name on the ID matches the name entered',
    'The ID photo is clear and the ID is not expired',
    `The farming document is in the applicant's name and fits "${TENURE_LABEL[app.tenurialStatus]}"`,
    `The document's location matches the farm (${app.barangay}, ${app.municipality})`,
  ];
  const allTicked = ticks.every(Boolean);
  const messageOk = message.trim().length >= MIN_REJECT_MESSAGE;

  const run = async () => {
    setError('');
    try {
      if (confirming === 'approve') {
        await decide({ applicationId: app.applicationId, decision: 'approve' });
      } else if (confirming === 'reject') {
        await decide({ applicationId: app.applicationId, decision: 'reject', reason, message: message.trim() });
      }
    } catch (e: any) {
      setError(e?.data ?? e?.message ?? 'The decision could not be saved.');
    }
  };

  return (
    <div className="page-stack farmer-verification">
      <div><Link to="/verification" className="back-link">← Farmer Verification</Link></div>

      <PageSection
        title={<>{app.fullName}{' '}
          <span className={`badge ${APPLICATION_STATUS_BADGE[app.status]}`}>{APPLICATION_STATUS_LABEL[app.status]}</span>
          {app.attempt > 1 && <> <span className="badge badge-gray">Resubmitted</span></>}</>}
        description={`Submitted ${date(app.submittedAt)} · ${app.attempt === 1 ? 'first submission' : `submission ${app.attempt}`}`}
      >
        {app.accountSuspended && <Alert variant="warning">This account is suspended.</Alert>}
      </PageSection>

      <div className="review-grid">
        <div className="page-stack">
          <PageSection title="Personal information">
            <dl className="verify-facts">
              <dt>First name</dt><dd>{app.firstName}</dd>
              <dt>Middle name</dt><dd>{app.middleName ?? '—'}</dd>
              <dt>Last name</dt><dd>{app.lastName}</dd>
              <dt>Extension</dt><dd>{app.nameExtension ?? '—'}</dd>
              <dt>Email</dt><dd>{app.email ?? '—'}{' '}
                {app.emailConfirmed ? <span className="badge badge-green">Confirmed</span> : <span className="badge badge-orange">Not confirmed</span>}</dd>
              <dt>Home address</dt><dd>{app.barangay}, {app.municipality}, {app.province}</dd>
            </dl>
          </PageSection>

          <PageSection title="Farm information" flush>
            <div className="card-body">
              <dl className="verify-facts">
                <dt>Tenurial status</dt><dd>{TENURE_LABEL[app.tenurialStatus]}</dd>
                {app.farms.length === 0
                  ? <><dt>Farms</dt><dd>No farm recorded yet</dd></>
                  : app.farms.map((f) => (
                    <Fragment key={f.farmId}><dt>{f.name}</dt>
                      <dd>{f.barangay}, {f.municipality} · {hectares(f.areaSqM)}
                        {f.recordedAt ? ` · walked ${date(f.recordedAt)}` : ''}
                        {f.reviewStatus ? <> <span className="badge badge-orange">{f.reviewStatus === 'rejected' ? 'Rejected farm' : 'Under review'}</span></> : null}</dd></Fragment>
                  ))}
              </dl>
            </div>
            {polygons.length > 0 && (
              <div className="verify-map">
                <MapContainer center={[8.15, 125.0]} zoom={13} scrollWheelZoom={false} style={{ height: '100%', width: '100%' }}>
                  <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors' />
                  {polygons.map((p) => (
                    <Polygon key={p.farmId} positions={p.latlngs} pathOptions={{ color: '#2f5d3a', weight: 2.5, fillOpacity: 0.18 }} />
                  ))}
                  <FitTo bounds={bounds} />
                </MapContainer>
              </div>
            )}
          </PageSection>

          <PageSection title="Automatic checks">
            <ul className="verify-checks" role="list">
              <Check ok={app.checks.sameNameAccounts === 0} warn>
                {app.checks.sameNameAccounts === 0
                  ? 'No other account with the same first and last name'
                  : `${app.checks.sameNameAccounts} other account(s) with the same first and last name`}
              </Check>
              <Check ok={app.checks.farmsWithBoundary > 0} warn>
                {app.checks.farmsWithBoundary > 0 ? 'Farm boundary walked with GPS' : 'No farm boundary recorded yet'}
              </Check>
              <Check ok={app.checks.openOverlaps === 0 && app.checks.farmsUnderReview === 0}>
                {app.checks.openOverlaps === 0 && app.checks.farmsUnderReview === 0
                  ? "Farm boundary doesn't overlap another farmer's farm"
                  : `Farm under overlap review (${app.checks.openOverlaps} open overlap(s))`}
              </Check>
              {app.checks.farmInAddressBarangay !== null && (
                <Check ok={app.checks.farmInAddressBarangay} warn>
                  {app.checks.farmInAddressBarangay
                    ? 'Farm is in the barangay entered as the address'
                    : 'No farm is in the barangay entered as the address'}
                </Check>
              )}
            </ul>
          </PageSection>
        </div>

        <div className="page-stack">
          <PageSection title={`Valid ID · ${app.idTypeLabel}`}>
            {app.filesDeleted && <Alert variant="info">The photos were deleted after the decision, as the retention rule requires.</Alert>}
            <div className="verify-photos">
              <Photo url={app.idFrontUrl} label="Front" />
              <Photo url={app.idBackUrl} label="Back" />
            </div>
          </PageSection>

          <PageSection title={`Farming document · ${app.documentTypeLabel}`}>
            <div className="verify-photos">
              {app.documentPageUrls.length === 0
                ? <Photo url={null} label="Page 1" />
                : app.documentPageUrls.map((u, i) => <Photo key={u} url={u} label={`Page ${i + 1} of ${app.documentPageUrls.length}`} />)}
            </div>
          </PageSection>

          <PageSection title="Decision" description={pending
            ? 'Approve to make this account a Verified Farmer. Reject if the documents don\'t prove the applicant farms here; the farmer can fix it and send it again.'
            : 'Recorded for the audit trail.'}>
            {error && <Alert variant="error" onDismiss={() => setError('')}>{String(error)}</Alert>}
            {pending ? (
              <div className="review-decision">
                <fieldset className="verify-checklist">
                  <legend className="form-label">Before you approve</legend>
                  {checklist.map((label, i) => (
                    <label key={label}>
                      <input type="checkbox" checked={ticks[i]}
                        onChange={(e) => setTicks((t) => t.map((v, j) => (j === i ? e.target.checked : v)))} />
                      <span>{label}</span>
                    </label>
                  ))}
                </fieldset>
                <div className="review-actions">
                  <Button variant="primary" icon="check" disabled={!allTicked}
                    title={allTicked ? undefined : 'Tick every item in the checklist first'}
                    onClick={() => setConfirming('approve')}>Approve as Verified Farmer</Button>
                  <Button variant="danger" aria-expanded={rejecting} onClick={() => setRejecting((r) => !r)}>Reject</Button>
                </div>
                {rejecting && (
                  <div className="verify-reject">
                    <label className="form-label" htmlFor="reject-reason">Reason</label>
                    <select id="reject-reason" className="form-input" value={reason}
                      onChange={(e) => setReason(e.target.value as RejectReason)}>
                      {REJECT_REASONS.map((r) => <option key={r.id} value={r.id}>{r.label}</option>)}
                    </select>
                    <label className="form-label" htmlFor="reject-message">Message to the farmer</label>
                    <textarea id="reject-message" className="form-input" rows={3} maxLength={500} value={message}
                      aria-invalid={message.length > 0 && !messageOk}
                      placeholder="e.g. The photo of your ID is blurry, so the name can't be read. Please take a new photo in good light with all four corners showing."
                      onChange={(e) => setMessage(e.target.value)} />
                    <p className="cell-sub">Required (at least {MIN_REJECT_MESSAGE} characters). The farmer sees this message and can fix their submission and send it again.</p>
                    <div><Button variant="danger" disabled={!messageOk} onClick={() => setConfirming('reject')}>Send rejection</Button></div>
                  </div>
                )}
                <p className="cell-sub">Your name and the time are saved with the decision. The farmer gets a notification either way.</p>
              </div>
            ) : (
              <dl className="baseline-facts">
                <dt>Decision</dt><dd>{app.status === 'approved' ? 'Approved' : 'Rejected'} by {app.decidedByName ?? '—'} on {date(app.decidedAt)}</dd>
                {app.status === 'rejected' && <><dt>Reason</dt><dd>{app.rejectReasonLabel ?? '—'}</dd>
                  <dt>Message</dt><dd>{app.rejectMessage ?? '—'}</dd></>}
              </dl>
            )}
          </PageSection>

          {app.history.length > 0 && (
            <PageSection title="Earlier applications">
              <ul className="verify-history" role="list">
                {app.history.map((h) => (
                  <li key={h.applicationId}>
                    <Link to={`/verification/${h.applicationId}`}>Submission {h.attempt}</Link>{' '}
                    <span className={`badge ${APPLICATION_STATUS_BADGE[h.status]}`}>{APPLICATION_STATUS_LABEL[h.status]}</span>
                    <div className="cell-sub">
                      Sent {date(h.submittedAt)}{h.decidedAt ? ` · decided ${date(h.decidedAt)} by ${h.decidedByName ?? '—'}` : ''}
                      {h.rejectReasonLabel ? ` · ${h.rejectReasonLabel}: ${h.rejectMessage ?? ''}` : ''}
                    </div>
                  </li>
                ))}
              </ul>
            </PageSection>
          )}
        </div>
      </div>

      <ConfirmDialog
        isOpen={confirming !== null}
        onClose={() => setConfirming(null)}
        onConfirm={run}
        variant={confirming === 'reject' ? 'danger' : 'primary'}
        title={confirming === 'reject' ? 'Reject this application?' : 'Approve as Verified Farmer?'}
        message={confirming === 'reject'
          ? 'The farmer is notified with your message and can fix their submission and send it again.'
          : "The account becomes a Verified Farmer: its shared scans count toward outbreak levels and it can post in the community. The farmer is notified."}
        confirmText={confirming === 'reject' ? 'Send rejection' : 'Approve'}
      />
    </div>
  );
}
