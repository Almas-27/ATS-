import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CheckCircle2 } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { getErrorMessage } from '../../api/axiosClient';

export default function RegisterPage() {
  const { register, getHomePath } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const [role, setRole] = useState('CANDIDATE');
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    location: '',
    companyName: '',
    department: '',
    designation: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const payload = { ...form, role };
      const user = await register(payload);
      toast.success('Account created successfully!');
      navigate(getHomePath(user.role), { replace: true });
    } catch (err) {
      setError(getErrorMessage(err, 'Registration failed'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-hero">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, fontWeight: 700, fontSize: 18 }}>
            <div className="brand-mark">AT</div>
            <span>Smart ATS</span>
          </div>
          <h1>Launch your hiring workflow or find your next role.</h1>
          <p>
            Join as a Candidate to upload your PDF resume and track applications, or as a Recruiter to
            publish jobs and manage your pipeline.
          </p>
          <div className="auth-feature-list">
            <div className="auth-feature">
              <CheckCircle2 size={18} color="#818cf8" /> PDF resume upload with instant keyword matching
            </div>
            <div className="auth-feature">
              <CheckCircle2 size={18} color="#818cf8" /> Structured interview scheduling &amp; feedback scorecards
            </div>
            <div className="auth-feature">
              <CheckCircle2 size={18} color="#818cf8" /> Live conversion metrics and pipeline charts
            </div>
          </div>
        </div>
        <div style={{ color: '#94a3b8', fontSize: 13 }}>
          Admin accounts are provisioned securely via environment configuration.
        </div>
      </div>

      <div className="auth-form-side">
        <div className="auth-card">
          <h2>Create account</h2>
          <p className="subtitle">Choose how you want to use Smart ATS</p>

          <div className="role-tabs">
            <button
              type="button"
              className={`role-tab ${role === 'CANDIDATE' ? 'active' : ''}`}
              onClick={() => setRole('CANDIDATE')}
            >
              Candidate
            </button>
            <button
              type="button"
              className={`role-tab ${role === 'RECRUITER' ? 'active' : ''}`}
              onClick={() => setRole('RECRUITER')}
            >
              Recruiter
            </button>
          </div>

          {error && <div className="alert-error">{error}</div>}

          <form onSubmit={handleSubmit} className="form-grid">
            <div className="form-group full">
              <label className="form-label">Full name</label>
              <input
                className="form-input"
                required
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                placeholder="Jane Doe"
              />
            </div>

            <div className="form-group full">
              <label className="form-label">Email address</label>
              <input
                type="email"
                className="form-input"
                required
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="jane@example.com"
              />
            </div>

            <div className="form-group full">
              <label className="form-label">Password (min 8 characters)</label>
              <input
                type="password"
                className="form-input"
                minLength={8}
                required
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                placeholder="At least 8 characters"
              />
            </div>

            {role === 'RECRUITER' ? (
              <>
                <div className="form-group full">
                  <label className="form-label">Company name *</label>
                  <input
                    className="form-input"
                    required
                    value={form.companyName}
                    onChange={(e) => setForm({ ...form, companyName: e.target.value })}
                    placeholder="Acme Technologies"
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Department</label>
                  <input
                    className="form-input"
                    value={form.department}
                    onChange={(e) => setForm({ ...form, department: e.target.value })}
                    placeholder="Engineering"
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Designation</label>
                  <input
                    className="form-input"
                    value={form.designation}
                    onChange={(e) => setForm({ ...form, designation: e.target.value })}
                    placeholder="Talent Lead"
                  />
                </div>
              </>
            ) : (
              <>
                <div className="form-group">
                  <label className="form-label">Phone</label>
                  <input
                    className="form-input"
                    value={form.phone}
                    onChange={(e) => setForm({ ...form, phone: e.target.value })}
                    placeholder="+91 9876543210"
                  />
                </div>
                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input
                    className="form-input"
                    value={form.location}
                    onChange={(e) => setForm({ ...form, location: e.target.value })}
                    placeholder="Bengaluru, India"
                  />
                </div>
              </>
            )}

            <div className="form-group full" style={{ marginTop: 6 }}>
              <button type="submit" className="btn btn-primary" disabled={submitting} style={{ padding: 11 }}>
                {submitting ? 'Creating account...' : `Register as ${role === 'RECRUITER' ? 'Recruiter' : 'Candidate'}`}
              </button>
            </div>
          </form>

          <p style={{ marginTop: 20, textAlign: 'center', color: '#64748b', fontSize: 13.5 }}>
            Already have an account?{' '}
            <Link to="/login" style={{ color: '#4f46e5', fontWeight: 600 }}>
              Sign in
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
