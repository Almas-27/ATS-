import React, { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Briefcase,
  CalendarDays,
  FileCheck2,
  LayoutDashboard,
  LogOut,
  Menu,
  Search,
  UserCircle2,
  Users,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import StatusBadge from './StatusBadge';

const NAV_ITEMS = {
  ADMIN: [
    { to: '/admin', label: 'Analytics Dashboard', icon: LayoutDashboard, end: true },
    { to: '/admin/users', label: 'Manage Users', icon: Users },
    { to: '/admin/jobs', label: 'All Job Postings', icon: Briefcase },
    { to: '/admin/applications', label: 'All Applications', icon: FileCheck2 },
    { to: '/admin/interviews', label: 'Interviews', icon: CalendarDays },
  ],
  RECRUITER: [
    { to: '/recruiter', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/recruiter/jobs', label: 'My Job Postings', icon: Briefcase },
    { to: '/recruiter/applications', label: 'Applications', icon: FileCheck2 },
    { to: '/recruiter/interviews', label: 'Interviews', icon: CalendarDays },
  ],
  CANDIDATE: [
    { to: '/candidate', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/candidate/jobs', label: 'Browse Jobs', icon: Search },
    { to: '/candidate/applications', label: 'My Applications', icon: FileCheck2 },
    { to: '/candidate/interviews', label: 'My Interviews', icon: CalendarDays },
    { to: '/candidate/profile', label: 'Profile & Resume', icon: UserCircle2 },
  ],
};

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const items = NAV_ITEMS[user?.role] || [];
  const initials = (user?.fullName || 'U')
    .split(' ')
    .map((p) => p[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-mark">AT</div>
          <span>Smart ATS</span>
        </div>

        <nav className="sidebar-nav">
          <div className="nav-section-label">Workspace</div>
          {items.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                onClick={() => setSidebarOpen(false)}
              >
                <Icon size={18} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div className="user-chip">
            <div className="user-avatar">{initials}</div>
            <div className="user-chip-info">
              <div className="user-chip-name">{user?.fullName}</div>
              <div className="user-chip-role">{user?.role}</div>
            </div>
          </div>
          <button className="btn btn-ghost" onClick={handleLogout}>
            <LogOut size={16} />
            <span>Sign out</span>
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="mobile-menu-btn"
              onClick={() => setSidebarOpen((v) => !v)}
              aria-label="Toggle navigation"
            >
              <Menu size={18} />
            </button>
            <span style={{ fontWeight: 600, color: '#334155' }}>
              {user?.companyName ? `${user.companyName} · Hiring Workspace` : 'Smart Recruitment Platform'}
            </span>
          </div>
          <div className="actions-row">
            <StatusBadge value={user?.role} />
          </div>
        </header>

        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
