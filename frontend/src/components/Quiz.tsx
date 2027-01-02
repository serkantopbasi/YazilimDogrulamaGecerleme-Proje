"use client";

import { useState } from "react";
import QUIZ from "@/data/quiz.json";
import { RULES } from "@/lib/rules";

type Level = keyof typeof QUIZ;

const LEVELS: { id: Level; title: string; detail: string }[] = [
  { id: "kolay", title: "Kolay", detail: "Tuzağı belli mesajlar ve günlük yazışmalar." },
  { id: "orta", title: "Orta", detail: "Kurum taklitleri ve ilk bakışta şüpheli duran olağan mesajlar." },
  { id: "zor", title: "Zor", detail: "Tanıdık taklitleri ve kuralların da yanıldığı örnekler." },
];

function verdict(correct: number, total: number) {
  if (correct >= total * 0.85) return "Çok iyi: tuzakları güvenle ayırt ediyorsun.";
  if (correct >= total * 0.6) return "İyi: yine de bazı tuzaklar seni yakalayabilir.";
  return "Dikkatli ol: Rehber sayfasına göz atmanı öneririz.";
}

/** "Test et" yarışması. Sorulardaki kural kimlikleri backend testiyle (QuizDataTest) doğrulanır. */
export function Quiz() {
  const [level, setLevel] = useState<Level | null>(null);
  const [index, setIndex] = useState(0);
  const [answer, setAnswer] = useState<boolean | null>(null);
  const [correct, setCorrect] = useState(0);

  function start(next: Level | null) {
    setLevel(next);
    setIndex(0);
    setCorrect(0);
    setAnswer(null);
  }

  if (level === null) {
    return (
      <div data-testid="quiz-levels" className="mt-6 grid gap-4 sm:grid-cols-3">
        {LEVELS.map((l) => (
          <button
            key={l.id}
            type="button"
            data-testid={`quiz-level-${l.id}`}
            onClick={() => start(l.id)}
            className="glass lift flex flex-col items-start rounded-2xl p-6 text-left"
          >
            <span className="block text-lg font-bold">{l.title}</span>
            <span className="mt-2 block text-sm text-slate-600">{l.detail}</span>
            <span className="mt-4 block text-sm font-semibold text-blue-700">{QUIZ[l.id].length} soru →</span>
          </button>
        ))}
      </div>
    );
  }

  const questions = QUIZ[level];
  const title = LEVELS.find((l) => l.id === level)!.title;

  if (index >= questions.length) {
    return (
      <section data-testid="quiz-finished" className="mt-6 rounded-2xl glass p-6 text-center">
        <p className="text-sm text-slate-600">{title} seviye bitti</p>
        <p data-testid="quiz-score" className="mt-2 text-3xl font-bold">
          {correct}/{questions.length}
        </p>
        <p data-testid="quiz-verdict" className="mt-2 text-sm text-slate-600">{verdict(correct, questions.length)}</p>
        <div className="mt-5 flex flex-wrap justify-center gap-3">
          <button
            type="button"
            data-testid="quiz-restart"
            onClick={() => start(level)}
            className="rounded-xl bg-blue-600 px-5 py-2 text-sm font-semibold text-white transition hover:bg-blue-700"
          >
            Baştan başla
          </button>
          <button
            type="button"
            data-testid="quiz-change-level"
            onClick={() => start(null)}
            className="rounded-xl border border-slate-300 px-5 py-2 text-sm font-semibold text-slate-700 transition hover:bg-white/80"
          >
            Başka seviye seç
          </button>
        </div>
      </section>
    );
  }

  const q = questions[index];
  const matched = RULES.filter((r) => q.rules.includes(r.id));
  const score = Math.min(100, matched.reduce((sum, r) => sum + r.points, 0));

  function choose(scam: boolean) {
    setAnswer(scam);
    if (scam === q.scam) setCorrect((c) => c + 1);
  }

  return (
    <section className="mt-6 rounded-2xl glass p-5">
      <p data-testid="quiz-progress" className="text-xs uppercase tracking-widest text-slate-600">
        {title} · Soru {index + 1}/{questions.length}
      </p>
      <p data-testid="quiz-message" className="mt-3 rounded-xl bg-slate-900/5 px-4 py-3 font-mono text-sm break-words">
        {q.text}
      </p>

      <div className="mt-4 grid gap-3 sm:grid-cols-2">
        <button
          type="button"
          data-testid="quiz-scam"
          disabled={answer !== null}
          onClick={() => choose(true)}
          className="rounded-xl border border-red-500/40 px-4 py-3 text-sm text-red-700 transition hover:bg-red-500/10 disabled:opacity-40"
        >
          Dolandırıcılık
        </button>
        <button
          type="button"
          data-testid="quiz-safe"
          disabled={answer !== null}
          onClick={() => choose(false)}
          className="rounded-xl border border-emerald-500/40 px-4 py-3 text-sm text-emerald-800 transition hover:bg-emerald-500/10 disabled:opacity-40"
        >
          Güvenli
        </button>
      </div>

      {answer !== null && (
        <div data-testid="quiz-feedback" role="status" className="mt-4 border-t border-slate-900/10 pt-4">
          <p className={`font-semibold ${answer === q.scam ? "text-emerald-700" : "text-red-700"}`}>
            {answer === q.scam ? "Doğru!" : "Yanlış."} Bu mesaj {q.scam ? "dolandırıcılık" : "güvenli"}.
          </p>
          <p className="mt-2 text-sm text-slate-600">{q.explanation}</p>
          <p data-testid="quiz-rules" className="mt-2 text-xs text-slate-600">
            GüvenliNet puanı: {score}/100
            {matched.length > 0 && ` · ${matched.map((r) => `${r.id} ${r.title}`).join(", ")}`}
          </p>
          {q.scam !== score >= 30 && (
            <p data-testid="quiz-limit" className="mt-2 text-xs font-medium text-amber-800">
              Bu soruda kurallar yanılıyor: {q.scam ? "bu tuzağı yakalayamıyor." : "güvenli mesaja uyarı veriyor."}
            </p>
          )}
          <button
            type="button"
            data-testid="quiz-next"
            onClick={() => {
              setIndex(index + 1);
              setAnswer(null);
            }}
            className="mt-4 rounded-xl bg-blue-600 px-5 py-2 text-sm font-semibold text-white transition hover:bg-blue-700"
          >
            {index + 1 === questions.length ? "Sonucu gör" : "Sonraki soru"}
          </button>
        </div>
      )}
    </section>
  );
}
