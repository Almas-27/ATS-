import React, { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { Briefcase, CalendarDays, CheckCircle2, FileText, TrendingUp, Users } from 'lucide-react';
import { dashboardApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { LoadingSpinner, StatCard } from '../../components/UI';

const COLORS = ['#0284c7', '#4f46e5', '#d97706', '#059669', '#dc2626'];

export default function AnalyticsDashboard({ mode = 'ADMIN' }) {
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

  if (loading) return <LoadingSpinner label="Loading analytics..." />;
  if (error) return <div className="alert-error">{error}</div>;
  if (!stats) return null;

  const pipelineData = [
    { name: 'Applied', count: stats.appliedCount },
    { name: 'Shortlisted', count: stats.shortlistedCount },
    { name: 'Interview', count: stats.interviewScheduledCount },
    { name: 'Selected', count: stats.selectedCount },
    { name: 'Rejected', count: stats.rejectedCount },
  ];

  const pieData = pipelineData.filter((item) => item.count > 0);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">
            {mode === 'ADMIN' ? 'Recruitment Analytics Overview' : 'Recruiter Hiring Dashboard'}
          </h1>
          <p className="page-subtitle">
            {mode === 'ADMIN'
              ? 'Platform-wide jobs, users, pipeline distribution, and conversion rates.'
              : 'Live metrics across your job postings, candidate pipeline, and interviews.'}
          </p>
        </div>
      </div>

      <div className="stats-grid">
        <StatCard
          label="Total Jobs"
          value={stats.totalJobs}
          hint={`${stats.openJobs} currently open`}
          icon={Briefcase}
          color="#4f46e5"
          bg="#eef2ff"
        />
        <StatCard
          label="Candidates"
          value={stats.totalCandidates}
          hint={mode === 'ADMIN' ? `${stats.totalRecruiters} recruiters active` : 'Registered talent pool'}
          icon={Users}
          color="#0284c7"
          bg="#f0f9ff"
        />
        <StatCard
          label="Total Applications"
          value={stats.totalApplications}
          hint={`${stats.appliedCount} awaiting review`}
          icon={FileText}
          color="#7c3aed"
          bg="#f5f3ff"
        />
        <StatCard
          label="Shortlisted"
          value={stats.shortlistedCount}
          hint={`${stats.shortlistConversionRate}% progression rate`}
          icon={TrendingUp}
          color="#d97706"
          bg="#fffbeb"
        />
        <StatCard
          label="Selected"
          value={stats.selectedCount}
          hint={`${stats.selectionConversionRate}% hire conversion`}
          icon={CheckCircle2}
          color="#059669"
          bg="#ecfdf5"
        />
        <StatCard
          label="Upcoming Interviews"
          value={stats.upcomingInterviews}
          hint={`${stats.interviewScheduledCount} currently interviewing`}
          icon={CalendarDays}
          color="#0f766e"
          bg="#f0fdfa"
        />
      </div>

      <div className="charts-grid">
        <div className="card">
          <h3 className="card-title">Application Pipeline Breakdown</h3>
          <div style={{ width: '100%', height: 290 }}>
            <ResponsiveContainer>
              <BarChart data={pipelineData} margin={{ top: 10, right: 20, left: -10, bottom: 5 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#475569' }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#475569' }} />
                <Tooltip />
                <Bar dataKey="count" radius={[6, 6, 0, 0]}>
                  {pipelineData.map((_, idx) => (
                    <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <h3 className="card-title">Status Share</h3>
          <div style={{ width: '100%', height: 290 }}>
            {pieData.length === 0 ? (
              <div className="center-state">No application data yet.</div>
            ) : (
              <ResponsiveContainer>
                <PieChart>
                  <Pie
                    data={pieData}
                    dataKey="count"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    innerRadius={58}
                    outerRadius={95}
                    paddingAngle={3}
                  >
                    {pieData.map((_, idx) => (
                      <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>
      </div>

      <div className="card">
        <h3 className="card-title">Conversion Funnel Rates</h3>
        <div className="stats-grid" style={{ marginBottom: 0 }}>
          <div>
            <div className="stat-label">Shortlist / Progression Rate</div>
            <div className="stat-value" style={{ color: '#4f46e5' }}>{stats.shortlistConversionRate}%</div>
            <div className="stat-hint">Progressed beyond Applied</div>
          </div>
          <div>
            <div className="stat-label">Interview Rate</div>
            <div className="stat-value" style={{ color: '#d97706' }}>{stats.interviewConversionRate}%</div>
            <div className="stat-hint">Reached Interview or Selected</div>
          </div>
          <div>
            <div className="stat-label">Final Selection Rate</div>
            <div className="stat-value" style={{ color: '#059669' }}>{stats.selectionConversionRate}%</div>
            <div className="stat-hint">Applications marked Selected</div>
          </div>
        </div>
      </div>
    </div>
  );
}
