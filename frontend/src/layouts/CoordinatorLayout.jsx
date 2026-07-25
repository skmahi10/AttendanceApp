import { Outlet } from 'react-router-dom';
import Sidebar from '../components/common/Sidebar';

const items = [
  { path: '', label: 'Dashboard' },
  { path: '/students', label: 'Students' },
  { path: '/subjects', label: 'Subjects & Batches' },
  { path: '/faculty-assignment', label: 'Faculty Assignment' },
];

export default function CoordinatorLayout() {
  return (
    <div className="flex">
      <Sidebar items={items} basePath="/coordinator" />
      <main className="flex-1 bg-gray-50 min-h-screen">
        <Outlet />
      </main>
    </div>
  );
}
