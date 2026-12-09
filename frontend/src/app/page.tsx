"use client";

import { useState } from "react";

type Result = { score: number; level: "DUSUK" | "ORTA" | "YUKSEK"; reasons: string[] };

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

const LEVEL_LABEL = { DUSUK: "Düşük risk", ORTA: "Orta risk", YUKSEK: "Yüksek risk" } as const;
const LEVEL_COLOR = {
  DUSUK: "text-green-600",
  ORTA: "text-amber-600",
  YUKSEK: "text-red-600",
} as const;

export default function Home() {
  const [text, setText] = useState("");
  const [result, setResult] = useState<Result | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function analyze() {
    setError("");
    setResult(null);
    setLoading(true);
    try {
      const res = await fetch(`${API_URL}/analyze`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ text }),
      });
      const data = await res.json();
      if (!res.ok) setError(data.error ?? "Bir hata oluştu");
      else setResult(data);
    } catch {
      setError("Sunucuya ulaşılamadı");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="mx-auto flex w-full max-w-2xl flex-1 flex-col gap-6 px-6 py-16">
      <header>
        <h1 className="text-3xl font-semibold">GüvenliNet</h1>
        <p className="mt-2 text-zinc-600 dark:text-zinc-400">
          Şüpheli mesajı veya bağlantıyı yapıştır, risk puanını ve gerekçelerini gör.
        </p>
      </header>

      <textarea
        data-testid="message-input"
        value={text}
        onChange={(e) => setText(e.target.value)}
        rows={6}
        placeholder="Şüpheli mesajı buraya yapıştır..."
        className="w-full rounded-lg border border-zinc-300 bg-transparent p-3 dark:border-zinc-700"
      />

      <button
        data-testid="analyze-button"
        onClick={analyze}
        disabled={loading}
        className="rounded-full bg-black px-6 py-3 font-medium text-white disabled:opacity-50 dark:bg-white dark:text-black"
      >
        {loading ? "Analiz ediliyor..." : "Analiz et"}
      </button>

      {error && (
        <p data-testid="error" role="alert" className="text-red-600">
          {error}
        </p>
      )}

      {result && (
        <section data-testid="result" className="rounded-lg border border-zinc-300 p-4 dark:border-zinc-700">
          <p data-testid="level" className={`font-medium ${LEVEL_COLOR[result.level]}`}>
            {LEVEL_LABEL[result.level]}
          </p>
          <p data-testid="score" className={`text-5xl font-semibold ${LEVEL_COLOR[result.level]}`}>
            {result.score}/100
          </p>
          <ul data-testid="reasons" className="mt-3 list-disc pl-5">
            {result.reasons.map((r) => (
              <li key={r}>{r}</li>
            ))}
          </ul>
          <p className="mt-4 text-sm text-zinc-500">
            Risk puanı tek başına dolandırıcılık kanıtı değildir. Bu bir eğitim projesidir.
          </p>
        </section>
      )}
    </main>
  );
}
