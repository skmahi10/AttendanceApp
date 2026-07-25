import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from './AuthContext';

// UI-level convenience only — the backend independently re-checks role on every request.
export default function RoleRoute({ allowedRoles }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (!allowedRoles.includes(user.role)) return <Navigate to="/login" replace />;
  return <Outlet />;
}
