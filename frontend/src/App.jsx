import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';

import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import AnalyticsDashboard from './pages/shared/AnalyticsDashboard';
import ManageJobsPage from './pages/shared/ManageJobsPage';
import ManageApplicationsPage from './pages/shared/ManageApplicationsPage';
import InterviewsPage from './pages/shared/InterviewsPage';
import AdminUsersPage from './pages/admin/AdminUsersPage';
import CandidateDashboard from './pages/candidate/CandidateDashboard';
import BrowseJobsPage from './pages/candidate/BrowseJobsPage';
import CandidateApplicationsPage from './pages/candidate/CandidateApplicationsPage';
import CandidateProfilePage from './pages/candidate/CandidateProfilePage';

function RootRedirect() {
  const { user, loading, getHomePath } = useAuth();
  if (loading) return null;
  return <Navigate to={user ? getHomePath(user.role) : '/login'} replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/" element={<RootRedirect />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            {/* Admin Portal */}
            <Route
              path="/admin"
              element={
                <ProtectedRoute allowedRoles={['ADMIN']}>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route index element={<AnalyticsDashboard mode="ADMIN" />} />
              <Route path="users" element={<AdminUsersPage />} />
              <Route path="jobs" element={<ManageJobsPage />} />
              <Route path="applications" element={<ManageApplicationsPage />} />
              <Route path="interviews" element={<InterviewsPage />} />
            </Route>

            {/* Recruiter Portal */}
            <Route
              path="/recruiter"
              element={
                <ProtectedRoute allowedRoles={['RECRUITER']}>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route index element={<AnalyticsDashboard mode="RECRUITER" />} />
              <Route path="jobs" element={<ManageJobsPage />} />
              <Route path="applications" element={<ManageApplicationsPage />} />
              <Route path="interviews" element={<InterviewsPage />} />
            </Route>

            {/* Candidate Portal */}
            <Route
              path="/candidate"
              element={
                <ProtectedRoute allowedRoles={['CANDIDATE']}>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route index element={<CandidateDashboard />} />
              <Route path="jobs" element={<BrowseJobsPage />} />
              <Route path="applications" element={<CandidateApplicationsPage />} />
              <Route path="interviews" element={<InterviewsPage />} />
              <Route path="profile" element={<CandidateProfilePage />} />
            </Route>

            <Route path="*" element={<RootRedirect />} />
          </Routes>
        </BrowserRouter>
      </ToastProvider>
    </AuthProvider>
  );
}
