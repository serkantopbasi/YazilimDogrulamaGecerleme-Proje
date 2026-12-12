import type { AnalysisResult } from "@/lib/analyze";
import { RISK_INFO } from "@/lib/risk";

export function RiskResult({ result }: { result: AnalysisResult }) {
  const info = RISK_INFO[result.level];
  return (
    <section data-testid="result" className={`rounded-2xl border p-6 ${info.card}`}>
      <div className="flex items-end justify-between gap-4">
        <div>
          <p data-testid="level" className={`text-lg font-semibold ${info.text}`}>
            {info.label}
          </p>
          <p className="mt-1 text-sm text-slate-600 dark:text-slate-400">{info.hint}</p>
        </div>
        <p data-testid="score" className={`text-4xl font-bold tabular-nums ${info.text}`}>
          {result.score}/100
        </p>
      </div>

      <div
        role="progressbar"
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={result.score}
        aria-label="Risk puanı"
        className="mt-4 h-2.5 overflow-hidden rounded-full bg-black/10 dark:bg-white/10"
      >
        <div className={`h-full rounded-full transition-all ${info.bar}`} style={{ width: `${result.score}%` }} />
      </div>

      <h2 className="mt-6 text-sm font-semibold uppercase tracking-wide text-slate-500">Neden?</h2>
      {result.reasons.length === 0 ? (
        <p className="mt-2 text-sm text-slate-600 dark:text-slate-400">Hiçbir risk kuralı eşleşmedi.</p>
      ) : null}
      <ul data-testid="reasons" className="mt-2 space-y-2">
        {result.reasons.map((reason) => (
          <li key={reason} className="flex items-start gap-2 text-sm">
            <span aria-hidden className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${info.bar}`} />
            <span>{reason}</span>
          </li>
        ))}
      </ul>
    </section>
  );
}
