import { useEffect, useState } from 'react';
import DependentFilter from '../../components/DependentFilter/DependentFilter';
import SlotSelector from '../../components/SlotSelector/SlotSelector';
import { getStudentsForAttendance, submitAttendance } from '../../api/teacherApi';

export default function TakeAttendance() {
  const [filter, setFilter] = useState({});
  const [date, setDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [slot, setSlot] = useState(null);
  const [students, setStudents] = useState([]);
  const [statusMap, setStatusMap] = useState({});
  const [message, setMessage] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const ready = filter.classId && filter.subjectId && date && slot;

  useEffect(() => {
    setStudents([]);
    setStatusMap({});
    if (ready) {
      getStudentsForAttendance(filter.classId, filter.subjectId, filter.batchId || undefined)
        .then((data) => {
          setStudents(data);
          const initial = {};
          data.forEach((s) => (initial[s.id] = 'PRESENT'));
          setStatusMap(initial);
        })
        .catch(() => setMessage({ type: 'error', text: 'You are not assigned to this selection.' }));
    }
  }, [filter.classId, filter.subjectId, filter.batchId, date, slot]);

  const setAll = (status) => {
    const next = {};
    students.forEach((s) => (next[s.id] = status));
    setStatusMap(next);
  };

  const toggle = (id) => {
    setStatusMap((prev) => ({ ...prev, [id]: prev[id] === 'PRESENT' ? 'ABSENT' : 'PRESENT' }));
  };

  const handleSubmit = async () => {
    setSubmitting(true);
    setMessage(null);
    try {
      await submitAttendance({
        classId: filter.classId,
        subjectId: filter.subjectId,
        batchId: filter.batchId || null,
        sessionDate: date,
        slotNumber: slot,
        records: students.map((s) => ({ studentId: s.id, status: statusMap[s.id] })),
      });
      setMessage({ type: 'success', text: 'Attendance submitted successfully.' });
    } catch (err) {
      if (err.response?.status === 409) {
        setMessage({ type: 'error', text: 'Session already started by another teacher for this slot.' });
      } else if (err.response?.status === 403) {
        setMessage({ type: 'error', text: 'You are not authorized for this class/subject/batch.' });
      } else {
        setMessage({ type: 'error', text: 'Failed to submit attendance. Please try again.' });
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-5xl mx-auto p-6 space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Take Attendance</h1>

      <div className="bg-white rounded-2xl shadow-sm p-6 space-y-6">
        <DependentFilter onChange={setFilter} />

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Date</label>
            <input
              type="date"
              className="w-full rounded-lg border-gray-300 shadow-sm focus:ring-primary focus:border-primary"
              value={date}
              onChange={(e) => setDate(e.target.value)}
            />
          </div>
        </div>

        {filter.subjectId && (
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Slot</label>
            <SlotSelector subjectType={filter.subjectType} value={slot} onChange={setSlot} />
          </div>
        )}
      </div>

      {message && (
        <div className={`p-3 rounded-lg text-sm ${message.type === 'error' ? 'bg-red-50 text-red-700' : 'bg-green-50 text-green-700'}`}>
          {message.text}
        </div>
      )}

      {ready && students.length > 0 && (
        <div className="bg-white rounded-2xl shadow-sm overflow-hidden">
          <div className="flex flex-wrap gap-2 p-4 border-b">
            <button onClick={() => setAll('PRESENT')} className="px-3 py-1.5 text-sm rounded-lg bg-green-50 text-green-700 hover:bg-green-100">
              Select All Present
            </button>
            <button onClick={() => setAll('ABSENT')} className="px-3 py-1.5 text-sm rounded-lg bg-red-50 text-red-700 hover:bg-red-100">
              Select All Absent
            </button>
          </div>

          <div className="max-h-[420px] overflow-y-auto">
            <table className="w-full text-sm">
              <thead className="sticky top-0 bg-gray-50 text-gray-600">
                <tr>
                  <th className="text-left px-4 py-2">Roll No</th>
                  <th className="text-left px-4 py-2">Student Name</th>
                  <th className="text-center px-4 py-2">Status</th>
                </tr>
              </thead>
              <tbody>
                {students.map((s, i) => (
                  <tr key={s.id} className={i % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
                    <td className="px-4 py-2">{s.rollNumber}</td>
                    <td className="px-4 py-2">{s.fullName}</td>
                    <td className="px-4 py-2 text-center">
                      <button
                        onClick={() => toggle(s.id)}
                        className={`px-3 py-1 rounded-full text-xs font-medium ${
                          statusMap[s.id] === 'PRESENT' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                        }`}
                      >
                        {statusMap[s.id]}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="sticky bottom-0 bg-white border-t p-4 flex justify-end">
            <button
              onClick={handleSubmit}
              disabled={submitting}
              className="bg-primary hover:bg-primary-dark text-white font-medium px-6 py-2 rounded-lg disabled:opacity-60"
            >
              {submitting ? 'Submitting...' : 'Submit Attendance'}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
