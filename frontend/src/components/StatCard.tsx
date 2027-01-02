import type { ReactNode } from "react";

/** Panelin üstündeki özet kutusu: küçük başlık, büyük değer ve isteğe bağlı alt açıklama. */
export function StatCard({
  label,
  value,
  hint,
  testId,
  accent,
}: {
  label: string;
  value: ReactNode;
  hint?: string;
  testId?: string;
  accent?: string;
}) {
  return (
    <div className="glass rounded-2xl p-5">
      <p className="text-[11px] font-semibold uppercase tracking-widest text-slate-600">{label}</p>
      <p data-testid={testId} className={`mt-2 truncate text-2xl font-bold tabular-nums xl:text-3xl ${accent ?? "text-slate-900"}`}>
        {value}
      </p>
      {hint && <p className="mt-1 text-xs text-slate-600">{hint}</p>}
    </div>
  );
}
