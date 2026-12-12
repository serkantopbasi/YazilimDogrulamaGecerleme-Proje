"use client";

import { useState } from "react";
import { RiskResult } from "@/components/RiskResult";
import { analyzeText, type AnalysisResult } from "@/lib/analyze";
import { EXAMPLES } from "@/lib/risk";

export default function Home() {
  const [text, setText] = useState("");
  const [result, setResult] = useState<AnalysisResult | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function analyze() {
    setError("");
    setResult(null);
    setLoading(true);
    try {
      setResult(await analyzeText(text));
    } catch (e) {
      setError(e instanceof Error ? e.message : "Bir hata oluştu");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex-1 bg-gradient-to-b from-slate-50 to-white dark:from-slate-950 dark:to-black">
      <main className="mx-auto flex w-full max-w-2xl flex-col gap-6 px-5 py-12 sm:py-16">
        <header className="flex items-start gap-4">
          <div
            aria-hidden
            className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-indigo-600 text-white"
          >
            <svg viewBox="0 0 24 24" className="h-6 w-6" fill="none" stroke="currentColor" strokeWidth="2">
              <path d="M12 3l7 3v5c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6l7-3z" strokeLinejoin="round" />
              <path d="M9 12l2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </div>
          <div>
            <h1 className="text-3xl font-bold tracking-tight">GüvenliNet</h1>
            <p className="mt-1 text-slate-600 dark:text-slate-400">
              Şüpheli mesajı veya bağlantıyı yapıştır, dolandırıcılık risk puanını ve nedenlerini gör.
            </p>
          </div>
        </header>

        <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900">
          <label htmlFor="message" className="text-sm font-medium">
            Mesaj veya bağlantı
          </label>
          <textarea
            id="message"
            data-testid="message-input"
            value={text}
            onChange={(e) => setText(e.target.value)}
            rows={6}
            placeholder="Şüpheli mesajı buraya yapıştır..."
            className="mt-2 w-full resize-y rounded-xl border border-slate-300 bg-transparent p-3 text-sm outline-none focus:border-indigo-500 focus:ring-2 focus:ring-indigo-500/30 dark:border-slate-700"
          />
          <div className="mt-1 text-right text-xs text-slate-500" data-testid="char-count">
            {text.length} karakter
          </div>

          <div className="mt-3 flex flex-wrap items-center gap-2">
            <span className="text-xs text-slate-500">Örnek dene:</span>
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
                className="rounded-full border border-slate-300 px-3 py-1 text-xs hover:bg-slate-100 dark:border-slate-700 dark:hover:bg-slate-800"
              >
                {ex.title}
              </button>
            ))}
          </div>

          <button
            data-testid="analyze-button"
            onClick={analyze}
            disabled={loading}
            className="mt-5 w-full rounded-xl bg-indigo-600 px-6 py-3 font-medium text-white transition hover:bg-indigo-500 disabled:opacity-60"
          >
            {loading ? "Analiz ediliyor..." : "Analiz et"}
          </button>
        </section>

        {error && (
          <p
            data-testid="error"
            role="alert"
            className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/40 dark:text-red-400"
          >
            {error}
          </p>
        )}

        {result && <RiskResult result={result} />}

        <p className="text-center text-xs text-slate-500">
          Risk puanı tek başına dolandırıcılık kanıtı değildir. Bu bir eğitim projesidir.
        </p>
      </main>
    </div>
  );
}
