import React from 'react';

export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="center-state">
      <div className="spinner" />
      <span>{label}</span>
    </div>
  );
}

export function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="center-state">
      {Icon && <Icon size={36} strokeWidth={1.5} color="#94a3b8" />}
      <h4 style={{ color: '#334155', fontSize: 15 }}>{title}</h4>
      {description && <p style={{ maxWidth: 380, fontSize: 13 }}>{description}</p>}
      {action && <div style={{ marginTop: 8 }}>{action}</div>}
    </div>
  );
}

export function StatCard({ label, value, hint, icon: Icon, color = '#4f46e5', bg = '#eef2ff' }) {
  return (
    <div className="stat-card">
      <div>
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
        {hint && <div className="stat-hint">{hint}</div>}
      </div>
      {Icon && (
        <div className="stat-icon" style={{ background: bg, color }}>
          <Icon size={20} />
        </div>
      )}
    </div>
  );
}

export function MatchScoreBar({ score }) {
  const numeric = Number(score ?? 0);
  const color = numeric >= 75 ? '#059669' : numeric >= 45 ? '#d97706' : '#dc2626';
  return (
    <div className="match-bar-wrap">
      <span style={{ fontWeight: 700, fontSize: 12.5, color }}>{numeric.toFixed(1)}%</span>
      <div className="match-bar-track">
        <div className="match-bar-fill" style={{ width: `${Math.min(100, Math.max(0, numeric))}%`, background: color }} />
      </div>
    </div>
  );
}

export function Pagination({ page, totalPages, totalElements, onPageChange }) {
  if (totalPages <= 1) return null;
  return (
    <div className="pagination">
      <span>
        Showing page <strong>{page + 1}</strong> of <strong>{totalPages}</strong> ({totalElements} total)
      </span>
      <div className="pagination-controls">
        <button className="btn btn-secondary btn-sm" disabled={page <= 0} onClick={() => onPageChange(page - 1)}>
          Previous
        </button>
        <button
          className="btn btn-secondary btn-sm"
          disabled={page >= totalPages - 1}
          onClick={() => onPageChange(page + 1)}
        >
          Next
        </button>
      </div>
    </div>
  );
}
