"use client";

import { useState } from "react";
import { fetchExplanation, sendFeedback, type Verdict } from "@/lib/insights";

const BUTTON =
  "rounded-xl border border-slate-600 px-4 py-2 text-sm text-slate-200 transition hover:border-blue-500 disabled:opacity-60";
const message = (e: unknown) => (e instanceof Error ? e.message : "Bir hata oluştu");

/** İsteğe bağlı yapay zekâ açıklaması. Puanı değiştirmez; yalnızca kullanıcı isterse metin sunucudan LLM'e gider. */
export function Explanation({ text }: { text: string }) {
  const [answer, setAnswer] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function explain() {
    setError("");
    setLoading(true);
    try {
      setAnswer(await fetchExplanation(text));
    } catch (e) {
      setError(message(e));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="rounded-xl glass p-4 print:hidden">
      {answer ? (
        <>
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Yapay zekâ açıklaması</h2>
          <p data-testid="explanation" className="mt-2 whitespace-pre-line text-sm text-slate-300">
            {answer}
          </p>
          <p className="mt-2 text-xs text-slate-400">Yapay zekâ yanılabilir. Puanı yalnızca kurallar belirler.</p>
        </>
      ) : (
        <>
          <button type="button" data-testid="explain-button" onClick={explain} disabled={loading} className={BUTTON}>
            {loading ? "Açıklama hazırlanıyor..." : "Neden riskli? Yapay zekâya açıklat"}
          </button>
          <p className="mt-2 text-xs text-slate-400">
            Mesaj, uzun sayılar ve e-posta adresleri gizlenerek dış bir yapay zekâ servisine (Groq) gönderilir.
          </p>
        </>
      )}
      {error && (
        <p data-testid="explain-error" role="alert" className="mt-2 text-sm text-red-300">
          {error}
        </p>
      )}
    </div>
  );
}

/** "Bu sonuç yanlış": kullanıcının doğru etiketi, veri kümesine aday olarak sunucuya yazılır. */
export function Feedback({ text }: { text: string }) {
  const [state, setState] = useState<"closed" | "asking" | "sending" | "sent">("closed");
  const [error, setError] = useState("");

  async function send(verdict: Verdict) {
    setError("");
    setState("sending");
    try {
      await sendFeedback(text, verdict);
      setState("sent");
    } catch (e) {
      setError(message(e));
      setState("asking");
    }
  }

  return (
    <div className="print:hidden">
      {state === "closed" && (
        <button type="button" data-testid="feedback-open" onClick={() => setState("asking")} className={BUTTON}>
          Bu sonuç yanlış
        </button>
      )}
      {(state === "asking" || state === "sending") && (
        <div className="rounded-xl glass p-4">
          <p className="text-sm text-slate-200">Sizce bu mesaj aslında ne?</p>
          <p className="mt-1 text-xs text-slate-400">
            Seçiminizle birlikte mesaj, uzun sayılar ve e-posta adresleri gizlenerek kaydedilir.
          </p>
          <div className="mt-3 flex flex-wrap gap-2">
            <button type="button" data-testid="feedback-scam" disabled={state === "sending"} onClick={() => send("DOLANDIRICILIK")} className={BUTTON}>
              Dolandırıcılık
            </button>
            <button type="button" data-testid="feedback-safe" disabled={state === "sending"} onClick={() => send("GUVENLI")} className={BUTTON}>
              Güvenli
            </button>
          </div>
        </div>
      )}
      {state === "sent" && (
        <p data-testid="feedback-thanks" role="status" className="text-sm text-emerald-300">
          Teşekkürler, bildiriminiz kaydedildi.
        </p>
      )}
      {error && (
        <p data-testid="feedback-error" role="alert" className="mt-2 text-sm text-red-300">
          {error}
        </p>
      )}
    </div>
  );
}
