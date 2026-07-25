import axiosClient from './axiosClient';

export const getMyCoordinatedClasses = () => axiosClient.get('/coordinator/my-classes').then((r) => r.data);
export const getTeachers = () => axiosClient.get('/coordinator/teachers').then((r) => r.data);
export const addStudent = (payload) => axiosClient.post('/coordinator/students', payload).then((r) => r.data);
export const listStudents = (classId) =>
  axiosClient.get(`/coordinator/classes/${classId}/students`).then((r) => r.data);

export const createSubject = (payload) => axiosClient.post('/coordinator/subjects', payload).then((r) => r.data);
export const listSubjects = (classId) =>
  axiosClient.get(`/coordinator/classes/${classId}/subjects`).then((r) => r.data);
export const deleteSubject = (subjectId) => axiosClient.delete(`/coordinator/subjects/${subjectId}`);

export const createBatch = (payload) => axiosClient.post('/coordinator/batches', payload).then((r) => r.data);
export const listBatches = (subjectId) =>
  axiosClient.get(`/coordinator/subjects/${subjectId}/batches`).then((r) => r.data);

export const assignSubjectToTeacher = (payload) => axiosClient.post('/coordinator/assign-subject', payload);
export const assignBatchToTeacher = (payload) => axiosClient.post('/coordinator/assign-batch', payload);
