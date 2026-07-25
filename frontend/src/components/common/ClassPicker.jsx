import { useEffect, useState } from 'react';
import { getMyCoordinatedClasses } from '../../api/coordinatorApi';

export default function ClassPicker({ value, onChange }) {
  const [classes, setClasses] = useState([]);

  useEffect(() => {
    getMyCoordinatedClasses().then(setClasses);
  }, []);

  return (
    <select className="rounded-lg border-gray-300" value={value || ''} onChange={(e) => onChange(e.target.value)}>
      <option value="">Select your class</option>
      {classes.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
    </select>
  );
}
