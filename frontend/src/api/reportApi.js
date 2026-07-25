import axiosClient from './axiosClient';

export const generateReport = (params) => axiosClient.get('/reports', { params }).then((r) => r.data);
