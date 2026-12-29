import React, { useEffect, useState } from 'react';
import { Download, FileText, Trash2, Upload } from 'lucide-react';
import { candidateApi, resumeApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatDate } from '../../components/StatusBadge';
import { LoadingSpinner } from '../../components/UI';

export default function CandidateProfilePage() {
  const toast = useToast();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [resumes, setResumes] = useState([]);

  const [form, setForm] = useState({
    phone: '',
    location: '',
    headline: '',
    yearsOfExperience: 0,
    summary: '',
    linkedinUrl: '',
    portfolioUrl: '',
    skillsText: '',
  });

  const loadData = async () => {
    setLoading(true);
    try {
      const [profile, resumeList] = await Promise.all([
        candidateApi.getMyProfile(),
        resumeApi.mine(),
      ]);
      setForm({
        phone: profile.phone || '',
        location: profile.location || '',
        headline: profile.headline || '',
        yearsOfExperience: profile.yearsOfExperience ?? 0,
        summary: profile.summary || '',
        linkedinUrl: profile.linkedinUrl || '',
        portfolioUrl: profile.portfolioUrl || '',
        skillsText: (profile.skills || []).map((s) => s.skillName).join(', '),
      });
      setResumes(resumeList);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setSaving(true);
    const skills = form.skillsText
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .map((skillName) => ({ skillName, proficiencyLevel: 'INTERMEDIATE' }));

    try {
      await candidateApi.updateMyProfile({
        phone: form.phone,
        location: form.location,
        headline: form.headline,
        yearsOfExperience: Number(form.yearsOfExperience) || 0,
        summary: form.summary,
        linkedinUrl: form.linkedinUrl,
        portfolioUrl: form.portfolioUrl,
        skills,
      });
      toast.success('Profile updated successfully');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setSaving(false);
    }
  };

  const handleFileUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      await resumeApi.upload(file);
      toast.success('Resume PDF uploaded & indexed for skill matching!');
      const list = await resumeApi.mine();
      setResumes(list);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleDeleteResume = async (id) => {
    if (!window.confirm('Delete this resume?')) return;
    try {
      await resumeApi.remove(id);
      toast.success('Resume deleted');
      setResumes((prev) => prev.filter((r) => r.id !== id));
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  if (loading) return <LoadingSpinner label="Loading profile..." />;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Profile &amp; Resume</h1>
          <p className="page-subtitle">Keep your skills and PDF resume up to date for accurate job matching.</p>
        </div>
      </div>

      <div style={{ display: 'grid', gap: 20 }}>
        <div className="card">
          <h3 className="card-title">Professional Profile</h3>
          <form onSubmit={handleSaveProfile} className="form-grid">
            <div className="form-group full">
              <label className="form-label">Headline</label>
              <input
                className="form-input"
                value={form.headline}
                onChange={(e) => setForm({ ...form, headline: e.target.value })}
                placeholder="e.g. Fresher Java Full Stack Developer | Spring Boot & React"
              />
            </div>
            <div className="form-group">
              <label className="form-label">Phone</label>
              <input
                className="form-input"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Location</label>
              <input
                className="form-input"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">Years of Experience</label>
              <input
                type="number"
                min="0"
                className="form-input"
                value={form.yearsOfExperience}
                onChange={(e) => setForm({ ...form, yearsOfExperience: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label className="form-label">LinkedIn URL</label>
              <input
                className="form-input"
                value={form.linkedinUrl}
                onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })}
                placeholder="https://linkedin.com/in/yourprofile"
              />
            </div>
            <div className="form-group full">
              <label className="form-label">Portfolio / GitHub URL</label>
              <input
                className="form-input"
                value={form.portfolioUrl}
                onChange={(e) => setForm({ ...form, portfolioUrl: e.target.value })}
                placeholder="https://github.com/yourusername"
              />
            </div>
            <div className="form-group full">
              <label className="form-label">Skills (comma-separated)</label>
              <input
                className="form-input"
                value={form.skillsText}
                onChange={(e) => setForm({ ...form, skillsText: e.target.value })}
                placeholder="Java, Spring Boot, MySQL, React, REST API, Git"
              />
            </div>
            <div className="form-group full">
              <label className="form-label">Professional Summary</label>
              <textarea
                className="form-textarea"
                rows={4}
                value={form.summary}
                onChange={(e) => setForm({ ...form, summary: e.target.value })}
                placeholder="Highlight your projects, internships, and core strengths..."
              />
            </div>
            <div className="form-group full">
              <button type="submit" className="btn btn-primary" disabled={saving} style={{ justifySelf: 'start' }}>
                {saving ? 'Saving...' : 'Save Profile'}
              </button>
            </div>
          </form>
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12, marginBottom: 16 }}>
            <div>
              <h3 className="card-title" style={{ marginBottom: 2 }}>PDF Resumes</h3>
              <span style={{ fontSize: 12.5, color: '#64748b' }}>Max 5 MB · Valid PDF only · Latest upload becomes active</span>
            </div>
            <label className="btn btn-primary" style={{ cursor: 'pointer' }}>
              <Upload size={15} /> {uploading ? 'Uploading...' : 'Upload PDF Resume'}
              <input type="file" accept="application/pdf,.pdf" hidden onChange={handleFileUpload} disabled={uploading} />
            </label>
          </div>

          {resumes.length === 0 ? (
            <p style={{ color: '#64748b', fontSize: 13.5 }}>No resumes uploaded yet.</p>
          ) : (
            <div style={{ display: 'grid', gap: 10 }}>
              {resumes.map((r) => (
                <div
                  key={r.id}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    border: '1px solid #e2e8f0',
                    borderRadius: 8,
                    padding: '12px 14px',
                    flexWrap: 'wrap',
                    gap: 10,
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                    <FileText size={20} color="#4f46e5" />
                    <div>
                      <div style={{ fontWeight: 600 }}>
                        {r.fileName}{' '}
                        {r.active && <span className="badge badge-green" style={{ marginLeft: 6 }}>Active</span>}
                      </div>
                      <div style={{ fontSize: 12, color: '#64748b' }}>
                        {(r.fileSizeBytes / 1024).toFixed(1)} KB · Uploaded {formatDate(r.uploadedAt)}
                      </div>
                    </div>
                  </div>
                  <div className="actions-row">
                    <button className="btn btn-secondary btn-sm" onClick={() => resumeApi.download(r.id, r.fileName)}>
                      <Download size={13} /> Download
                    </button>
                    <button className="btn btn-danger btn-sm" onClick={() => handleDeleteResume(r.id)}>
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
