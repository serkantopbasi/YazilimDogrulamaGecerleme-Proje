"use client";

import { useEffect, useState } from "react";
import { RiskGauge } from "@/components/RiskGauge";
import { LinkTrace } from "@/components/LinkTrace";
import { RiskResult } from "@/components/RiskResult";
import { analyzeText, checkHealth, MAX_TEXT_LENGTH, type AnalysisResult } from "@/lib/analyze";
import { EXAMPLES } from "@/lib/risk";
import { StatCard } from "@/components/StatCard";
import { RULES } from "@/lib/rules";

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
  const [analyzed, setAnalyzed] = useState("");
  const [following, setFollowing] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [engine, setEngine] = useState<Engine>("checking");

  const tooLong = text.length > MAX_TEXT_LENGTH;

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
      const next = await analyzeText(text);
      setAnalyzed(text);
      setResult(next);
      setEngine("online");
    } catch (e) {
      const message = e instanceof Error ? e.message : "Bir hata oluştu";
      setError(message);
      if (message === "Sunucuya ulaşılamadı") setEngine("offline");
    } finally {
      setLoading(false);
    }
  }

  async function followLinks() {
    setError("");
    setFollowing(true);
    try {
      setResult(await analyzeText(analyzed, true));
    } catch (e) {
      setError(e instanceof Error ? e.message : "Bir hata oluştu");
    } finally {
      setFollowing(false);
    }
  }

  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-6xl px-5 py-8 sm:py-12">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-xl font-bold tracking-tight">Tehdit analiz konsolu</h1>
            <p className="text-xs text-slate-400">Şüpheli mesajı veya bağlantıyı yapıştır, risk puanını gör</p>
          </div>
          <div
            data-testid="engine-status"
            className="flex items-center gap-2 rounded-full glass px-3 py-1.5 text-xs text-slate-300"
          >
            <span aria-hidden className={`h-2 w-2 rounded-full ${ENGINE_DOT[engine]}`} />
            {ENGINE_LABEL[engine]}
          </div>
        </header>

        <div className="mt-6 grid gap-4 sm:grid-cols-3">
          <StatCard label="Aktif kural" value={RULES.length} hint="R1-R16, kural tabanlı" />
          <StatCard label="Risk eşikleri" value="30 · 60" hint="Orta ve yüksek risk başlangıcı" />
          <StatCard label="Karar yöntemi" value="Deterministik" hint="Aynı metin, aynı sonuç" />
        </div>

        <div className="mt-6 grid gap-6 lg:grid-cols-2">
          {/* Girdi paneli */}
          <section className="rounded-2xl glass p-6">
            <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Analiz edilecek içerik</h2>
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
              className="mt-3 w-full resize-y rounded-xl border border-slate-700 bg-black/30 p-4 font-mono text-sm text-slate-200 outline-none placeholder:text-slate-400 focus:border-blue-500 focus:ring-2 focus:ring-blue-500/30"
            />
            <div
              className={`mt-1 text-right font-mono text-xs ${tooLong ? "text-red-400" : "text-slate-400"}`}
              data-testid="char-count"
            >
              {text.length} karakter{tooLong && ` (en fazla ${MAX_TEXT_LENGTH})`}
            </div>

            <div className="mt-3 flex flex-wrap items-center gap-2">
              <span className="text-xs text-slate-400">Örnek vaka:</span>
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
              disabled={loading || tooLong}
              className="mt-6 w-full rounded-xl bg-blue-500 px-6 py-3 font-semibold text-slate-950 shadow-lg shadow-blue-600/20 transition hover:bg-blue-400 disabled:opacity-60"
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
          <section className="rounded-2xl glass p-6">
            <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Risk değerlendirmesi</h2>
            <div className="mt-4">
              {result ? (
                <RiskResult result={result} text={analyzed} onFollowLinks={followLinks} following={following} />
              ) : (
                <div data-testid="placeholder" className="space-y-4 py-6 text-center">
                  <div className="mx-auto w-full max-w-xs opacity-60">
                    <RiskGauge score={null} color="#475569" />
                  </div>
                  <p className="text-sm text-slate-400">
                    {loading ? "İçerik analiz ediliyor..." : "Henüz analiz yapılmadı."}
                  </p>
                  <p className="text-xs text-slate-400">
                    Soldaki alana bir mesaj yapıştır veya örnek bir vaka seç.
                  </p>
                </div>
              )}
            </div>
          </section>
        </div>

        <LinkTrace message={text} />
      </main>
    </div>
  );
}
