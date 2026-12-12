"use client";

import { useEffect, useState } from "react";
import { RiskGauge } from "@/components/RiskGauge";
import { RiskResult } from "@/components/RiskResult";
import { analyzeText, checkHealth, type AnalysisResult } from "@/lib/analyze";
import { EXAMPLES } from "@/lib/risk";

type Engine = "checking" | "online" | "offline";

const ENGINE_LABEL: Record<Engine, string> = {
  checking: "Motor kontrol ediliyor",
  online: "Analiz motoru çevrimiçi",
  offline: "Analiz motoru çevrimdışı",
};
const ENGINE_DOT: Record<Engine, string> = {
  checking: "bg-slate-500",
  online: "bg-emerald-400 shadow-[0_0_8px_#34d399]",
  offline: "bg-red-400 shadow-[0_0_8px_#f87171]",
};

export default function Home() {
  const [text, setText] = useState("");
  const [result, setResult] = useState<AnalysisResult | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [engine, setEngine] = useState<Engine>("checking");

  useEffect(() => {
    let active = true;
    checkHealth().then((ok) => active && setEngine(ok ? "online" : "offline"));
    return () => {
      active = false;
    };
  }, []);

  async function analyze() {
    setError("");
    setResult(null);
    setLoading(true);
    try {
      setResult(await analyzeText(text));
      setEngine("online");
    } catch (e) {
      const message = e instanceof Error ? e.message : "Bir hata oluştu";
      setError(message);
      if (message === "Sunucuya ulaşılamadı") setEngine("offline");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-6xl px-5 py-8 sm:py-12">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div
              aria-hidden
              className="flex h-11 w-11 items-center justify-center rounded-xl border border-blue-500/40 bg-blue-500/10 text-blue-400"
            >
              <svg viewBox="0 0 24 24" className="h-6 w-6" fill="none" stroke="currentColor" strokeWidth="2">
                <path d="M12 3l7 3v5c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6l7-3z" strokeLinejoin="round" />
                <path d="M9 12l2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </div>
            <div>
              <h1 className="text-xl font-bold tracking-tight">GüvenliNet</h1>
              <p className="text-xs text-slate-400">Dolandırıcılık tehdit analiz konsolu</p>
            </div>
          </div>
          <div
            data-testid="engine-status"
            className="flex items-center gap-2 rounded-full border border-slate-700 bg-slate-900/70 px-3 py-1.5 text-xs text-slate-300"
          >
            <span aria-hidden className={`h-2 w-2 rounded-full ${ENGINE_DOT[engine]}`} />
            {ENGINE_LABEL[engine]}
          </div>
        </header>

        <div className="mt-8 grid gap-6 lg:grid-cols-2">
          {/* Girdi paneli */}
          <section className="rounded-2xl border border-slate-800 bg-slate-900/60 p-6 backdrop-blur">
            <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-500">Analiz edilecek içerik</h2>
            <label htmlFor="message" className="sr-only">
              Mesaj veya bağlantı
            </label>
            <textarea
              id="message"
              data-testid="message-input"
              value={text}
              onChange={(e) => setText(e.target.value)}
              rows={9}
              placeholder="Şüpheli mesajı veya bağlantıyı buraya yapıştır..."
              className="mt-3 w-full resize-y rounded-xl border border-slate-700 bg-slate-950/70 p-4 font-mono text-sm text-slate-200 outline-none placeholder:text-slate-600 focus:border-blue-500 focus:ring-2 focus:ring-blue-500/30"
            />
            <div className="mt-1 text-right font-mono text-xs text-slate-500" data-testid="char-count">
              {text.length} karakter
            </div>

            <div className="mt-3 flex flex-wrap items-center gap-2">
              <span className="text-xs text-slate-500">Örnek vaka:</span>
              {EXAMPLES.map((ex) => (
                <button
                  key={ex.id}
                  type="button"
                  data-testid={`example-${ex.id}`}
                  onClick={() => {
                    setText(ex.text);
                    setResult(null);
                    setError("");
                  }}
                  className="rounded-full border border-slate-700 px-3 py-1 text-xs text-slate-300 transition hover:border-blue-500 hover:text-blue-300"
                >
                  {ex.title}
                </button>
              ))}
            </div>

            <button
              data-testid="analyze-button"
              onClick={analyze}
              disabled={loading}
              className="mt-6 w-full rounded-xl bg-blue-600 px-6 py-3 font-semibold text-white shadow-lg shadow-blue-600/20 transition hover:bg-blue-500 disabled:opacity-60"
            >
              {loading ? "Analiz ediliyor..." : "Analiz et"}
            </button>

            {error && (
              <p
                data-testid="error"
                role="alert"
                className="mt-4 rounded-xl border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-300"
              >
                {error}
              </p>
            )}
          </section>

          {/* Değerlendirme paneli */}
          <section className="rounded-2xl border border-slate-800 bg-slate-900/60 p-6 backdrop-blur">
            <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-500">Risk değerlendirmesi</h2>
            <div className="mt-4">
              {result ? (
                <RiskResult result={result} />
              ) : (
                <div data-testid="placeholder" className="space-y-4 py-6 text-center">
                  <div className="mx-auto w-full max-w-xs opacity-60">
                    <RiskGauge score={null} color="#475569" />
                  </div>
                  <p className="text-sm text-slate-400">
                    {loading ? "İçerik analiz ediliyor..." : "Henüz analiz yapılmadı."}
                  </p>
                  <p className="text-xs text-slate-600">
                    Soldaki alana bir mesaj yapıştır veya örnek bir vaka seç.
                  </p>
                </div>
              )}
            </div>
          </section>
        </div>

        <p className="mt-8 text-center text-xs text-slate-600">
          Risk puanı tek başına dolandırıcılık kanıtı değildir. Bu bir eğitim projesidir.
        </p>
      </main>
    </div>
  );
}
