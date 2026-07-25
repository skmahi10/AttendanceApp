import { useEffect, useState } from 'react';
import { createUser, listUsers, setUserActive, resetPassword } from '../../api/adminApi';

export default function Faculty() {
  const [users, setUsers] = useState([]);
  const [form, setForm] = useState({ username: '', password: '', fullName: '', email: '', role: 'TEACHER' });
  const [error, setError] = useState('');

  const load = () => listUsers().then(setUsers);
  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await createUser(form);
      setForm({ username: '', password: '', fullName: '', email: '', role: 'TEACHER' });
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create user');
    }
  };

  const handleResetPassword = async (id) => {
    const newPassword = prompt('Enter new password:');
    if (newPassword) await resetPassword(id, newPassword);
  };

  return (
    <div className="p-6 max-w-5xl mx-auto space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Faculty & Coordinators</h1>

      <form onSubmit={handleCreate} className="bg-white rounded-2xl shadow-sm p-6 grid grid-cols-1 sm:grid-cols-2 gap-4">
        {error && <div className="sm:col-span-2 text-sm text-red-600 bg-red-50 p-2 rounded">{error}</div>}
        <input placeholder="Username" className="rounded-lg border-gray-300" value={form.username}
          onChange={(e) => setForm({ ...form, username: e.target.value })} required />
        <input placeholder="Password" type="password" className="rounded-lg border-gray-300" value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })} required />
        <input placeholder="Full Name" className="rounded-lg border-gray-300" value={form.fullName}
          onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
        <input placeholder="Email" type="email" className="rounded-lg border-gray-300" value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <select className="rounded-lg border-gray-300" value={form.role}
          onChange={(e) => setForm({ ...form, role: e.target.value })}>
          <option value="TEACHER">Teacher</option>
          <option value="CLASS_COORDINATOR">Class Coordinator</option>
        </select>
        <button className="bg-primary text-white rounded-lg px-4 py-2 font-medium hover:bg-primary-dark">
          Create Account
        </button>
      </form>

      <div className="bg-white rounded-2xl shadow-sm overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-gray-600">
            <tr>
              <th className="text-left px-4 py-2">Username</th>
              <th className="text-left px-4 py-2">Name</th>
              <th className="text-left px-4 py-2">Role</th>
              <th className="text-center px-4 py-2">Status</th>
              <th className="text-center px-4 py-2">Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id} className="border-t">
                <td className="px-4 py-2">{u.username}</td>
                <td className="px-4 py-2">{u.fullName}</td>
                <td className="px-4 py-2">{u.role.replace('_', ' ')}</td>
                <td className="px-4 py-2 text-center">
                  <span className={`px-2 py-1 rounded-full text-xs ${u.active ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'}`}>
                    {u.active ? 'Active' : 'Inactive'}
                  </span>
                </td>
                <td className="px-4 py-2 text-center space-x-2">
                  <button onClick={() => setUserActive(u.id, !u.active).then(load)} className="text-xs text-primary hover:underline">
                    {u.active ? 'Deactivate' : 'Activate'}
                  </button>
                  <button onClick={() => handleResetPassword(u.id)} className="text-xs text-gray-600 hover:underline">
                    Reset Password
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
