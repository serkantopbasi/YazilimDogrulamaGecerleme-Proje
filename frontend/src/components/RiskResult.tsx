import type { AnalysisResult } from "@/lib/analyze";
import { RISK_INFO } from "@/lib/risk";
import { HighlightedMessage } from "./HighlightedMessage";
import { Explanation, Feedback } from "./ResultExtras";
import { RiskGauge } from "./RiskGauge";

type Props = {
  result: AnalysisResult;
  /** Analiz edilen metin (kutudaki sonradan değişse de rapor bunu gösterir). */
  text: string;
  onFollowLinks: () => void;
  following: boolean;
};

export function RiskResult({ result, text, onFollowLinks, following }: Props) {
  const info = RISK_INFO[result.level];
  return (
    <section data-testid="result" data-print-report className="space-y-6">
      <p className="hidden text-lg font-bold print:block">GüvenliNet analiz raporu · {new Date().toLocaleString("tr-TR")}</p>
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
        <p className="mt-2 text-sm text-slate-600">{info.hint}</p>
      </div>

      <div>
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">İncelenen mesaj</h2>
        <div className="mt-2 rounded-xl glass p-4">
          <HighlightedMessage text={text} highlights={result.highlights} />
        </div>
      </div>

      {result.links.length > 0 && (
        <div data-testid="links">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Mesajdaki bağlantılar</h2>
          <ul className="mt-2 space-y-2">
            {result.links.map((link) => {
              const d = result.destinations?.find((x) => x.link === link);
              return (
                <li key={link} data-testid="link-item" className="rounded-xl glass p-3 text-sm">
                  <span className="block break-all font-mono text-slate-800">{link}</span>
                  {d && (
                    <span data-testid="link-destination" className="mt-1 block break-all text-xs text-slate-600">
                      {d.outcome === "GUVENSIZ"
                        ? "Güvenlik nedeniyle izlenmedi."
                        : d.outcome === "ULASILAMADI" || d.outcome === "ZAMAN_ASIMI"
                          ? "Hedefe ulaşılamadı."
                          : `Son durak: ${d.finalHost}${d.hostChanged ? " (alan adı değişiyor)" : ""}`}
                    </span>
                  )}
                </li>
              );
            })}
          </ul>
          {!result.destinations && (
            <button
              type="button"
              data-testid="follow-links"
              onClick={onFollowLinks}
              disabled={following}
              className="mt-2 rounded-xl border border-blue-500/50 px-4 py-2 text-sm text-blue-700 transition hover:bg-blue-500/10 disabled:opacity-60 print:hidden"
            >
              {following ? "Hedefler kontrol ediliyor..." : "Bağlantıların hedefini de kontrol et"}
            </button>
          )}
        </div>
      )}

      <div>
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Tespit edilen sinyaller</h2>
        {result.signals.length === 0 && (
          <p className="mt-3 text-sm text-slate-600">Hiçbir risk kuralı eşleşmedi.</p>
        )}
        <ul data-testid="reasons" className="mt-3 space-y-3">
          {result.signals.map((s) => (
            <li key={s.id}>
              <div className="flex items-center justify-between gap-3 text-sm">
                <span className="flex items-center gap-2">
                  <span
                    data-testid="signal-id"
                    className="rounded border border-slate-900/10 bg-slate-900/5 px-1.5 py-0.5 font-mono text-[10px] text-slate-600"
                  >
                    {s.id}
                  </span>
                  <span data-testid="reason-text">{s.reason}</span>
                </span>
                <span data-testid="signal-points" className={`font-mono text-xs ${info.text}`}>
                  +{s.points}
                </span>
              </div>
              <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-slate-200">
                <div
                  className="h-full rounded-full"
                  style={{ width: `${Math.min(100, s.points)}%`, background: info.color }}
                />
              </div>
            </li>
          ))}
        </ul>
      </div>

      <div className="rounded-xl glass p-4">
        <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Önerilen aksiyon</h2>
        <ul data-testid="actions" className="mt-2 space-y-1.5 text-sm text-slate-700">
          {info.actions.map((a) => (
            <li key={a} className="flex gap-2">
              <span aria-hidden className={info.text}>›</span>
              <span>{a}</span>
            </li>
          ))}
        </ul>
      </div>

      {/* key: başka bir mesaj analiz edilince açıklama ve bildirim durumu sıfırlanır */}
      <Explanation key={`explain-${text}`} text={text} />
      <Feedback key={`feedback-${text}`} text={text} />

      <button
        type="button"
        data-testid="print-report"
        onClick={() => window.print()}
        className="w-full rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-semibold text-slate-800 transition hover:border-blue-500 print:hidden"
      >
        Raporu yazdır / PDF olarak kaydet
      </button>
    </section>
  );
}
