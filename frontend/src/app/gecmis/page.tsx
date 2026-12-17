"use client";

import { useEffect, useState } from "react";
import { RISK_INFO } from "@/lib/risk";
import { clearHistory, fetchHistory, type HistoryEntry } from "@/lib/history";

type Status = "loading" | "ready" | "error";

function formatDate(iso: string) {
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? iso : d.toLocaleString("tr-TR");
}

export default function HistoryPage() {
  const [entries, setEntries] = useState<HistoryEntry[]>([]);
  const [status, setStatus] = useState<Status>("loading");
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    fetchHistory()
      .then((list) => {
        if (!active) return;
        setEntries(list);
        setStatus("ready");
      })
      .catch((e: Error) => {
        if (!active) return;
        setError(e.message);
        setStatus("error");
      });
    return () => {
      active = false;
    };
  }, []);

  async function clearAll() {
    setError("");
    try {
      await clearHistory();
      setEntries([]);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Bir hata oluştu");
    }
  }

  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-4xl px-5 py-8 sm:py-12">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-xl font-bold tracking-tight">Analiz geçmişi</h1>
            <p className="text-xs text-slate-400">
              Son 50 analiz. Gizlilik için mesajın yalnızca ilk 80 karakteri saklanır.
            </p>
          </div>
          <button
            type="button"
            data-testid="history-clear"
            onClick={clearAll}
            disabled={entries.length === 0}
            className="rounded-xl border border-red-500/40 px-4 py-2 text-sm text-red-300 transition hover:bg-red-500/10 disabled:cursor-not-allowed disabled:opacity-40"
          >
            Geçmişi temizle
          </button>
        </header>

        {error && (
          <p
            data-testid="error"
            role="alert"
            className="mt-6 rounded-xl border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-300"
          >
            {error}
          </p>
        )}

        <section className="mt-6 rounded-2xl border border-slate-800 bg-slate-900/60 p-2 backdrop-blur sm:p-4">
          {status === "loading" && (
            <p data-testid="history-loading" className="p-6 text-center text-sm text-slate-400">
              Geçmiş yükleniyor...
            </p>
          )}
          {status === "ready" && entries.length === 0 && (
            <p data-testid="history-empty" className="p-6 text-center text-sm text-slate-400">
              Henüz kayıtlı analiz yok. Analiz sayfasında bir mesaj analiz ettiğinde burada görünür.
            </p>
          )}
          {entries.length > 0 && (
            <ul data-testid="history-list" className="divide-y divide-slate-800">
              {entries.map((e) => {
                const info = RISK_INFO[e.level];
                return (
                  <li
                    key={e.id}
                    data-testid="history-row"
                    className="flex flex-wrap items-center justify-between gap-3 px-3 py-3"
                  >
                    <div className="min-w-0 flex-1">
                      <p data-testid="history-summary" className="truncate font-mono text-sm text-slate-200">
                        {e.summary}
                      </p>
                      <p className="mt-0.5 text-xs text-slate-500">{formatDate(e.createdAt)}</p>
                    </div>
                    <div className="flex items-center gap-3">
                      <span data-testid="history-score" className={`font-mono text-sm tabular-nums ${info.text}`}>
                        {e.score}/100
                      </span>
                      <span
                        data-testid="history-level"
                        className={`rounded-full border px-3 py-0.5 text-xs font-semibold ${info.badge}`}
                      >
                        {info.label}
                      </span>
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </section>
      </main>
    </div>
  );
}
