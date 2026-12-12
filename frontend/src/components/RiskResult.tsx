import type { AnalysisResult } from "@/lib/analyze";
import { RISK_INFO } from "@/lib/risk";
import { RiskGauge } from "./RiskGauge";

export function RiskResult({ result }: { result: AnalysisResult }) {
  const info = RISK_INFO[result.level];
  return (
    <section data-testid="result" className="space-y-6">
      <div className="relative mx-auto w-full max-w-xs">
        <RiskGauge score={result.score} color={info.color} />
        <div className="absolute inset-x-0 bottom-0 text-center">
          <p data-testid="score" className={`text-4xl font-bold tabular-nums ${info.text}`}>
            {result.score}/100
          </p>
        </div>
      </div>

      <div className="text-center">
        <span
          data-testid="level"
          className={`inline-block rounded-full border px-4 py-1 text-sm font-semibold ${info.badge}`}
        >
          {info.label}
        </span>
        <p className="mt-2 text-sm text-slate-400">{info.hint}</p>
      </div>

      <div>
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-500">Tespit edilen sinyaller</h2>
        {result.signals.length === 0 && (
          <p className="mt-3 text-sm text-slate-400">Hiçbir risk kuralı eşleşmedi.</p>
        )}
        <ul data-testid="reasons" className="mt-3 space-y-3">
          {result.signals.map((s) => (
            <li key={s.id}>
              <div className="flex items-center justify-between gap-3 text-sm">
                <span className="flex items-center gap-2">
                  <span
                    data-testid="signal-id"
                    className="rounded border border-slate-700 bg-slate-800/60 px-1.5 py-0.5 font-mono text-[10px] text-slate-400"
                  >
                    {s.id}
                  </span>
                  <span data-testid="reason-text">{s.reason}</span>
                </span>
                <span data-testid="signal-points" className={`font-mono text-xs ${info.text}`}>
                  +{s.points}
                </span>
              </div>
              <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-slate-800">
                <div
                  className="h-full rounded-full"
                  style={{ width: `${Math.min(100, s.points)}%`, background: info.color }}
                />
              </div>
            </li>
          ))}
        </ul>
      </div>

      <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-4">
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-500">Önerilen aksiyon</h2>
        <ul data-testid="actions" className="mt-2 space-y-1.5 text-sm text-slate-300">
          {info.actions.map((a) => (
            <li key={a} className="flex gap-2">
              <span aria-hidden className={info.text}>›</span>
              <span>{a}</span>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
