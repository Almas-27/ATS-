import React, { useEffect, useState } from 'react';
import { Briefcase, MapPin, Pencil, Plus, Trash2 } from 'lucide-react';
import { jobsApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import StatusBadge, { formatDate, formatEnum } from '../../components/StatusBadge';
import Modal from '../../components/Modal';
import { EmptyState, LoadingSpinner, Pagination } from '../../components/UI';

const EMPTY_FORM = {
  title: '',
  description: '',
  location: '',
  employmentType: 'FULL_TIME',
  minExperience: 0,
  maxExperience: '',
  salaryMin: '',
  salaryMax: '',
  status: 'OPEN',
  skillsText: '',
};

export default function ManageJobsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const isRecruiter = user?.role === 'RECRUITER';

  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const loadJobs = () => {
    setLoading(true);
    jobsApi
      .mine({ page, size: 10 })
      .then(setData)
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadJobs();
  }, [page]);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setModalOpen(true);
  };

  const openEdit = (job) => {
    setEditingId(job.id);
    setForm({
      title: job.title,
      description: job.description,
      location: job.location,
      employmentType: job.employmentType,
      minExperience: job.minExperience ?? 0,
      maxExperience: job.maxExperience ?? '',
      salaryMin: job.salaryMin ?? '',
      salaryMax: job.salaryMax ?? '',
      status: job.status,
      skillsText: (job.requiredSkills || [])
        .map((s) => `${s.skillName}:${s.weight}`)
        .join(', '),
    });
    setModalOpen(true);
  };

  const parseSkills = (text) =>
    text
      .split(',')
      .map((item) => item.trim())
      .filter(Boolean)
      .map((item) => {
        const [name, rawWeight] = item.split(':');
        const weight = Math.min(5, Math.max(1, Number(rawWeight) || 1));
        return { skillName: name.trim(), required: true, weight };
      });

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    const payload = {
      title: form.title,
      description: form.description,
      location: form.location,
      employmentType: form.employmentType,
      minExperience: Number(form.minExperience) || 0,
      maxExperience: form.maxExperience === '' ? null : Number(form.maxExperience),
      salaryMin: form.salaryMin === '' ? null : Number(form.salaryMin),
      salaryMax: form.salaryMax === '' ? null : Number(form.salaryMax),
      status: form.status,
      requiredSkills: parseSkills(form.skillsText),
    };

    try {
      if (editingId) {
        await jobsApi.update(editingId, payload);
        toast.success('Job updated successfully');
      } else {
        await jobsApi.create(payload);
        toast.success('Job posted successfully');
      }
      setModalOpen(false);
      loadJobs();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (job) => {
    if (!window.confirm(`Delete job posting "${job.title}"? This also removes its applications.`)) return;
    try {
      await jobsApi.remove(job.id);
      toast.success('Job deleted');
      loadJobs();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">{isRecruiter ? 'My Job Postings' : 'All Job Postings'}</h1>
          <p className="page-subtitle">
            Create, edit, weight required skills, and manage job availability.
          </p>
        </div>
        {isRecruiter && (
          <button className="btn btn-primary" onClick={openCreate}>
            <Plus size={16} /> Post New Job
          </button>
        )}
      </div>

      <div className="card">
        {loading ? (
          <LoadingSpinner />
        ) : data.content.length === 0 ? (
          <EmptyState
            icon={Briefcase}
            title="No job postings yet"
            description="Publish your first role with required skills to start receiving applications."
            action={
              isRecruiter && (
                <button className="btn btn-primary" onClick={openCreate}>
                  <Plus size={16} /> Create Job
                </button>
              )
            }
          />
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Role</th>
                    <th>Company</th>
                    <th>Type</th>
                    <th>Skills</th>
                    <th>Applicants</th>
                    <th>Status</th>
                    <th>Posted</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((job) => (
                    <tr key={job.id}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{job.title}</div>
                        <div style={{ fontSize: 12, color: '#64748b', display: 'flex', alignItems: 'center', gap: 4 }}>
                          <MapPin size={12} /> {job.location}
                        </div>
                      </td>
                      <td>{job.companyName}</td>
                      <td>{formatEnum(job.employmentType)}</td>
                      <td>
                        <div className="tag-list">
                          {(job.requiredSkills || []).slice(0, 4).map((s) => (
                            <span key={s.skillId} className="tag">
                              {s.skillName} (w{s.weight})
                            </span>
                          ))}
                          {(job.requiredSkills || []).length > 4 && (
                            <span className="tag">+{job.requiredSkills.length - 4}</span>
                          )}
                        </div>
                      </td>
                      <td style={{ fontWeight: 600 }}>{job.applicationCount}</td>
                      <td><StatusBadge value={job.status} /></td>
                      <td>{formatDate(job.createdAt)}</td>
                      <td>
                        <div className="actions-row">
                          <button className="btn btn-secondary btn-sm" onClick={() => openEdit(job)}>
                            <Pencil size={13} /> Edit
                          </button>
                          <button className="btn btn-danger btn-sm" onClick={() => handleDelete(job)}>
                            <Trash2 size={13} />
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

      <Modal
        open={modalOpen}
        title={editingId ? 'Edit Job Posting' : 'Create Job Posting'}
        onClose={() => setModalOpen(false)}
        footer={
          <>
            <button className="btn btn-secondary" onClick={() => setModalOpen(false)}>
              Cancel
            </button>
            <button className="btn btn-primary" form="job-form" type="submit" disabled={saving}>
              {saving ? 'Saving...' : editingId ? 'Save Changes' : 'Publish Job'}
            </button>
          </>
        }
      >
        <form id="job-form" onSubmit={handleSave} className="form-grid">
          <div className="form-group full">
            <label className="form-label">Job Title *</label>
            <input
              className="form-input"
              required
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              placeholder="e.g. Junior Java Full Stack Developer"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Location *</label>
            <input
              className="form-input"
              required
              value={form.location}
              onChange={(e) => setForm({ ...form, location: e.target.value })}
              placeholder="Bengaluru / Remote"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Employment Type *</label>
            <select
              className="form-select"
              value={form.employmentType}
              onChange={(e) => setForm({ ...form, employmentType: e.target.value })}
            >
              <option value="FULL_TIME">Full Time</option>
              <option value="PART_TIME">Part Time</option>
              <option value="CONTRACT">Contract</option>
              <option value="INTERNSHIP">Internship</option>
              <option value="REMOTE">Remote</option>
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Min Experience (years)</label>
            <input
              type="number"
              min="0"
              className="form-input"
              value={form.minExperience}
              onChange={(e) => setForm({ ...form, minExperience: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Max Experience (years)</label>
            <input
              type="number"
              min="0"
              className="form-input"
              value={form.maxExperience}
              onChange={(e) => setForm({ ...form, maxExperience: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Salary Min</label>
            <input
              type="number"
              min="0"
              className="form-input"
              value={form.salaryMin}
              onChange={(e) => setForm({ ...form, salaryMin: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Salary Max</label>
            <input
              type="number"
              min="0"
              className="form-input"
              value={form.salaryMax}
              onChange={(e) => setForm({ ...form, salaryMax: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Status</label>
            <select
              className="form-select"
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value })}
            >
              <option value="OPEN">Open</option>
              <option value="DRAFT">Draft</option>
              <option value="CLOSED">Closed</option>
            </select>
          </div>

          <div className="form-group full">
            <label className="form-label">
              Required Skills with optional weight (1–5)
            </label>
            <input
              className="form-input"
              value={form.skillsText}
              onChange={(e) => setForm({ ...form, skillsText: e.target.value })}
              placeholder="Java:3, Spring Boot:3, MySQL:2, React:2, Docker:1"
            />
            <span style={{ fontSize: 12, color: '#64748b' }}>
              Format: <code>SkillName:Weight</code> separated by commas. Used transparently in the resume-to-job match score.
            </span>
          </div>

          <div className="form-group full">
            <label className="form-label">Description *</label>
            <textarea
              className="form-textarea"
              required
              rows={5}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              placeholder="Describe responsibilities, tech stack, and qualifications..."
            />
          </div>
        </form>
      </Modal>
    </div>
  );
}
