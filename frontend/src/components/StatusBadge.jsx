import React from 'react';

const STATUS_MAP = {
  APPLIED: { label: 'Applied', cls: 'badge-sky' },
  SHORTLISTED: { label: 'Shortlisted', cls: 'badge-indigo' },
  INTERVIEW_SCHEDULED: { label: 'Interview Scheduled', cls: 'badge-amber' },
  SELECTED: { label: 'Selected', cls: 'badge-green' },
  REJECTED: { label: 'Rejected', cls: 'badge-red' },
  OPEN: { label: 'Open', cls: 'badge-green' },
  CLOSED: { label: 'Closed', cls: 'badge-slate' },
  DRAFT: { label: 'Draft', cls: 'badge-amber' },
  PENDING: { label: 'Pending', cls: 'badge-amber' },
  PASSED: { label: 'Passed', cls: 'badge-green' },
  FAILED: { label: 'Failed', cls: 'badge-red' },
  NO_SHOW: { label: 'No Show', cls: 'badge-slate' },
  STRONG_HIRE: { label: 'Strong Hire', cls: 'badge-green' },
  HIRE: { label: 'Hire', cls: 'badge-sky' },
  HOLD: { label: 'Hold', cls: 'badge-amber' },
  NO_HIRE: { label: 'No Hire', cls: 'badge-red' },
  ADMIN: { label: 'Admin', cls: 'badge-indigo' },
  RECRUITER: { label: 'Recruiter', cls: 'badge-sky' },
  CANDIDATE: { label: 'Candidate', cls: 'badge-green' },
};

export default function StatusBadge({ value }) {
  const info = STATUS_MAP[value] || { label: value || '—', cls: 'badge-slate' };
  return <span className={`badge ${info.cls}`}>{info.label}</span>;
}

export function formatEnum(value) {
  if (!value) return '—';
  return value
    .toLowerCase()
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}

export function formatDateTime(value) {
  if (!value) return '—';
  return new Date(value).toLocaleString(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
  });
}

export function formatDate(value) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString(undefined, { dateStyle: 'medium' });
}
