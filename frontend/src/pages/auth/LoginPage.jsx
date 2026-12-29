import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CheckCircle2, ShieldCheck } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { getErrorMessage } from '../../api/axiosClient';

export default function LoginPage() {
  const { login, getHomePath } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({ email: '', password: '' });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const user = await login(form);
      toast.success(`Welcome back, ${user.fullName}!`);
      navigate(getHomePath(user.role), { replace: true });
    } catch (err) {
      setError(getErrorMessage(err, 'Invalid email or password'));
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
          <h1>Enterprise hiring, organized from first click to final offer.</h1>
          <p>
            Manage job requisitions, review transparent skill-match scores, coordinate interviews, and
            track conversion analytics inside one clean platform.
          </p>
          <div className="auth-feature-list">
            <div className="auth-feature">
              <CheckCircle2 size={18} color="#818cf8" /> Role-based portals for Admin, Recruiter &amp; Candidate
            </div>
            <div className="auth-feature">
              <CheckCircle2 size={18} color="#818cf8" /> Transparent weighted skill-match scoring (no black-box AI)
            </div>
            <div className="auth-feature">
              <CheckCircle2 size={18} color="#818cf8" /> Full application status workflow &amp; audit history
            </div>
          </div>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, color: '#94a3b8', fontSize: 13 }}>
          <ShieldCheck size={16} /> Protected by Spring Security, BCrypt &amp; JWT
        </div>
      </div>

      <div className="auth-form-side">
        <div className="auth-card">
          <h2>Sign in</h2>
          <p className="subtitle">Access your Smart ATS workspace</p>

          {error && <div className="alert-error">{error}</div>}

          <form onSubmit={handleSubmit} className="form-group" style={{ gap: 16 }}>
            <div className="form-group">
              <label className="form-label" htmlFor="login-email">Email address</label>
              <input
                id="login-email"
                type="email"
                className="form-input"
                placeholder="you@company.com"
                required
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="login-password">Password</label>
              <input
                id="login-password"
                type="password"
                className="form-input"
                placeholder="Enter your password"
                required
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
              />
            </div>

            <button type="submit" className="btn btn-primary" disabled={submitting} style={{ padding: 11 }}>
              {submitting ? 'Signing in...' : 'Sign in'}
            </button>
          </form>

          <p style={{ marginTop: 22, textAlign: 'center', color: '#64748b', fontSize: 13.5 }}>
            New to Smart ATS?{' '}
            <Link to="/register" style={{ color: '#4f46e5', fontWeight: 600 }}>
              Create an account
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
