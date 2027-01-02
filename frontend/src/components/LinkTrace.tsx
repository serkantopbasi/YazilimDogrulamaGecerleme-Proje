"use client";

import { useState } from "react";
import { firstLink, traceLink, type TraceResult } from "@/lib/trace";

function statusClass(status: number): string {
  if (status === 0) return "text-red-700";
  if (status >= 300 && status < 400) return "text-amber-800";
  if (status >= 400) return "text-red-700";
  return "text-emerald-800";
}

/** "Bağlantı nereye gidiyor?" kartı: adres sunucuda izlenir, sayfa bu tarayıcıda açılmaz. */
export function LinkTrace({ message }: { message: string }) {
  const [url, setUrl] = useState("");
  const [result, setResult] = useState<TraceResult | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const found = firstLink(message);

  async function trace() {
    setError("");
    setResult(null);
    setLoading(true);
    try {
      setResult(await traceLink(url));
    } catch (e) {
      setError(e instanceof Error ? e.message : "Bir hata oluştu");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section data-testid="trace-card" className="mt-6 rounded-2xl glass p-6">
      <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Bağlantı nereye gidiyor?</h2>
      <p className="mt-2 text-xs text-slate-600">
        Bağlantı senin yerine, izole bir sunucudan izlenir. Tarayıcın, hesabın ve çerezlerin hedef siteye hiç gitmez;
        sayfa açılmaz, yalnızca yönlendirme zinciri okunur.
      </p>

      <div className="mt-3 flex flex-col gap-2 sm:flex-row">
        <label htmlFor="trace-url" className="sr-only">
          İzlenecek bağlantı
        </label>
        <input
          id="trace-url"
          data-testid="trace-input"
          value={url}
          onChange={(e) => setUrl(e.target.value)}
          placeholder="bit.ly/abc123 veya https://..."
          className="flex-1 rounded-xl border border-slate-300 bg-white/60 px-4 py-2.5 font-mono text-sm text-slate-800 outline-none placeholder:text-slate-500 focus:border-blue-500 focus:ring-2 focus:ring-blue-500/30"
        />
        <button
          data-testid="trace-button"
          onClick={trace}
          disabled={loading || url.trim() === ""}
          className="rounded-xl bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:opacity-60"
        >
          {loading ? "İzleniyor..." : "Nereye gidiyor?"}
        </button>
      </div>

      {found && url !== found && (
        <button
          type="button"
          data-testid="trace-from-message"
          onClick={() => setUrl(found)}
          className="mt-2 text-xs text-blue-700 underline-offset-2 hover:underline"
        >
          Mesajdaki bağlantıyı al: <span className="font-mono">{found}</span>
        </button>
      )}

      {error && (
        <p
          data-testid="trace-error"
          role="alert"
          className="mt-4 rounded-xl border border-red-500/40 bg-red-500/10 px-4 py-3 text-sm text-red-700"
        >
          {error}
        </p>
      )}

      {result && (
        <div data-testid="trace-result" className="mt-4 space-y-4">
          <ol data-testid="trace-hops" className="space-y-2">
            {result.hops.map((h, i) => (
              <li key={`${i}-${h.url}`} className="flex gap-3 rounded-xl border border-slate-900/10 bg-slate-900/5 p-3 text-sm">
                <span className="font-mono text-xs text-slate-600">{i + 1}</span>
                <span className="min-w-0 flex-1">
                  <span data-testid="trace-hop-host" className="block font-semibold text-slate-800">
                    {h.host}
                  </span>
                  <span className="block break-all font-mono text-xs text-slate-600">{h.url}</span>
                </span>
                <span data-testid="trace-hop-status" className={`font-mono text-xs ${statusClass(h.status)}`}>
                  {h.status === 0 ? "—" : h.status}
                </span>
              </li>
            ))}
          </ol>

          <div className="rounded-xl glass p-4">
            <p className="text-xs uppercase tracking-widest text-slate-600">Son durak</p>
            <p data-testid="trace-final-host" className="mt-1 text-lg font-bold text-slate-900">
              {result.finalHost}
            </p>
            <p data-testid="trace-final-url" className="break-all font-mono text-xs text-slate-600">
              {result.finalUrl}
            </p>
            {result.hostChanged && (
              <p
                data-testid="trace-host-changed"
                className="mt-3 rounded-lg border border-amber-500/40 bg-amber-500/10 px-3 py-2 text-sm text-amber-900"
              >
                Dikkat: verdiğin bağlantı başka bir alan adına yönlendiriyor. Gerçek adres{" "}
                <strong>{result.finalHost}</strong>.
              </p>
            )}
            <p data-testid="trace-message" className="mt-3 text-sm text-slate-700">
              {result.message}
            </p>
            <p className="mt-1 text-xs text-slate-600">Süre: {result.elapsedMs} ms</p>
          </div>
        </div>
      )}
    </section>
  );
}
