import axiosClient from './axiosClient';

export const createUser = (payload) => axiosClient.post('/admin/users', payload).then((r) => r.data);
export const listUsers = () => axiosClient.get('/admin/users').then((r) => r.data);
export const setUserActive = (userId, active) =>
  axiosClient.patch(`/admin/users/${userId}/active`, { active }).then((r) => r.data);
export const resetPassword = (userId, newPassword) =>
  axiosClient.patch(`/admin/users/${userId}/reset-password`, { newPassword }).then((r) => r.data);

export const createAcademicYear = (yearLabel) =>
  axiosClient.post('/admin/academic-years', { yearLabel }).then((r) => r.data);
export const listAcademicYears = () => axiosClient.get('/admin/academic-years').then((r) => r.data);
export const setCurrentYear = (yearId) =>
  axiosClient.patch(`/admin/academic-years/${yearId}/set-current`).then((r) => r.data);

export const createClass = (academicYearId, name) =>
  axiosClient.post('/admin/classes', { academicYearId, name }).then((r) => r.data);
export const listClasses = (academicYearId) =>
  axiosClient.get('/admin/classes', { params: { academicYearId } }).then((r) => r.data);

export const assignCoordinator = (classId, userId) =>
  axiosClient.post('/admin/class-coordinators', { classId, userId }).then((r) => r.data);
