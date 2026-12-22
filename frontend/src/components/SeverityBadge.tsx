export default function SeverityBadge({ severity }: { severity: string }) {
  const s = (severity || 'INFO').toUpperCase();
  const styles: Record<string, string> = {
    HIGH: 'bg-red-50 text-red-700 border-red-200',
    MEDIUM: 'bg-amber-50 text-amber-700 border-amber-200',
    LOW: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    INFO: 'bg-slate-50 text-slate-700 border-slate-200',
  };
  return (
    <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium border ${styles[s] || styles.INFO}`}>
      {s}
    </span>
  );
}
