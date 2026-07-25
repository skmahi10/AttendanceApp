import { useEffect, useState } from 'react';
import { listAcademicYears, createClass, listClasses, assignCoordinator, listUsers } from '../../api/adminApi';

export default function Classes() {
  const [years, setYears] = useState([]);
  const [selectedYear, setSelectedYear] = useState('');
  const [classes, setClasses] = useState([]);
  const [className, setClassName] = useState('');
  const [coordinators, setCoordinators] = useState([]);
  const [assignments, setAssignments] = useState({});

  useEffect(() => {
    listAcademicYears().then((data) => {
      setYears(data);
      const current = data.find((y) => y.current);
      if (current) setSelectedYear(current.id);
    });
    listUsers().then((users) => setCoordinators(users.filter((u) => u.role === 'CLASS_COORDINATOR' && u.active)));
  }, []);

  const loadClasses = () => {
    if (selectedYear) listClasses(selectedYear).then(setClasses);
  };
  useEffect(loadClasses, [selectedYear]);

  const handleCreate = async (e) => {
    e.preventDefault();
    await createClass(selectedYear, className);
    setClassName('');
    loadClasses();
  };

  const handleAssign = async (classId) => {
    const userId = assignments[classId];
    if (!userId) return;
    await assignCoordinator(classId, userId);
    loadClasses();
  };

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Classes</h1>

      <div className="bg-white rounded-2xl shadow-sm p-6 space-y-4">
        <label className="block text-sm font-medium text-gray-700">Academic Year</label>
        <select className="w-full rounded-lg border-gray-300" value={selectedYear} onChange={(e) => setSelectedYear(e.target.value)}>
          <option value="">Select year</option>
          {years.map((y) => <option key={y.id} value={y.id}>{y.yearLabel}{y.current ? ' (Current)' : ''}</option>)}
        </select>

        {selectedYear && (
          <form onSubmit={handleCreate} className="flex gap-3">
            <input placeholder="e.g. SE-A" className="flex-1 rounded-lg border-gray-300" value={className}
              onChange={(e) => setClassName(e.target.value)} required />
            <button className="bg-primary text-white rounded-lg px-4 py-2 font-medium hover:bg-primary-dark">Add Class</button>
          </form>
        )}
      </div>

      <div className="bg-white rounded-2xl shadow-sm divide-y">
        {classes.map((c) => (
          <div key={c.id} className="flex items-center justify-between px-4 py-3 gap-3">
            <span className="text-sm text-gray-800 font-medium">{c.name}</span>
            <div className="flex gap-2">
              <select className="rounded-lg border-gray-300 text-sm"
                onChange={(e) => setAssignments({ ...assignments, [c.id]: e.target.value })}>
                <option value="">Assign coordinator...</option>
                {coordinators.map((u) => <option key={u.id} value={u.id}>{u.fullName}</option>)}
              </select>
              <button onClick={() => handleAssign(c.id)} className="text-xs text-primary hover:underline">Assign</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
