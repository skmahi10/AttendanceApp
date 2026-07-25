import { Outlet } from 'react-router-dom';
import Sidebar from '../components/common/Sidebar';

const items = [
  { path: '', label: 'Dashboard' },
  { path: '/faculty', label: 'Faculty & Coordinators' },
  { path: '/academic-year', label: 'Academic Year' },
  { path: '/classes', label: 'Classes' },
];

export default function AdminLayout() {
  return (
    <div className="flex">
      <Sidebar items={items} basePath="/admin" />
      <main className="flex-1 bg-gray-50 min-h-screen">
        <Outlet />
      </main>
    </div>
  );
}
