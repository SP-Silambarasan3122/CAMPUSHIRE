export default function StatCard({ label, value }) {
  return <article className="stat-card"><p>{label}</p><strong>{value ?? 0}</strong></article>
}
