const THEORY_SLOTS = [
  { number: 1, label: '8:30–9:30 AM' },
  { number: 2, label: '9:30–10:30 AM' },
  { number: 3, label: '10:30–11:30 AM' },
  { number: 4, label: '11:30 AM–12:30 PM' },
  { number: 5, label: '1:15–2:15 PM' },
  { number: 6, label: '2:15–3:15 PM' },
  { number: 7, label: '3:15–4:15 PM' },
];

const PRACTICAL_SLOTS = [
  { number: 1, label: '8:30–10:30 AM' },
  { number: 2, label: '10:30 AM–12:30 PM' },
  { number: 3, label: '1:15–3:15 PM' },
  { number: 4, label: '3:15–5:15 PM' },
];

// subjectType: 'TH' | 'PR' — auto-switches slot set. Single-select rounded chips.
export default function SlotSelector({ subjectType, value, onChange }) {
  const slots = subjectType === 'PR' ? PRACTICAL_SLOTS : THEORY_SLOTS;

  return (
    <div className="flex flex-wrap gap-2">
      {slots.map((slot) => {
        const selected = value === slot.number;
        return (
          <button
            key={slot.number}
            type="button"
            onClick={() => onChange(slot.number)}
            className={`px-4 py-2 rounded-full text-sm font-medium border transition
              ${selected
                ? 'bg-primary text-white border-primary shadow'
                : 'bg-white text-gray-700 border-gray-300 hover:border-primary'}`}
          >
            {slot.label}
          </button>
        );
      })}
    </div>
  );
}
