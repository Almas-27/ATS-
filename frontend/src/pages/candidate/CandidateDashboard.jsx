import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, CalendarDays, CheckCircle2, FileText, Search, TrendingUp } from 'lucide-react';
import { dashboardApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { LoadingSpinner, StatCard } from '../../components/UI';

export default function CandidateDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    dashboardApi
      .getStats()
      .then(setStats)
      .catch((err) => setError(getErrorMessage(err)))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner label="Loading your dashboard..." />;
  if (error) return <div className="alert-error">{error}</div>;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Candidate Dashboard</h1>
          <p className="page-subtitle">Track your job applications, skill match, and upcoming interviews.</p>
        </div>
        <Link to="/candidate/jobs" className="btn btn-primary">
          <Search size={16} /> Browse Open Jobs
        </Link>
      </div>

      <div className="stats-grid">
        <StatCard label="Open Jobs Available" value={stats.openJobs} icon={Briefcase} color="#4f46e5" bg="#eef2ff" />
        <StatCard label="My Applications" value={stats.totalApplications} icon={FileText} color="#0284c7" bg="#f0f9ff" />
        <StatCard label="Shortlisted" value={stats.shortlistedCount} icon={TrendingUp} color="#d97706" bg="#fffbeb" />
        <StatCard label="Upcoming Interviews" value={stats.upcomingInterviews} icon={CalendarDays} color="#0f766e" bg="#f0fdfa" />
        <StatCard label="Offers / Selected" value={stats.selectedCount} icon={CheckCircle2} color="#059669" bg="#ecfdf5" />
      </div>

      <div className="card">
        <h3 className="card-title">Quick Actions</h3>
        <div className="actions-row">
          <Link to="/candidate/profile" className="btn btn-secondary">Update Profile &amp; Skills</Link>
          <Link to="/candidate/profile" className="btn btn-secondary">Upload PDF Resume</Link>
          <Link to="/candidate/applications" className="btn btn-secondary">View Application History</Link>
          <Link to="/candidate/interviews" className="btn btn-secondary">Check Interview Schedule</Link>
        </div>
      </div>
    </div>
  );
}
