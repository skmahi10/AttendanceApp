import { NavLink } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext';

export default function Sidebar({ items, basePath }) {
  const { user, logout } = useAuth();

  return (
    <aside className="w-64 bg-white border-r h-screen sticky top-0 flex flex-col">
      <div className="p-6 border-b">
        <h2 className="font-semibold text-gray-800">Attendance System</h2>
        <p className="text-xs text-gray-500 mt-1">{user?.fullName} · {user?.role.replace('_', ' ')}</p>
      </div>

      <nav className="flex-1 p-4 space-y-1">
        {items.map((item) => (
          <NavLink
            key={item.path}
            to={`${basePath}${item.path}`}
            end={item.path === ''}
            className={({ isActive }) =>
              `block px-4 py-2 rounded-lg text-sm font-medium transition ${
                isActive ? 'bg-primary text-white' : 'text-gray-700 hover:bg-gray-100'
              }`
            }
          >
            {item.label}
          </NavLink>
        ))}
      </nav>

      <div className="p-4 border-t">
        <button
          onClick={logout}
          className="w-full text-sm text-gray-600 hover:text-red-600 font-medium py-2"
        >
          Sign Out
        </button>
      </div>
    </aside>
  );
}
