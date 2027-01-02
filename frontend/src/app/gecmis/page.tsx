"use client";

import { useEffect, useState } from "react";
import { RISK_INFO } from "@/lib/risk";
import { HistoryCharts } from "@/components/HistoryCharts";
import { StatCard } from "@/components/StatCard";
import { clearHistory, deleteEntry, downloadCsv, fetchHistory, type HistoryEntry } from "@/lib/history";
import { LEVELS } from "@/lib/rules";

type Status = "loading" | "ready" | "error";

/** Arama için: büyük/küçük harf ve ı/i farkı yok sayılır ("BIT.LY" yazınca "bit.ly" bulunur). */
function fold(text: string) {
  return text.toLocaleLowerCase("tr-TR").replaceAll("ı", "i");
}

function formatDate(iso: string) {
  const d = new Date(iso);
  return Number.isNaN(d.getTime()) ? iso : d.toLocaleString("tr-TR");
}

export default function HistoryPage() {
  const [entries, setEntries] = useState<HistoryEntry[]>([]);
  const [status, setStatus] = useState<Status>("loading");
  const [error, setError] = useState("");
  const [query, setQuery] = useState("");
  const [level, setLevel] = useState("");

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

  async function run(action: () => Promise<void>) {
    setError("");
    try {
      await action();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Bir hata oluştu");
    }
  }

  const removeOne = (id: number) =>
    run(async () => {
      await deleteEntry(id);
      setEntries((list) => list.filter((e) => e.id !== id));
    });

  const needle = fold(query.trim());
  const visible = entries.filter(
    (e) => (!level || e.level === level) && fold(e.summary).includes(needle),
  );

  async function clearAll() {
    setError("");
    try {
      await clearHistory();
      setEntries([]);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Bir hata oluştu");
    }
  }

  const total = entries.length;
  const average = total === 0 ? 0 : Math.round(entries.reduce((sum, e) => sum + e.score, 0) / total);
  const high = entries.filter((e) => e.level === "YUKSEK").length;

  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-5xl px-5 py-8 sm:py-12">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-xl font-bold tracking-tight">Analiz geçmişi</h1>
            <p className="text-xs text-slate-600">
              Bu tarayıcıdaki son 50 analizin. Başkaları göremez; mesajın yalnızca ilk 80 karakteri saklanır.
            </p>
          </div>
          <button
            type="button"
            data-testid="history-clear"
            onClick={clearAll}
            disabled={entries.length === 0}
            className="rounded-xl border border-red-500/40 px-4 py-2 text-sm text-red-700 transition hover:bg-red-500/10 disabled:cursor-not-allowed disabled:opacity-40"
          >
            Geçmişi temizle
          </button>
        </header>

        <div className="mt-6 grid gap-4 sm:grid-cols-3">
          <StatCard label="Toplam analiz" value={total} hint="Son 50 kayıt" testId="stat-total" />
          <StatCard label="Ortalama puan" value={`${average}/100`} hint="Tüm kayıtların ortalaması" testId="stat-average" />
          <StatCard
            label="Yüksek riskli"
            value={high}
            hint="60 puan ve üzeri"
            testId="stat-high"
            accent={high > 0 ? "text-red-700" : undefined}
          />
        </div>

        {total > 0 && (
          <div className="mt-4">
            <HistoryCharts entries={entries} />
          </div>
        )}

        {total > 0 && (
          <div className="mt-6 flex flex-wrap items-center gap-3">
            <input
              type="search"
              data-testid="history-search"
              aria-label="Geçmişte ara"
              placeholder="Mesaj içinde ara..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              className="min-w-48 flex-1 rounded-xl border border-slate-900/10 bg-slate-900/5 px-4 py-2 text-sm outline-none focus:border-blue-500/60"
            />
            <select
              data-testid="history-filter"
              aria-label="Risk seviyesine göre süz"
              value={level}
              onChange={(e) => setLevel(e.target.value)}
              className="rounded-xl border border-slate-900/10 bg-white px-3 py-2 text-sm"
            >
              <option value="">Tüm seviyeler</option>
              {LEVELS.map((l) => (
                <option key={l.id} value={l.id}>
                  {l.label}
                </option>
              ))}
            </select>
            <button
              type="button"
              data-testid="history-csv"
              onClick={() => run(downloadCsv)}
              className="rounded-xl border border-slate-900/10 px-4 py-2 text-sm text-slate-700 transition hover:bg-slate-900/5"
            >
              Tümünü CSV indir
            </button>
          </div>
        )}

        {error && (
          <p
            data-testid="error"
            role="alert"
            className="mt-6 rounded-xl border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-700"
          >
            {error}
          </p>
        )}

        <section className="mt-6 rounded-2xl glass p-2 sm:p-4">
          {status === "loading" && (
            <p data-testid="history-loading" className="p-6 text-center text-sm text-slate-600">
              Geçmiş yükleniyor...
            </p>
          )}
          {status === "ready" && entries.length === 0 && (
            <p data-testid="history-empty" className="p-6 text-center text-sm text-slate-600">
              Henüz kayıtlı analiz yok. Analiz sayfasında bir mesaj analiz ettiğinde burada görünür.
            </p>
          )}
          {entries.length > 0 && visible.length === 0 && (
            <p data-testid="history-no-match" className="p-6 text-center text-sm text-slate-600">
              Aramana uyan kayıt yok.
            </p>
          )}
          {visible.length > 0 && (
            <ul data-testid="history-list" className="divide-y divide-slate-900/10">
              {visible.map((e) => {
                const info = RISK_INFO[e.level];
                return (
                  <li
                    key={e.id}
                    data-testid="history-row"
                    className="flex flex-wrap items-center justify-between gap-3 px-3 py-3"
                  >
                    <div className="min-w-0 flex-1">
                      <p data-testid="history-summary" className="truncate font-mono text-sm text-slate-800">
                        {e.summary}
                      </p>
                      <p className="mt-0.5 text-xs text-slate-600">{formatDate(e.createdAt)}</p>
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
                      <button
                        type="button"
                        data-testid="history-delete"
                        aria-label={`Kaydı sil: ${e.summary}`}
                        onClick={() => removeOne(e.id)}
                        className="rounded-lg border border-slate-900/10 px-2.5 py-1 text-xs text-slate-600 transition hover:border-red-500/40 hover:text-red-800"
                      >
                        Sil
                      </button>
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
