import type { Metadata } from "next";
import { LEVELS, RULES } from "@/lib/rules";

export const metadata: Metadata = {
  title: "Nasıl çalışır · GüvenliNet",
  description: "Risk kuralları, puanlar ve seviyeler",
};

export default function HowItWorksPage() {
  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-5xl px-5 py-8 sm:py-12">
        <header>
          <h1 className="text-xl font-bold tracking-tight">Nasıl çalışır</h1>
          <p className="mt-1 max-w-2xl text-sm text-slate-400">
            GüvenliNet yapay zekâ ile tahmin yürütmez. Metni sabit kurallarla tarar, eşleşen her kuralın puanını toplar
            (en fazla 100). Aynı metin her zaman aynı sonucu verir. Büyük/küçük harf ve Türkçe karakterler fark etmez.
          </p>
        </header>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Risk seviyeleri</h2>
          <ul data-testid="levels" className="mt-3 grid gap-3 sm:grid-cols-3">
            {LEVELS.map((l) => (
              <li
                key={l.id}
                data-testid="level-card"
                className="rounded-2xl glass p-4"
              >
                <p className={`font-semibold ${l.color}`}>{l.label}</p>
                <p className="mt-1 font-mono text-sm text-slate-400">{l.range} puan</p>
              </li>
            ))}
          </ul>
        </section>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Kurallar</h2>
          <ul data-testid="rules" className="mt-3 grid gap-3 md:grid-cols-2">
            {RULES.map((r) => (
              <li
                key={r.id}
                data-testid="rule-card"
                className="rounded-2xl glass p-4"
              >
                <div className="flex items-center justify-between gap-3">
                  <span className="flex items-center gap-2">
                    <span
                      data-testid="rule-id"
                      className="rounded border border-white/10 bg-white/5 px-1.5 py-0.5 font-mono text-[10px] text-slate-400"
                    >
                      {r.id}
                    </span>
                    <span className="font-medium text-slate-200">{r.title}</span>
                  </span>
                  <span data-testid="rule-points" className="font-mono text-sm text-slate-400">
                    +{r.points}
                  </span>
                </div>
                <p className="mt-2 text-sm text-slate-400">{r.detail}</p>
                <div className="mt-3 h-1.5 overflow-hidden rounded-full bg-white/5">
                  <div
                    className="h-full rounded-full bg-gradient-to-r from-blue-500 to-blue-300"
                    style={{ width: `${(r.points / 35) * 100}%` }}
                  />
                </div>
              </li>
            ))}
          </ul>
          <p className="mt-4 text-xs text-slate-400">
            Tek bir kural en fazla 35 puan verir; bu yüzden tek işaret tek başına &quot;Yüksek risk&quot; üretmez.
          </p>
          <div data-testid="link-rule" className="mt-4 rounded-2xl glass p-4">
            <p className="font-medium text-slate-200">R12 · Bağlantı şüpheli bir hedefe yönlendiriyor (+30)</p>
            <p className="mt-2 text-sm text-slate-400">
              İsteğe bağlıdır: &quot;Bağlantıların hedefini de kontrol et&quot; düğmesine basarsan bağlantılar sunucuda izlenir.
              Alan adı değişiyor ve yeni hedef riskli uzantılı ya da marka taklidiyse puan eklenir.
            </p>
          </div>
        </section>
      </main>
    </div>
  );
}
