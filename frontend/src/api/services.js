import axiosClient from './axiosClient';

export const authApi = {
  register: (payload) => axiosClient.post('/auth/register', payload).then((r) => r.data),
  login: (payload) => axiosClient.post('/auth/login', payload).then((r) => r.data),
  logout: () => axiosClient.post('/auth/logout').then((r) => r.data),
  me: () => axiosClient.get('/auth/me').then((r) => r.data),
};

export const dashboardApi = {
  getStats: () => axiosClient.get('/dashboard/stats').then((r) => r.data),
};

export const jobsApi = {
  search: (params) => axiosClient.get('/jobs', { params }).then((r) => r.data),
  mine: (params) => axiosClient.get('/jobs/mine', { params }).then((r) => r.data),
  getById: (id) => axiosClient.get(`/jobs/${id}`).then((r) => r.data),
  create: (payload) => axiosClient.post('/jobs', payload).then((r) => r.data),
  update: (id, payload) => axiosClient.put(`/jobs/${id}`, payload).then((r) => r.data),
  remove: (id) => axiosClient.delete(`/jobs/${id}`).then((r) => r.data),
};

export const candidateApi = {
  getMyProfile: () => axiosClient.get('/candidates/me').then((r) => r.data),
  updateMyProfile: (payload) => axiosClient.put('/candidates/me', payload).then((r) => r.data),
  previewMatch: (jobId) => axiosClient.get(`/candidates/me/match/${jobId}`).then((r) => r.data),
  getById: (id) => axiosClient.get(`/candidates/${id}`).then((r) => r.data),
};

export const resumeApi = {
  upload: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return axiosClient
      .post('/resumes/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      .then((r) => r.data);
  },
  mine: () => axiosClient.get('/resumes/mine').then((r) => r.data),
  download: async (id, fileName = 'resume.pdf') => {
    const res = await axiosClient.get(`/resumes/${id}/download`, { responseType: 'blob' });
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', fileName);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
  remove: (id) => axiosClient.delete(`/resumes/${id}`).then((r) => r.data),
};

export const applicationApi = {
  apply: (payload) => axiosClient.post('/applications', payload).then((r) => r.data),
  mine: (params) => axiosClient.get('/applications/mine', { params }).then((r) => r.data),
  list: (params) => axiosClient.get('/applications', { params }).then((r) => r.data),
  getById: (id) => axiosClient.get(`/applications/${id}`).then((r) => r.data),
  updateStatus: (id, payload) => axiosClient.patch(`/applications/${id}/status`, payload).then((r) => r.data),
  getHistory: (id) => axiosClient.get(`/applications/${id}/history`).then((r) => r.data),
};

export const interviewApi = {
  schedule: (payload) => axiosClient.post('/interviews', payload).then((r) => r.data),
  list: (params) => axiosClient.get('/interviews', { params }).then((r) => r.data),
  byApplication: (appId) => axiosClient.get(`/interviews/application/${appId}`).then((r) => r.data),
  updateResult: (id, result) => axiosClient.patch(`/interviews/${id}/result`, { result }).then((r) => r.data),
  addFeedback: (id, payload) => axiosClient.post(`/interviews/${id}/feedback`, payload).then((r) => r.data),
};

export const adminApi = {
  listUsers: (params) => axiosClient.get('/admin/users', { params }).then((r) => r.data),
  updateUserStatus: (userId, active) =>
    axiosClient.patch(`/admin/users/${userId}/status`, null, { params: { active } }).then((r) => r.data),
};
