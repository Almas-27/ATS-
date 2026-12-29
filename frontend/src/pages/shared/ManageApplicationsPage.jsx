import React, { useEffect, useState } from 'react';
import { CalendarPlus, Download, FileCheck2, History, RefreshCw } from 'lucide-react';
import { applicationApi, interviewApi, resumeApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import StatusBadge, { formatDate, formatDateTime, formatEnum } from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import { EmptyState, LoadingSpinner, MatchScoreBar, Pagination } from '../../components/UI';

export default function ManageApplicationsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const [statusModalApp, setStatusModalApp] = useState(null);
  const [targetStatus, setTargetStatus] = useState('');
  const [remarks, setRemarks] = useState('');

  const [historyModalApp, setHistoryModalApp] = useState(null);
  const [historyList, setHistoryList] = useState([]);

  const [scheduleApp, setScheduleApp] = useState(null);
  const [interviewForm, setInterviewForm] = useState({
    roundName: 'Technical Round 1',
    scheduledAt: '',
    durationMinutes: 60,
    mode: 'VIDEO',
    meetingLink: '',
    location: '',
    interviewerName: '',
    interviewerEmail: '',
  });

  const loadApplications = () => {
    setLoading(true);
    applicationApi
      .list({ status: statusFilter || undefined, page, size: 12, sortBy: 'matchScore', sortDir: 'desc' })
      .then(setData)
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadApplications();
  }, [statusFilter, page]);

  const openStatusModal = (app) => {
    setStatusModalApp(app);
    setTargetStatus(app.allowedNextStatuses?.[0] || '');
    setRemarks('');
  };

  const handleUpdateStatus = async (e) => {
    e.preventDefault();
    try {
      await applicationApi.updateStatus(statusModalApp.id, { status: targetStatus, remarks });
      toast.success(`Application moved to ${formatEnum(targetStatus)}`);
      setStatusModalApp(null);
      loadApplications();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const openHistory = async (app) => {
    setHistoryModalApp(app);
    setHistoryList([]);
    try {
      const list = await applicationApi.getHistory(app.id);
      setHistoryList(list);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleScheduleInterview = async (e) => {
    e.preventDefault();
    try {
      await interviewApi.schedule({
        applicationId: scheduleApp.id,
        ...interviewForm,
        durationMinutes: Number(interviewForm.durationMinutes) || 60,
      });
      toast.success('Interview scheduled!');
      setScheduleApp(null);
      loadApplications();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Candidate Applications</h1>
          <p className="page-subtitle">
            Sorted by transparent skill-match score. Manage workflow transitions, resumes, and interviews.
          </p>
        </div>
      </div>

      <div className="card">
        <div className="filter-bar">
          <select
            className="form-select"
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setPage(0);
            }}
          >
            <option value="">All Statuses</option>
            <option value="APPLIED">Applied</option>
            <option value="SHORTLISTED">Shortlisted</option>
            <option value="INTERVIEW_SCHEDULED">Interview Scheduled</option>
            <option value="SELECTED">Selected</option>
            <option value="REJECTED">Rejected</option>
          </select>
          <button className="btn btn-secondary btn-sm" onClick={loadApplications}>
            <RefreshCw size={14} /> Refresh
          </button>
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : data.content.length === 0 ? (
          <EmptyState icon={FileCheck2} title="No applications found" description="Applications matching your filter will appear here." />
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Candidate</th>
                    <th>Job Role</th>
                    <th>Match Score</th>
                    <th>Status</th>
                    <th>Resume</th>
                    <th>Applied</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((app) => (
                    <tr key={app.id}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{app.candidateName}</div>
                        <div style={{ fontSize: 12, color: '#64748b' }}>
                          {app.candidateEmail} · {app.candidateExperience} yrs
                        </div>
                      </td>
                      <td>
                        <div style={{ fontWeight: 500 }}>{app.jobTitle}</div>
                        <div style={{ fontSize: 12, color: '#64748b' }}>{app.companyName}</div>
                      </td>
                      <td title={app.matchExplanation}>
                        <MatchScoreBar score={app.matchScore} />
                      </td>
                      <td><StatusBadge value={app.status} /></td>
                      <td>
                        {app.resumeId ? (
                          <button
                            className="btn btn-secondary btn-sm"
                            onClick={() => resumeApi.download(app.resumeId, app.resumeFileName)}
                          >
                            <Download size={13} /> PDF
                          </button>
                        ) : (
                          <span style={{ color: '#94a3b8', fontSize: 12 }}>None</span>
                        )}
                      </td>
                      <td>{formatDate(app.appliedAt)}</td>
                      <td>
                        <div className="actions-row">
                          {app.allowedNextStatuses?.length > 0 && (
                            <button className="btn btn-primary btn-sm" onClick={() => openStatusModal(app)}>
                              Update Status
                            </button>
                          )}
                          {app.status !== 'REJECTED' && app.status !== 'SELECTED' && (
                            <button
                              className="btn btn-secondary btn-sm"
                              onClick={() => {
                                setScheduleApp(app);
                                setInterviewForm({
                                  roundName: 'Technical Round 1',
                                  scheduledAt: '',
                                  durationMinutes: 60,
                                  mode: 'VIDEO',
                                  meetingLink: '',
                                  location: '',
                                  interviewerName: '',
                                  interviewerEmail: '',
                                });
                              }}
                              title="Schedule Interview"
                            >
                              <CalendarPlus size={14} />
                            </button>
                          )}
                          <button className="btn btn-secondary btn-sm" onClick={() => openHistory(app)} title="View History">
                            <History size={14} />
                          </button>
                        </div>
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

      {/* Update Status Modal */}
      <Modal
        open={Boolean(statusModalApp)}
        title={`Update Status — ${statusModalApp?.candidateName || ''}`}
        onClose={() => setStatusModalApp(null)}
        maxWidth={480}
        footer={
          <>
            <button className="btn btn-secondary" onClick={() => setStatusModalApp(null)}>Cancel</button>
            <button className="btn btn-primary" form="status-form" type="submit">Save Transition</button>
          </>
        }
      >
        {statusModalApp && (
          <form id="status-form" onSubmit={handleUpdateStatus} className="form-group" style={{ gap: 14 }}>
            <div className="alert-info">
              <strong>Match Explanation:</strong> {statusModalApp.matchExplanation}
            </div>
            <div className="form-group">
              <label className="form-label">Next Status</label>
              <select
                className="form-select"
                required
                value={targetStatus}
                onChange={(e) => setTargetStatus(e.target.value)}
              >
                {statusModalApp.allowedNextStatuses.map((s) => (
                  <option key={s} value={s}>{formatEnum(s)}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Remarks / Reason</label>
              <textarea
                className="form-textarea"
                value={remarks}
                onChange={(e) => setRemarks(e.target.value)}
                placeholder="Add notes for the audit trail..."
              />
            </div>
          </form>
        )}
      </Modal>

      {/* Schedule Interview Modal */}
      <Modal
        open={Boolean(scheduleApp)}
        title={`Schedule Interview — ${scheduleApp?.candidateName || ''}`}
        onClose={() => setScheduleApp(null)}
        footer={
          <>
            <button className="btn btn-secondary" onClick={() => setScheduleApp(null)}>Cancel</button>
            <button className="btn btn-primary" form="schedule-form" type="submit">Schedule Interview</button>
          </>
        }
      >
        <form id="schedule-form" onSubmit={handleScheduleInterview} className="form-grid">
          <div className="form-group full">
            <label className="form-label">Round Name *</label>
            <input
              className="form-input"
              required
              value={interviewForm.roundName}
              onChange={(e) => setInterviewForm({ ...interviewForm, roundName: e.target.value })}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Date &amp; Time *</label>
            <input
              type="datetime-local"
              className="form-input"
              required
              value={interviewForm.scheduledAt}
              onChange={(e) => setInterviewForm({ ...interviewForm, scheduledAt: e.target.value })}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Duration (minutes)</label>
            <input
              type="number"
              min="15"
              className="form-input"
              value={interviewForm.durationMinutes}
              onChange={(e) => setInterviewForm({ ...interviewForm, durationMinutes: e.target.value })}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Mode *</label>
            <select
              className="form-select"
              value={interviewForm.mode}
              onChange={(e) => setInterviewForm({ ...interviewForm, mode: e.target.value })}
            >
              <option value="VIDEO">Video Call</option>
              <option value="IN_PERSON">In Person</option>
              <option value="PHONE">Phone</option>
            </select>
          </div>
          <div className="form-group">
            <label className="form-label">{interviewForm.mode === 'IN_PERSON' ? 'Office Location' : 'Meeting Link'}</label>
            <input
              className="form-input"
              value={interviewForm.mode === 'IN_PERSON' ? interviewForm.location : interviewForm.meetingLink}
              onChange={(e) =>
                setInterviewForm(
                  interviewForm.mode === 'IN_PERSON'
                    ? { ...interviewForm, location: e.target.value }
                    : { ...interviewForm, meetingLink: e.target.value }
                )
              }
              placeholder={interviewForm.mode === 'IN_PERSON' ? 'Room 3B, HQ' : 'https://meet.google.com/...'}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Interviewer Name *</label>
            <input
              className="form-input"
              required
              value={interviewForm.interviewerName}
              onChange={(e) => setInterviewForm({ ...interviewForm, interviewerName: e.target.value })}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Interviewer Email *</label>
            <input
              type="email"
              className="form-input"
              required
              value={interviewForm.interviewerEmail}
              onChange={(e) => setInterviewForm({ ...interviewForm, interviewerEmail: e.target.value })}
            />
          </div>
        </form>
      </Modal>

      {/* Audit History Modal */}
      <Modal
        open={Boolean(historyModalApp)}
        title={`Application History — ${historyModalApp?.candidateName || ''}`}
        onClose={() => setHistoryModalApp(null)}
        maxWidth={520}
      >
        {historyList.length === 0 ? (
          <LoadingSpinner label="Loading timeline..." />
        ) : (
          <div className="timeline">
            {historyList.map((h) => (
              <div key={h.id} className="timeline-item">
                <div className="timeline-dot" />
                <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                  {h.fromStatus && <StatusBadge value={h.fromStatus} />}
                  {h.fromStatus && <span style={{ color: '#94a3b8' }}>→</span>}
                  <StatusBadge value={h.toStatus} />
                </div>
                <div style={{ fontSize: 12, color: '#64748b', marginTop: 4 }}>
                  By <strong>{h.changedByName}</strong> ({h.changedByRole}) · {formatDateTime(h.changedAt)}
                </div>
                {h.remarks && <p style={{ fontSize: 13, marginTop: 4, color: '#334155' }}>{h.remarks}</p>}
              </div>
            ))}
          </div>
        )}
      </Modal>
    </div>
  );
}
