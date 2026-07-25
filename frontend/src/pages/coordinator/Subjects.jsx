import { useEffect, useState } from 'react';
import ClassPicker from '../../components/common/ClassPicker';
import { createSubject, listSubjects, deleteSubject, createBatch, listBatches } from '../../api/coordinatorApi';

export default function Subjects() {
  const [classId, setClassId] = useState('');
  const [subjects, setSubjects] = useState([]);
  const [form, setForm] = useState({ name: '', type: 'TH' });
  const [batchLabel, setBatchLabel] = useState({});
  const [batchesBySubject, setBatchesBySubject] = useState({});

  const load = () => { if (classId) listSubjects(classId).then(setSubjects); };
  useEffect(load, [classId]);

  const handleCreate = async (e) => {
    e.preventDefault();
    await createSubject({ classId, ...form });
    setForm({ name: '', type: 'TH' });
    load();
  };

  const handleDelete = async (id) => {
    await deleteSubject(id);
    load();
  };

  const loadBatches = (subjectId) => {
    listBatches(subjectId).then((data) => setBatchesBySubject((prev) => ({ ...prev, [subjectId]: data })));
  };

  const handleAddBatch = async (subjectId) => {
    const label = batchLabel[subjectId];
    if (!label) return;
    await createBatch({ subjectId, label });
    setBatchLabel({ ...batchLabel, [subjectId]: '' });
    loadBatches(subjectId);
  };

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Subjects & Batches</h1>
      <ClassPicker value={classId} onChange={setClassId} />

      {classId && (
        <>
          <form onSubmit={handleCreate} className="bg-white rounded-2xl shadow-sm p-6 flex gap-3">
            <input placeholder="Subject Name" className="flex-1 rounded-lg border-gray-300" value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })} required />
            <select className="rounded-lg border-gray-300" value={form.type}
              onChange={(e) => setForm({ ...form, type: e.target.value })}>
              <option value="TH">Theory</option>
              <option value="PR">Practical</option>
            </select>
            <button className="bg-primary text-white rounded-lg px-4 py-2 font-medium hover:bg-primary-dark">Add</button>
          </form>

          <div className="space-y-3">
            {subjects.map((s) => (
              <div key={s.id} className="bg-white rounded-2xl shadow-sm p-4">
                <div className="flex items-center justify-between">
                  <span className="font-medium text-gray-800">{s.name} <span className="text-xs text-gray-500">({s.type})</span></span>
                  <button onClick={() => handleDelete(s.id)} className="text-xs text-red-600 hover:underline">Delete</button>
                </div>

                {s.type === 'PR' && (
                  <div className="mt-3 pl-3 border-l-2 border-gray-100">
                    <button onClick={() => loadBatches(s.id)} className="text-xs text-primary hover:underline mb-2">
                      Load batches
                    </button>
                    <div className="flex flex-wrap gap-2 mb-2">
                      {(batchesBySubject[s.id] || []).map((b) => (
                        <span key={b.id} className="text-xs bg-gray-100 px-2 py-1 rounded-full">{b.label}</span>
                      ))}
                    </div>
                    <div className="flex gap-2">
                      <input placeholder="New batch e.g. B1" className="text-sm rounded-lg border-gray-300"
                        value={batchLabel[s.id] || ''}
                        onChange={(e) => setBatchLabel({ ...batchLabel, [s.id]: e.target.value })} />
                      <button onClick={() => handleAddBatch(s.id)} className="text-xs text-primary hover:underline">Add Batch</button>
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}
