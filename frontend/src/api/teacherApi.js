import axiosClient from './axiosClient';

// Shared by both Attendance page and Reports page — do not duplicate this logic.
export const getMyClasses = () => axiosClient.get('/teacher/classes').then((r) => r.data);
export const getMySubjects = (classId) =>
  axiosClient.get(`/teacher/classes/${classId}/subjects`).then((r) => r.data);
export const getMyBatches = (subjectId) =>
  axiosClient.get(`/teacher/subjects/${subjectId}/batches`).then((r) => r.data);
export const getStudentsForAttendance = (classId, subjectId, batchId) =>
  axiosClient
    .get(`/teacher/classes/${classId}/subjects/${subjectId}/students`, { params: { batchId } })
    .then((r) => r.data);

export const submitAttendance = (payload) =>
  axiosClient.post('/attendance', payload).then((r) => r.data);
