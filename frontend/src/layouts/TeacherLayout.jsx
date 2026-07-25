import { Outlet } from 'react-router-dom';
import Sidebar from '../components/common/Sidebar';

const items = [
  { path: '', label: 'Dashboard' },
  { path: '/attendance', label: 'Take Attendance' },
  { path: '/reports', label: 'Reports' },
];

export default function TeacherLayout() {
  return (
    <div className="flex">
      <Sidebar items={items} basePath="/teacher" />
      <main className="flex-1 bg-gray-50 min-h-screen">
        <Outlet />
      </main>
    </div>
  );
}
