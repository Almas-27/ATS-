import React, { useEffect, useState } from 'react';
import { CalendarDays, MessageSquarePlus, Video } from 'lucide-react';
import { interviewApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import StatusBadge, { formatDateTime, formatEnum } from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import { EmptyState, LoadingSpinner, Pagination } from '../../components/UI';

export default function InterviewsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const canManage = user?.role === 'RECRUITER' || user?.role === 'ADMIN';

  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const [feedbackInterview, setFeedbackInterview] = useState(null);
  const [feedbackForm, setFeedbackForm] = useState({
    technicalScore: 4,
    communicationScore: 4,
    problemSolvingScore: 4,
    overallRating: 4,
    strengths: '',
    concerns: '',
    recommendation: 'HIRE',
    comments: '',
  });

  const loadInterviews = () => {
    setLoading(true);
    interviewApi
      .list({ page, size: 15 })
      .then(setData)
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadInterviews();
  }, [page]);

  const handleResultChange = async (id, result) => {
    try {
      await interviewApi.updateResult(id, result);
      toast.success('Interview result updated');
      loadInterviews();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  const handleFeedbackSubmit = async (e) => {
    e.preventDefault();
    try {
      await interviewApi.addFeedback(feedbackInterview.id, {
        ...feedbackForm,
        technicalScore: Number(feedbackForm.technicalScore),
        communicationScore: Number(feedbackForm.communicationScore),
        problemSolvingScore: Number(feedbackForm.problemSolvingScore),
        overallRating: Number(feedbackForm.overallRating),
      });
      toast.success('Feedback submitted');
      setFeedbackInterview(null);
      loadInterviews();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{canManage ? 'Interview Schedule & Feedback' : 'My Interview Schedule'}</h1>
          <p className="page-subtitle">
            {canManage
              ? 'Track scheduled rounds, update results, and submit structured feedback.'
              : 'View your upcoming and completed interview rounds.'}
          </p>
        </div>
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner />
        ) : data.content.length === 0 ? (
          <EmptyState
            icon={CalendarDays}
            title="No interviews scheduled yet"
            description="Scheduled interviews will appear here with date, mode, and interviewer details."
          />
        ) : (
          <>
            <div style={{ display: 'grid', gap: 16 }}>
              {data.content.map((interview) => (
                <div
                  key={interview.id}
                  style={{
                    border: '1px solid #e2e8f0',
                    borderRadius: 10,
                    padding: 18,
                    background: '#fafbff',
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 12 }}>
                    <div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                        <h3 style={{ fontSize: 16, fontWeight: 700 }}>{interview.roundName}</h3>
                        <StatusBadge value={interview.result} />
                      </div>
                      <p style={{ color: '#475569', fontSize: 13.5, marginTop: 4 }}>
                        <strong>{interview.jobTitle}</strong> · {interview.companyName}
                        {canManage && ` · Candidate: ${interview.candidateName}`}
                      </p>
                      <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>
                        {formatDateTime(interview.scheduledAt)} ({interview.durationMinutes} min) · {formatEnum(interview.mode)} ·
                        Interviewer: {interview.interviewerName} ({interview.interviewerEmail})
                      </p>
                      {interview.meetingLink && (
                        <a
                          href={interview.meetingLink}
                          target="_blank"
                          rel="noreferrer"
                          style={{
                            display: 'inline-flex',
                            alignItems: 'center',
                            gap: 5,
                            color: '#4f46e5',
                            fontWeight: 600,
                            fontSize: 13,
                            marginTop: 6,
                          }}
                        >
                          <Video size={14} /> Join Meeting Link
                        </a>
                      )}
                      {interview.location && (
                        <div style={{ fontSize: 13, color: '#475569', marginTop: 4 }}>
                          Location: {interview.location}
                        </div>
                      )}
                    </div>

                    {canManage && (
                      <div className="actions-row" style={{ alignItems: 'flex-start' }}>
                        <select
                          className="form-select"
                          style={{ width: 140, padding: '6px 10px' }}
                          value={interview.result}
                          onChange={(e) => handleResultChange(interview.id, e.target.value)}
                        >
                          <option value="PENDING">Pending</option>
                          <option value="PASSED">Passed</option>
                          <option value="FAILED">Failed</option>
                          <option value="NO_SHOW">No Show</option>
                        </select>
                        <button
                          className="btn btn-primary btn-sm"
                          onClick={() => {
                            setFeedbackInterview(interview);
                            setFeedbackForm({
                              technicalScore: 4,
                              communicationScore: 4,
                              problemSolvingScore: 4,
                              overallRating: 4,
                              strengths: '',
                              concerns: '',
                              recommendation: 'HIRE',
                              comments: '',
                            });
                          }}
                        >
                          <MessageSquarePlus size={14} /> Add Feedback
                        </button>
                      </div>
                    )}
                  </div>

                  {interview.feedback?.length > 0 && (
                    <div style={{ marginTop: 14, paddingTop: 12, borderTop: '1px solid #e2e8f0' }}>
                      <div style={{ fontSize: 12, fontWeight: 700, color: '#475569', marginBottom: 8 }}>
                        FEEDBACK ({interview.feedback.length})
                      </div>
                      <div style={{ display: 'grid', gap: 8 }}>
                        {interview.feedback.map((fb) => (
                          <div key={fb.id} style={{ background: '#fff', border: '1px solid #e2e8f0', borderRadius: 8, padding: 12 }}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8 }}>
                              <span style={{ fontWeight: 600, fontSize: 13 }}>{fb.reviewerName}</span>
                              <StatusBadge value={fb.recommendation} />
                            </div>
                            <div style={{ fontSize: 12.5, color: '#475569', marginTop: 4 }}>
                              Tech: <strong>{fb.technicalScore}/5</strong> · Comm: <strong>{fb.communicationScore}/5</strong> ·
                              Problem Solving: <strong>{fb.problemSolvingScore}/5</strong> · Overall: <strong>{fb.overallRating}/5</strong>
                            </div>
                            {fb.strengths && <div style={{ fontSize: 12.5, marginTop: 4 }}><strong>Strengths:</strong> {fb.strengths}</div>}
                            {fb.concerns && <div style={{ fontSize: 12.5, marginTop: 2 }}><strong>Concerns:</strong> {fb.concerns}</div>}
                            {fb.comments && <div style={{ fontSize: 12.5, marginTop: 2, color: '#334155' }}>{fb.comments}</div>}
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              ))}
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
        open={Boolean(feedbackInterview)}
        title={`Interview Feedback — ${feedbackInterview?.candidateName || ''}`}
        onClose={() => setFeedbackInterview(null)}
        footer={
          <>
            <button className="btn btn-secondary" onClick={() => setFeedbackInterview(null)}>Cancel</button>
            <button className="btn btn-primary" form="feedback-form" type="submit">Submit Feedback</button>
          </>
        }
      >
        <form id="feedback-form" onSubmit={handleFeedbackSubmit} className="form-grid">
          <div className="form-group">
            <label className="form-label">Technical Score (1–5)</label>
            <input type="number" min="1" max="5" className="form-input" value={feedbackForm.technicalScore}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, technicalScore: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">Communication (1–5)</label>
            <input type="number" min="1" max="5" className="form-input" value={feedbackForm.communicationScore}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, communicationScore: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">Problem Solving (1–5)</label>
            <input type="number" min="1" max="5" className="form-input" value={feedbackForm.problemSolvingScore}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, problemSolvingScore: e.target.value })} />
          </div>
          <div className="form-group">
            <label className="form-label">Overall Rating (1–5)</label>
            <input type="number" min="1" max="5" className="form-input" value={feedbackForm.overallRating}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, overallRating: e.target.value })} />
          </div>
          <div className="form-group full">
            <label className="form-label">Recommendation</label>
            <select className="form-select" value={feedbackForm.recommendation}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, recommendation: e.target.value })}>
              <option value="STRONG_HIRE">Strong Hire</option>
              <option value="HIRE">Hire</option>
              <option value="HOLD">Hold</option>
              <option value="NO_HIRE">No Hire</option>
            </select>
          </div>
          <div className="form-group full">
            <label className="form-label">Strengths</label>
            <textarea className="form-textarea" value={feedbackForm.strengths}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, strengths: e.target.value })} />
          </div>
          <div className="form-group full">
            <label className="form-label">Concerns / Areas to Improve</label>
            <textarea className="form-textarea" value={feedbackForm.concerns}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, concerns: e.target.value })} />
          </div>
          <div className="form-group full">
            <label className="form-label">Additional Comments</label>
            <textarea className="form-textarea" value={feedbackForm.comments}
              onChange={(e) => setFeedbackForm({ ...feedbackForm, comments: e.target.value })} />
          </div>
        </form>
      </Modal>
    </div>
  );
}
