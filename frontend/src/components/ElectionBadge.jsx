export default function ElectionBadge({ status }) {
  const active = status === 'ACTIVE';
  return (
    <span className={`badge ${active ? 'badge-green' : 'badge-grey'}`}>
      {active ? '● Voting open' : '○ Voting closed'}
    </span>
  );
}
