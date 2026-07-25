import { useState } from 'react';
import DependentFilter from '../../components/DependentFilter/DependentFilter';
import { generateReport } from '../../api/reportApi';

const PRESETS = {
  'Show All': {},
  'Below 75%': { maxPercent: 75 },
  'Below 65%': { maxPercent: 65 },
  'Above 75%': { minPercent: 75 },
  'Above 85%': { minPercent: 85 },
};

const STATUS_STYLE = {
  EXCELLENT: 'bg-blue-100 text-blue-700',
  GOOD: 'bg-green-100 text-green-700',
  WARNING: 'bg-orange-100 text-orange-700',
  DEFAULTER: 'bg-red-100 text-red-700',
};

export default function Reports() {
  const [filter, setFilter] = useState({});
  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');
  const [minPercent, setMinPercent] = useState('');
  const [maxPercent, setMaxPercent] = useState('');
  const [rows, setRows] = useState([]);
  const [error, setError] = useState('');

  const ready = filter.classId && filter.subjectId && fromDate && toDate;

  const handleGenerate = async () => {
    setError('');
    try {
      const data = await generateReport({
        classId: filter.classId,
        subjectId: filter.subjectId,
        batchId: filter.batchId || undefined,
        fromDate,
        toDate,
        minPercent: minPercent || undefined,
        maxPercent: maxPercent || undefined,
      });
      setRows(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate report.');
    }
  };

  const applyPreset = (preset) => {
    setMinPercent(PRESETS[preset].minPercent ?? '');
    setMaxPercent(PRESETS[preset].maxPercent ?? '');
  };

  return (
    <div className="max-w-5xl mx-auto p-6 space-y-6">
      <h1 className="text-2xl font-semibold text-gray-800">Reports</h1>

      <div className="bg-white rounded-2xl shadow-sm p-6 space-y-4">
        <DependentFilter onChange={setFilter} />

        <div className="grid grid-cols-1 sm:grid-cols-4 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">From Date</label>
            <input type="date" className="w-full rounded-lg border-gray-300" value={fromDate} onChange={(e) => setFromDate(e.target.value)} />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">To Date</label>
            <input type="date" className="w-full rounded-lg border-gray-300" value={toDate} onChange={(e) => setToDate(e.target.value)} />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Min %</label>
            <input type="number" className="w-full rounded-lg border-gray-300" value={minPercent} onChange={(e) => setMinPercent(e.target.value)} />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Max %</label>
            <input type="number" className="w-full rounded-lg border-gray-300" value={maxPercent} onChange={(e) => setMaxPercent(e.target.value)} />
          </div>
        </div>

        <div className="flex flex-wrap gap-2">
          {Object.keys(PRESETS).map((p) => (
            <button key={p} onClick={() => applyPreset(p)} className="text-xs bg-gray-100 hover:bg-gray-200 px-3 py-1.5 rounded-full">
              {p}
            </button>
          ))}
        </div>

        <button
          onClick={handleGenerate}
          disabled={!ready}
          className="bg-primary hover:bg-primary-dark text-white font-medium px-6 py-2 rounded-lg disabled:opacity-50"
        >
          Generate Report
        </button>
        {error && <div className="text-sm text-red-600 bg-red-50 p-2 rounded">{error}</div>}
      </div>

      {rows.length > 0 && (
        <div className="bg-white rounded-2xl shadow-sm overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-gray-600 sticky top-0">
              <tr>
                <th className="text-left px-4 py-2">Roll No</th>
                <th className="text-left px-4 py-2">Name</th>
                <th className="text-left px-4 py-2">Subject</th>
                <th className="text-center px-4 py-2">Conducted</th>
                <th className="text-center px-4 py-2">Attended</th>
                <th className="text-center px-4 py-2">%</th>
                <th className="text-center px-4 py-2">Status</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r, i) => (
                <tr key={r.studentId} className={i % 2 === 0 ? 'bg-white' : 'bg-gray-50'}>
                  <td className="px-4 py-2">{r.rollNumber}</td>
                  <td className="px-4 py-2">{r.studentName}</td>
                  <td className="px-4 py-2">{r.subject}</td>
                  <td className="px-4 py-2 text-center">{r.classesConducted}</td>
                  <td className="px-4 py-2 text-center">{r.classesAttended}</td>
                  <td className="px-4 py-2 text-center">{r.attendancePercentage}%</td>
                  <td className="px-4 py-2 text-center">
                    <span className={`px-2 py-1 rounded-full text-xs ${STATUS_STYLE[r.status]}`}>{r.status}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
