import React, { useEffect, useState } from 'react';
import { Briefcase, Clock, MapPin, Search, Sparkles } from 'lucide-react';
import { applicationApi, candidateApi, jobsApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatEnum } from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import { EmptyState, LoadingSpinner, MatchScoreBar, Pagination } from '../../components/UI';

export default function BrowseJobsPage() {
  const toast = useToast();
  const [filters, setFilters] = useState({ title: '', location: '', skill: '', employmentType: '' });
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);

  const [selectedJob, setSelectedJob] = useState(null);
  const [matchPreview, setMatchPreview] = useState(null);
  const [matchLoading, setMatchLoading] = useState(false);
  const [coverLetter, setCoverLetter] = useState('');
  const [applying, setApplying] = useState(false);

  const fetchJobs = (targetPage = page) => {
    setLoading(true);
    jobsApi
      .search({
        title: filters.title || undefined,
        location: filters.location || undefined,
        skill: filters.skill || undefined,
        employmentType: filters.employmentType || undefined,
        status: 'OPEN',
        page: targetPage,
        size: 9,
      })
      .then(setData)
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchJobs(page);
  }, [page]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchJobs(0);
  };

  const openApplyModal = async (job) => {
    setSelectedJob(job);
    setCoverLetter('');
    setMatchPreview(null);
    setMatchLoading(true);
    try {
      const match = await candidateApi.previewMatch(job.id);
      setMatchPreview(match);
    } catch {
      setMatchPreview(null);
    } finally {
      setMatchLoading(false);
    }
  };

  const handleApply = async (e) => {
    e.preventDefault();
    setApplying(true);
    try {
      await applicationApi.apply({ jobId: selectedJob.id, coverLetter });
      toast.success('Application submitted successfully!');
      setSelectedJob(null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setApplying(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Browse Open Jobs</h1>
          <p className="page-subtitle">Search by title, location, skill, or employment type. Preview your match score before applying.</p>
        </div>
      </div>

      <form onSubmit={handleSearch} className="card filter-bar" style={{ marginBottom: 20 }}>
        <input
          className="form-input"
          placeholder="Job title..."
          value={filters.title}
          onChange={(e) => setFilters({ ...filters, title: e.target.value })}
        />
        <input
          className="form-input"
          placeholder="Location..."
          value={filters.location}
          onChange={(e) => setFilters({ ...filters, location: e.target.value })}
        />
        <input
          className="form-input"
          placeholder="Skill (e.g. java)"
          value={filters.skill}
          onChange={(e) => setFilters({ ...filters, skill: e.target.value })}
        />
        <select
          className="form-select"
          value={filters.employmentType}
          onChange={(e) => setFilters({ ...filters, employmentType: e.target.value })}
        >
          <option value="">All Types</option>
          <option value="FULL_TIME">Full Time</option>
          <option value="PART_TIME">Part Time</option>
          <option value="CONTRACT">Contract</option>
          <option value="INTERNSHIP">Internship</option>
          <option value="REMOTE">Remote</option>
        </select>
        <button type="submit" className="btn btn-primary">
          <Search size={15} /> Search
        </button>
      </form>

      {loading ? (
        <LoadingSpinner label="Searching open roles..." />
      ) : data.content.length === 0 ? (
        <EmptyState icon={Briefcase} title="No matching jobs found" description="Try broadening your search filters." />
      ) : (
        <>
          <div className="jobs-grid">
            {data.content.map((job) => (
              <div key={job.id} className="job-card">
                <div>
                  <h3 style={{ fontSize: 16, fontWeight: 700 }}>{job.title}</h3>
                  <div style={{ color: '#4f46e5', fontWeight: 600, fontSize: 13, marginTop: 2 }}>{job.companyName}</div>
                </div>
                <div className="job-meta">
                  <span><MapPin size={13} /> {job.location}</span>
                  <span><Clock size={13} /> {formatEnum(job.employmentType)}</span>
                  <span>Exp: {job.minExperience}{job.maxExperience ? `–${job.maxExperience}` : '+'} yrs</span>
                </div>
                <p style={{ color: '#475569', fontSize: 13, flex: 1 }}>
                  {job.description.length > 130 ? `${job.description.slice(0, 130)}...` : job.description}
                </p>
                <div className="tag-list">
                  {(job.requiredSkills || []).map((s) => (
                    <span key={s.skillId} className="tag">{s.skillName}</span>
                  ))}
                </div>
                <button className="btn btn-primary" onClick={() => openApplyModal(job)}>
                  <Sparkles size={14} /> Check Match &amp; Apply
                </button>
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

      <Modal
        open={Boolean(selectedJob)}
        title={selectedJob?.title || ''}
        onClose={() => setSelectedJob(null)}
        footer={
          <>
            <button className="btn btn-secondary" onClick={() => setSelectedJob(null)}>Cancel</button>
            <button className="btn btn-primary" form="apply-form" type="submit" disabled={applying}>
              {applying ? 'Submitting...' : 'Submit Application'}
            </button>
          </>
        }
      >
        {selectedJob && (
          <form id="apply-form" onSubmit={handleApply} className="form-group" style={{ gap: 14 }}>
            <div style={{ fontSize: 13, color: '#64748b' }}>
              <strong>{selectedJob.companyName}</strong> · {selectedJob.location} · {formatEnum(selectedJob.employmentType)}
            </div>
            <p style={{ fontSize: 13.5, color: '#334155', whiteSpace: 'pre-line' }}>{selectedJob.description}</p>

            <div className="card" style={{ background: '#f8fafc', padding: 14 }}>
              <div style={{ fontSize: 12.5, fontWeight: 700, marginBottom: 8 }}>
                Transparent Skill-Match Breakdown (Deterministic Weighted Overlap)
              </div>
              {matchLoading ? (
                <span style={{ fontSize: 13, color: '#64748b' }}>Calculating your match score...</span>
              ) : matchPreview ? (
                <div style={{ display: 'grid', gap: 8 }}>
                  <MatchScoreBar score={matchPreview.score} />
                  <p style={{ fontSize: 12.5, color: '#334155' }}>{matchPreview.explanation}</p>
                  {matchPreview.matchedSkills?.length > 0 && (
                    <div className="tag-list">
                      {matchPreview.matchedSkills.map((s) => (
                        <span key={s} className="badge badge-green">✓ {s}</span>
                      ))}
                    </div>
                  )}
                  {matchPreview.missingSkills?.length > 0 && (
                    <div className="tag-list">
                      {matchPreview.missingSkills.map((s) => (
                        <span key={s} className="badge badge-red">Missing: {s}</span>
                      ))}
                    </div>
                  )}
                </div>
              ) : (
                <span style={{ fontSize: 12.5, color: '#64748b' }}>Add skills and upload a PDF resume in your profile to maximize your match score.</span>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Cover Letter (optional)</label>
              <textarea
                className="form-textarea"
                value={coverLetter}
                onChange={(e) => setCoverLetter(e.target.value)}
                placeholder="Briefly share why you're a strong fit for this role..."
              />
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
