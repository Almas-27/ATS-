import React, { useEffect, useState } from 'react';
import { Users } from 'lucide-react';
import { adminApi } from '../../api/services';
import { getErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import StatusBadge, { formatDate } from '../../components/StatusBadge';
import { EmptyState, LoadingSpinner, Pagination } from '../../components/UI';

export default function AdminUsersPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0, page: 0 });
  const [roleFilter, setRoleFilter] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const loadUsers = () => {
    setLoading(true);
    adminApi
      .listUsers({ role: roleFilter || undefined, page, size: 15 })
      .then(setData)
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadUsers();
  }, [roleFilter, page]);

  const handleToggleStatus = async (user) => {
    try {
      await adminApi.updateUserStatus(user.id, !user.active);
      toast.success(`User ${user.active ? 'deactivated' : 'activated'} successfully`);
      loadUsers();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">User Management</h1>
          <p className="page-subtitle">View and control access for all recruiters, candidates, and admins.</p>
        </div>
      </div>

      <div className="card">
        <div className="filter-bar">
          <select
            className="form-select"
            value={roleFilter}
            onChange={(e) => {
              setRoleFilter(e.target.value);
              setPage(0);
            }}
          >
            <option value="">All Roles</option>
            <option value="ADMIN">Admins</option>
            <option value="RECRUITER">Recruiters</option>
            <option value="CANDIDATE">Candidates</option>
          </select>
        </div>

        {loading ? (
          <LoadingSpinner />
        ) : data.content.length === 0 ? (
          <EmptyState icon={Users} title="No users found" description="Try changing the role filter." />
        ) : (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Company</th>
                    <th>Status</th>
                    <th>Joined</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {data.content.map((u) => (
                    <tr key={u.id}>
                      <td style={{ fontWeight: 600 }}>{u.fullName}</td>
                      <td>{u.email}</td>
                      <td><StatusBadge value={u.role} /></td>
                      <td>{u.companyName || '—'}</td>
                      <td>
                        <span className={`badge ${u.active ? 'badge-green' : 'badge-red'}`}>
                          {u.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td>{formatDate(u.createdAt)}</td>
                      <td>
                        <button
                          className={`btn btn-sm ${u.active ? 'btn-danger' : 'btn-success'}`}
                          onClick={() => handleToggleStatus(u)}
                        >
                          {u.active ? 'Deactivate' : 'Activate'}
                        </button>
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
    </div>
  );
}
