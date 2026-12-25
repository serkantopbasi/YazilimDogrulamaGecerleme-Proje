"use client";

import { useState } from "react";
import QUESTIONS from "@/data/quiz.json";
import { RULES } from "@/lib/rules";

/** "Test et" yarışması. Sorulardaki kural kimlikleri backend testiyle (QuizDataTest) doğrulanır. */
export function Quiz() {
  const [index, setIndex] = useState(0);
  const [answer, setAnswer] = useState<boolean | null>(null);
  const [correct, setCorrect] = useState(0);

  if (index >= QUESTIONS.length) {
    return (
      <section data-testid="quiz-finished" className="mt-6 rounded-2xl glass p-6 text-center">
        <p className="text-sm text-slate-400">Test bitti</p>
        <p data-testid="quiz-score" className="mt-2 text-3xl font-bold">
          {correct}/{QUESTIONS.length}
        </p>
        <button
          type="button"
          data-testid="quiz-restart"
          onClick={() => {
            setIndex(0);
            setCorrect(0);
            setAnswer(null);
          }}
          className="mt-5 rounded-xl bg-blue-500 px-5 py-2 text-sm font-semibold text-slate-950 transition hover:bg-blue-400"
        >
          Baştan başla
        </button>
      </section>
    );
  }

  const q = QUESTIONS[index];
  const matched = RULES.filter((r) => q.rules.includes(r.id));
  const score = Math.min(100, matched.reduce((sum, r) => sum + r.points, 0));

  function choose(scam: boolean) {
    setAnswer(scam);
    if (scam === q.scam) setCorrect((c) => c + 1);
  }

  return (
    <section className="mt-6 rounded-2xl glass p-5">
      <p data-testid="quiz-progress" className="text-xs uppercase tracking-widest text-slate-400">
        Soru {index + 1}/{QUESTIONS.length}
      </p>
      <p data-testid="quiz-message" className="mt-3 rounded-xl bg-white/5 px-4 py-3 font-mono text-sm break-words">
        {q.text}
      </p>

      <div className="mt-4 grid gap-3 sm:grid-cols-2">
        <button
          type="button"
          data-testid="quiz-scam"
          disabled={answer !== null}
          onClick={() => choose(true)}
          className="rounded-xl border border-red-500/40 px-4 py-3 text-sm text-red-300 transition hover:bg-red-500/10 disabled:opacity-40"
        >
          Dolandırıcılık
        </button>
        <button
          type="button"
          data-testid="quiz-safe"
          disabled={answer !== null}
          onClick={() => choose(false)}
          className="rounded-xl border border-emerald-500/40 px-4 py-3 text-sm text-emerald-300 transition hover:bg-emerald-500/10 disabled:opacity-40"
        >
          Güvenli
        </button>
      </div>

      {answer !== null && (
        <div data-testid="quiz-feedback" role="status" className="mt-4 border-t border-white/10 pt-4">
          <p className={`font-semibold ${answer === q.scam ? "text-emerald-400" : "text-red-400"}`}>
            {answer === q.scam ? "Doğru!" : "Yanlış."} Bu mesaj {q.scam ? "dolandırıcılık" : "güvenli"}.
          </p>
          <p className="mt-2 text-sm text-slate-400">{q.explanation}</p>
          <p data-testid="quiz-rules" className="mt-2 text-xs text-slate-400">
            GüvenliNet puanı: {score}/100
            {matched.length > 0 && ` · ${matched.map((r) => `${r.id} ${r.title}`).join(", ")}`}
          </p>
          <button
            type="button"
            data-testid="quiz-next"
            onClick={() => {
              setIndex(index + 1);
              setAnswer(null);
            }}
            className="mt-4 rounded-xl bg-blue-500 px-5 py-2 text-sm font-semibold text-slate-950 transition hover:bg-blue-400"
          >
            {index + 1 === QUESTIONS.length ? "Sonucu gör" : "Sonraki soru"}
          </button>
        </div>
      )}
    </section>
  );
}
