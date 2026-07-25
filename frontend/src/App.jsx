import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import ProtectedRoute from './auth/ProtectedRoute';
import RoleRoute from './auth/RoleRoute';

import Login from './pages/auth/Login';
import AdminLayout from './layouts/AdminLayout';
import CoordinatorLayout from './layouts/CoordinatorLayout';
import TeacherLayout from './layouts/TeacherLayout';

import AdminDashboard from './pages/admin/Dashboard';
import Faculty from './pages/admin/Faculty';
import AcademicYear from './pages/admin/AcademicYear';
import Classes from './pages/admin/Classes';

import CoordinatorDashboard from './pages/coordinator/Dashboard';
import Students from './pages/coordinator/Students';
import Subjects from './pages/coordinator/Subjects';
import FacultyAssignment from './pages/coordinator/FacultyAssignment';

import TeacherDashboard from './pages/teacher/Dashboard';
import TakeAttendance from './pages/teacher/TakeAttendance';
import Reports from './pages/teacher/Reports';

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />

          <Route element={<ProtectedRoute />}>
            <Route element={<RoleRoute allowedRoles={['ADMIN']} />}>
              <Route path="/admin" element={<AdminLayout />}>
                <Route index element={<AdminDashboard />} />
                <Route path="faculty" element={<Faculty />} />
                <Route path="academic-year" element={<AcademicYear />} />
                <Route path="classes" element={<Classes />} />
              </Route>
            </Route>

            <Route element={<RoleRoute allowedRoles={['CLASS_COORDINATOR']} />}>
              <Route path="/coordinator" element={<CoordinatorLayout />}>
                <Route index element={<CoordinatorDashboard />} />
                <Route path="students" element={<Students />} />
                <Route path="subjects" element={<Subjects />} />
                <Route path="faculty-assignment" element={<FacultyAssignment />} />
              </Route>
            </Route>

            <Route element={<RoleRoute allowedRoles={['TEACHER', 'CLASS_COORDINATOR']} />}>
              <Route path="/teacher" element={<TeacherLayout />}>
                <Route index element={<TeacherDashboard />} />
                <Route path="attendance" element={<TakeAttendance />} />
                <Route path="reports" element={<Reports />} />
              </Route>
            </Route>
          </Route>

          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
