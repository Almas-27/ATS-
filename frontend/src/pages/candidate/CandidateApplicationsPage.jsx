import React, { useEffect, useState } from 'react';
import { FileCheck2, History } from 'lucide-react';
import { applicationApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import StatusBadge, { formatDate, formatDateTime } from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import { EmptyState, LoadingSpinner, MatchScoreBar, Pagination } from '../../components/UI';

export default function CandidateApplicationsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [historyApp, setHistoryApp] = useState(null);
  const [history, setHistory] = useState([]);

  useEffect(() => {
    setLoading(true);
    applicationApi
      .mine({ page, size: 10 })
      .then(setData)
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [page]);

  const openTimeline = async (app) => {
    setHistoryApp(app);
    setHistory([]);
    try {
      const list = await applicationApi.getHistory(app.id);
      setHistory(list);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Applications</h1>
          <p className="page-subtitle">Follow every application through Applied → Shortlisted → Interview → Selected.</p>
        </div>
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner />
        ) : data.content.length === 0 ? (
          <EmptyState
            icon={FileCheck2}
            title="You haven't applied to any jobs yet"
            description="Browse open roles and submit your first application."
          />
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Job Role</th>
                    <th>Company</th>
                    <th>Location</th>
                    <th>Match Score</th>
                    <th>Status</th>
                    <th>Applied</th>
                    <th>Timeline</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((app) => (
                    <tr key={app.id}>
                      <td style={{ fontWeight: 600 }}>{app.jobTitle}</td>
                      <td>{app.companyName}</td>
                      <td>{app.jobLocation}</td>
                      <td title={app.matchExplanation}><MatchScoreBar score={app.matchScore} /></td>
                      <td><StatusBadge value={app.status} /></td>
                      <td>{formatDate(app.appliedAt)}</td>
                      <td>
                        <button className="btn btn-secondary btn-sm" onClick={() => openTimeline(app)}>
                          <History size={13} /> History
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onPageChange={setPage}
            />
          </>
        )}
      </div>

      <Modal
        open={Boolean(historyApp)}
        title={`Status Timeline — ${historyApp?.jobTitle || ''}`}
        onClose={() => setHistoryApp(null)}
        maxWidth={500}
      >
        {history.length === 0 ? (
          <LoadingSpinner label="Loading history..." />
        ) : (
          <div className="timeline">
            {history.map((h) => (
              <div key={h.id} className="timeline-item">
                <div className="timeline-dot" />
                <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                  {h.fromStatus && <StatusBadge value={h.fromStatus} />}
                  {h.fromStatus && <span style={{ color: '#94a3b8' }}>→</span>}
                  <StatusBadge value={h.toStatus} />
                </div>
                <div style={{ fontSize: 12, color: '#64748b', marginTop: 4 }}>
                  {formatDateTime(h.changedAt)}
                </div>
                {h.remarks && <p style={{ fontSize: 13, marginTop: 4 }}>{h.remarks}</p>}
              </div>
            ))}
          </div>
        )}
      </Modal>
    </div>
  );
}
