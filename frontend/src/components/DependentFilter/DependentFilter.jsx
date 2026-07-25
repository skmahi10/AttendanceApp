import { useEffect, useState } from 'react';
import { getMyClasses, getMySubjects, getMyBatches } from '../../api/teacherApi';

/**
 * Single shared filter component used identically by the Attendance page
 * and the Reports page. Academic Year is resolved server-side (not shown here).
 * Selecting a Class only shows Subjects assigned to THIS teacher for that class.
 * Selecting a Subject only shows Batches assigned to THIS teacher for that subject.
 */
export default function DependentFilter({ onChange }) {
  const [classes, setClasses] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [batches, setBatches] = useState([]);

  const [classId, setClassId] = useState('');
  const [subjectId, setSubjectId] = useState('');
  const [batchId, setBatchId] = useState('');

  useEffect(() => {
    getMyClasses().then(setClasses);
  }, []);

  useEffect(() => {
    setSubjectId('');
    setBatches([]);
    setBatchId('');
    if (classId) getMySubjects(classId).then(setSubjects);
    else setSubjects([]);
  }, [classId]);

  useEffect(() => {
    setBatchId('');
    const subject = subjects.find((s) => String(s.id) === String(subjectId));
    if (subjectId && subject?.type === 'PR') {
      getMyBatches(subjectId).then(setBatches);
    } else {
      setBatches([]);
    }
  }, [subjectId]);

  useEffect(() => {
    const subject = subjects.find((s) => String(s.id) === String(subjectId));
    onChange?.({
      classId: classId || null,
      subjectId: subjectId || null,
      subjectType: subject?.type || null,
      batchId: batchId || null,
    });
  }, [classId, subjectId, batchId]);

  return (
    <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Class</label>
        <select
          className="w-full rounded-lg border-gray-300 shadow-sm focus:ring-primary focus:border-primary"
          value={classId}
          onChange={(e) => setClassId(e.target.value)}
        >
          <option value="">Select class</option>
          {classes.map((c) => (
            <option key={c.id} value={c.id}>{c.name}</option>
          ))}
        </select>
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Subject</label>
        <select
          className="w-full rounded-lg border-gray-300 shadow-sm focus:ring-primary focus:border-primary disabled:bg-gray-100"
          value={subjectId}
          onChange={(e) => setSubjectId(e.target.value)}
          disabled={!classId}
        >
          <option value="">Select subject</option>
          {subjects.map((s) => (
            <option key={s.id} value={s.id}>{s.name} ({s.type})</option>
          ))}
        </select>
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Batch</label>
        <select
          className="w-full rounded-lg border-gray-300 shadow-sm focus:ring-primary focus:border-primary disabled:bg-gray-100"
          value={batchId}
          onChange={(e) => setBatchId(e.target.value)}
          disabled={batches.length === 0}
        >
          <option value="">{batches.length ? 'Select batch' : 'Entire Class'}</option>
          {batches.map((b) => (
            <option key={b.id} value={b.id}>{b.label}</option>
          ))}
        </select>
      </div>
    </div>
  );
}
