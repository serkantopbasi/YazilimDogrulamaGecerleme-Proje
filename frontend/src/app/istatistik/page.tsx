"use client";

import { useEffect, useState } from "react";
import { StatCard } from "@/components/StatCard";
import { fetchStats, type Stats } from "@/lib/insights";
import { LEVELS, RULES } from "@/lib/rules";

export default function StatsPage() {
  const [stats, setStats] = useState<Stats | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    fetchStats()
      .then((s) => active && setStats(s))
      .catch((e) => active && setError(e instanceof Error ? e.message : "Bir hata oluştu"));
    return () => {
      active = false;
    };
  }, []);

  const max = Math.max(1, ...(stats?.rules.map((r) => r.count) ?? []));

  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-4xl px-5 py-8 sm:py-12">
        <header>
          <h1 className="text-xl font-bold tracking-tight">İstatistik</h1>
          <p className="text-xs text-slate-600">Bu tarayıcıdaki analizlerde hangi kural kaç kez tetiklendi</p>
        </header>

        {error && (
          <p data-testid="error" role="alert" className="mt-6 rounded-xl border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-700">
            {error}
          </p>
        )}
        {!stats && !error && <p className="mt-6 text-sm text-slate-600">Yükleniyor...</p>}
        {stats?.total === 0 && (
          <p data-testid="stats-empty" className="mt-6 rounded-2xl glass p-6 text-sm text-slate-600">
            Henüz analiz yok. Bir mesaj analiz edin, sayılar burada görünsün.
          </p>
        )}

        {stats && stats.total > 0 && (
          <>
            <div className="mt-6 grid gap-4 sm:grid-cols-4">
              <div data-testid="stats-total">
                <StatCard label="Toplam analiz" value={stats.total} hint="Geçmiş silinince sıfırlanır" />
              </div>
              {LEVELS.map((level) => (
                <div key={level.id} data-testid={`stats-${level.id}`}>
                  <StatCard label={level.label} value={stats.levels[level.id] ?? 0} hint={`${level.range} puan`} />
                </div>
              ))}
            </div>

            <section className="mt-6 rounded-2xl glass p-6">
              <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Tetiklenen kurallar</h2>
              {stats.rules.length === 0 && <p className="mt-3 text-sm text-slate-600">Hiçbir kural tetiklenmedi.</p>}
              <ul className="mt-3 space-y-3">
                {stats.rules.map((r) => (
                  <li key={r.id} data-testid="stats-rule">
                    <div className="flex justify-between gap-3 text-sm">
                      <span>
                        <span data-testid="stats-rule-id" className="mr-2 font-mono text-xs text-slate-600">
                          {r.id}
                        </span>
                        {RULES.find((x) => x.id === r.id)?.title ?? "Bağlantı hedefi"}
                      </span>
                      <span data-testid="stats-rule-count" className="font-mono text-slate-700">
                        {r.count}
                      </span>
                    </div>
                    <div className="mt-1.5 h-1.5 overflow-hidden rounded-full bg-slate-200">
                      <div className="h-full rounded-full bg-blue-600" style={{ width: `${(r.count / max) * 100}%` }} />
                    </div>
                  </li>
                ))}
              </ul>
            </section>
          </>
        )}
      </main>
    </div>
  );
}
