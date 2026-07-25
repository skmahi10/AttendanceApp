import { useEffect, useState } from 'react';
import ClassPicker from '../../components/common/ClassPicker';
import { listSubjects, listBatches, getTeachers, assignSubjectToTeacher, assignBatchToTeacher } from '../../api/coordinatorApi';

export default function FacultyAssignment() {
  const [classId, setClassId] = useState('');
  const [subjects, setSubjects] = useState([]);
  const [teachers, setTeachers] = useState([]);
  const [batchesBySubject, setBatchesBySubject] = useState({});
  const [selectedTeacher, setSelectedTeacher] = useState({});
  const [message, setMessage] = useState('');

  useEffect(() => { getTeachers().then(setTeachers); }, []);
  useEffect(() => { if (classId) listSubjects(classId).then(setSubjects); }, [classId]);

  const loadBatches = (subjectId) => {
    listBatches(subjectId).then((data) => setBatchesBySubject((prev) => ({ ...prev, [subjectId]: data })));
  };

  const assignTheory = async (subjectId) => {
    const teacherId = selectedTeacher[subjectId];
    if (!teacherId) return;
    try {
      await assignSubjectToTeacher({ teacherId, subjectId });
      setMessage('Assigned successfully.');
    } catch (err) {
      setMessage(err.response?.data?.message || 'Assignment failed.');
    }
  };

  const assignPractical = async (subjectId, batchId) => {
    const teacherId = selectedTeacher[`${subjectId}-${batchId}`];
    if (!teacherId) return;
    try {
      await assignBatchToTeacher({ teacherId, subjectId, batchId });
      setMessage('Assigned successfully.');
    } catch (err) {
      setMessage(err.response?.data?.message || 'Assignment failed.');
    }
  };

  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Faculty Assignment</h1>
      <ClassPicker value={classId} onChange={setClassId} />

      {message && <div className="text-sm bg-blue-50 text-blue-700 p-2 rounded">{message}</div>}

      {subjects.map((s) => (
        <div key={s.id} className="bg-white rounded-2xl shadow-sm p-4">
          <div className="font-medium text-gray-800 mb-2">{s.name} <span className="text-xs text-gray-500">({s.type})</span></div>

          {s.type === 'TH' ? (
            <div className="flex gap-2">
              <select className="rounded-lg border-gray-300 text-sm flex-1"
                onChange={(e) => setSelectedTeacher({ ...selectedTeacher, [s.id]: e.target.value })}>
                <option value="">Select teacher</option>
                {teachers.map((t) => <option key={t.id} value={t.id}>{t.fullName}</option>)}
              </select>
              <button onClick={() => assignTheory(s.id)} className="text-xs text-primary hover:underline">Assign</button>
            </div>
          ) : (
            <div>
              <button onClick={() => loadBatches(s.id)} className="text-xs text-primary hover:underline mb-2">Load batches</button>
              {(batchesBySubject[s.id] || []).map((b) => (
                <div key={b.id} className="flex gap-2 items-center mb-2">
                  <span className="text-xs w-14">{b.label}</span>
                  <select className="rounded-lg border-gray-300 text-sm flex-1"
                    onChange={(e) => setSelectedTeacher({ ...selectedTeacher, [`${s.id}-${b.id}`]: e.target.value })}>
                    <option value="">Select teacher</option>
                    {teachers.map((t) => <option key={t.id} value={t.id}>{t.fullName}</option>)}
                  </select>
                  <button onClick={() => assignPractical(s.id, b.id)} className="text-xs text-primary hover:underline">Assign</button>
                </div>
              ))}
            </div>
          )}
        </div>
      ))}
    </div>
  );
}
