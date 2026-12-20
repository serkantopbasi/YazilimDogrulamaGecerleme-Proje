import { RISK_INFO } from "@/lib/risk";
import type { HistoryEntry } from "@/lib/history";
import type { RiskLevel } from "@/lib/analyze";

const LEVELS: RiskLevel[] = ["DUSUK", "ORTA", "YUKSEK"];

/** Seviye dağılımı (yatay çubuklar) ve son analizlerin puan grafiği (dikey çubuklar). */
export function HistoryCharts({ entries }: { entries: HistoryEntry[] }) {
  const counts = Object.fromEntries(LEVELS.map((l) => [l, entries.filter((e) => e.level === l).length])) as Record<
    RiskLevel,
    number
  >;
  const max = Math.max(1, ...Object.values(counts));
  const SLOTS = 16;
  const recent = entries.slice(0, SLOTS).reverse(); // soldan sağa eskiden yeniye
  const offset = SLOTS - recent.length; // az kayıtta çubuklar sağa yaslanır, en yeni hep sağda

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <section className="glass rounded-2xl p-5" data-testid="chart-levels">
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Risk dağılımı</h2>
        <ul className="mt-4 space-y-3">
          {LEVELS.map((l) => (
            <li key={l}>
              <div className="flex justify-between text-sm">
                <span className={RISK_INFO[l].text}>{RISK_INFO[l].label}</span>
                <span data-testid={`count-${l}`} className="font-mono text-slate-300">
                  {counts[l]}
                </span>
              </div>
              <div className="mt-1.5 h-2 overflow-hidden rounded-full bg-white/5">
                <div
                  className="h-full rounded-full transition-[width] duration-700"
                  style={{ width: `${(counts[l] / max) * 100}%`, background: RISK_INFO[l].color }}
                />
              </div>
            </li>
          ))}
        </ul>
      </section>

      <section className="glass rounded-2xl p-5" data-testid="chart-trend">
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Son analizlerin puanı</h2>
        <svg viewBox="0 0 320 110" className="mt-4 w-full" role="img" aria-label="Son analizlerin puan grafiği">
          {[0, 50, 100].map((v) => (
            <line key={v} x1="0" x2="320" y1={100 - v} y2={100 - v} stroke="rgba(255,255,255,0.07)" strokeDasharray="3 4" />
          ))}
          {recent.map((e, i) => {
            const w = 320 / SLOTS;
            const h = Math.max(2, e.score);
            return (
              <rect
                key={e.id}
                x={(i + offset) * w + 3}
                y={100 - h}
                width={w - 6}
                height={h}
                rx="3"
                fill={RISK_INFO[e.level].color}
                opacity="0.9"
              />
            );
          })}
        </svg>
      </section>
    </div>
  );
}
