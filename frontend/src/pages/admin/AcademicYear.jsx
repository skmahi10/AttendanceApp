import { useEffect, useState } from 'react';
import { createAcademicYear, listAcademicYears, setCurrentYear } from '../../api/adminApi';

export default function AcademicYear() {
  const [years, setYears] = useState([]);
  const [label, setLabel] = useState('');

  const load = () => listAcademicYears().then(setYears);
  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    await createAcademicYear(label);
    setLabel('');
    load();
  };

  return (
    <div className="p-6 max-w-2xl mx-auto space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Academic Years</h1>

      <form onSubmit={handleCreate} className="bg-white rounded-2xl shadow-sm p-6 flex gap-3">
        <input placeholder="e.g. 2025-2026" className="flex-1 rounded-lg border-gray-300" value={label}
          onChange={(e) => setLabel(e.target.value)} required />
        <button className="bg-primary text-white rounded-lg px-4 py-2 font-medium hover:bg-primary-dark">Add</button>
      </form>

      <div className="bg-white rounded-2xl shadow-sm divide-y">
        {years.map((y) => (
          <div key={y.id} className="flex items-center justify-between px-4 py-3">
            <span className="text-sm text-gray-800">{y.yearLabel}</span>
            {y.current ? (
              <span className="text-xs bg-green-100 text-green-700 px-2 py-1 rounded-full">Current</span>
            ) : (
              <button onClick={() => setCurrentYear(y.id).then(load)} className="text-xs text-primary hover:underline">
                Set as Current
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
