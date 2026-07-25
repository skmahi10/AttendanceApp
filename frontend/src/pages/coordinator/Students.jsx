import { useEffect, useState } from 'react';
import ClassPicker from '../../components/common/ClassPicker';
import { addStudent, listStudents } from '../../api/coordinatorApi';

export default function Students() {
  const [classId, setClassId] = useState('');
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState({ rollNumber: '', fullName: '', batchLabel: '' });
  const [error, setError] = useState('');

  const load = () => { if (classId) listStudents(classId).then(setStudents); };
  useEffect(load, [classId]);

  const handleAdd = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await addStudent({ classId, ...form });
      setForm({ rollNumber: '', fullName: '', batchLabel: '' });
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add student');
    }
  };

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Students</h1>
      <ClassPicker value={classId} onChange={setClassId} />

      {classId && (
        <>
          <form onSubmit={handleAdd} className="bg-white rounded-2xl shadow-sm p-6 grid grid-cols-1 sm:grid-cols-3 gap-4">
            {error && <div className="sm:col-span-3 text-sm text-red-600 bg-red-50 p-2 rounded">{error}</div>}
            <input placeholder="Roll Number" className="rounded-lg border-gray-300" value={form.rollNumber}
              onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} required />
            <input placeholder="Full Name" className="rounded-lg border-gray-300" value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
            <input placeholder="Batch (e.g. B1) - optional" className="rounded-lg border-gray-300" value={form.batchLabel}
              onChange={(e) => setForm({ ...form, batchLabel: e.target.value })} />
            <button className="sm:col-span-3 bg-primary text-white rounded-lg px-4 py-2 font-medium hover:bg-primary-dark">
              Add Student
            </button>
          </form>

          <div className="bg-white rounded-2xl shadow-sm overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 text-gray-600">
                <tr><th className="text-left px-4 py-2">Roll No</th><th className="text-left px-4 py-2">Name</th><th className="text-left px-4 py-2">Batch</th></tr>
              </thead>
              <tbody>
                {students.map((s) => (
                  <tr key={s.id} className="border-t">
                    <td className="px-4 py-2">{s.rollNumber}</td>
                    <td className="px-4 py-2">{s.fullName}</td>
                    <td className="px-4 py-2">{s.batchLabel || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}
