import type { Metadata } from "next";
import accuracy from "@/data/accuracy.json";
import llm from "@/data/llm.json";
import { LEVELS, RULES } from "@/lib/rules";

export const metadata: Metadata = {
  title: "Nasıl çalışır · GüvenliNet",
  description: "Risk kuralları, puanlar ve seviyeler",
};

type Count = typeof accuracy.sonrasi;

const percent = (part: number, whole: number) => `%${Math.round((100 * part) / whole)}`;
const f1 = (c: Count) =>
  ((2 * c.yakalanan) / (2 * c.yakalanan + c.yanlisAlarm + c.kacan)).toFixed(2).replace(".", ",");

const MEASUREMENTS = [
  { label: "İlk kurallar", count: accuracy.oncesi },
  { label: "Bugünkü kurallar", count: accuracy.sonrasi },
];

const precision = (c: Count) => percent(c.yakalanan, c.yakalanan + c.yanlisAlarm);
const recall = (c: Count) => percent(c.yakalanan, c.yakalanan + c.kacan);

const COMPARISON = [
  { label: "Kurallar (GüvenliNet)", count: accuracy.sonrasi },
  { label: "Yapay zekâ, 1. koşu", count: llm.kosu1 },
  { label: "Yapay zekâ, 2. koşu", count: llm.kosu2 },
];

const TRADE_OFFS = [
  { topic: "Aynı mesaja aynı cevap", rules: "Her zaman", model: `İki koşuda ${llm.farkliCevap} mesajda cevap değişti` },
  { topic: "Gerekçe", rules: "Eşleşen kurallar tek tek görünür", model: "Bu ölçümde yalnızca karar istendi" },
  { topic: "Mesaj nereye gider", rules: "Kendi sunucumuzda kalır", model: "Dış bir servise gönderilir" },
  { topic: "Bağımlılık", rules: "Yok", model: "Anahtar, kullanım sınırı ve dış servis" },
];

const LIMITS = [
  "Kurallarda olmayan sözcüklerle yazılmış bir dolandırıcılık mesajı düşük puan alabilir.",
  "Yakınınızı taklit eden mesajlar (\"yeni numaram bu, biraz para gönderebilir misin?\") gözden kaçabilir.",
  "Düşük puan \"güvenli\" demek değildir; yalnızca bilinen işaretlerin bulunmadığını söyler.",
  "Ölçümdeki mesajlar kurgudur ve kuralları bilen biri yazmıştır; gerçek başarı daha düşük olabilir.",
];

export default function HowItWorksPage() {
  const now = accuracy.sonrasi;
  const scams = now.yakalanan + now.kacan;
  const safe = now.yanlisAlarm + now.dogruGecen;

  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-5xl px-5 py-8 sm:py-12">
        <header>
          <h1 className="text-xl font-bold tracking-tight">Nasıl çalışır</h1>
          <p className="mt-1 max-w-2xl text-sm text-slate-600">
            GüvenliNet yapay zekâ ile tahmin yürütmez. Metni sabit kurallarla tarar, eşleşen her kuralın puanını toplar
            (en fazla 100). Aynı metin her zaman aynı sonucu verir. Büyük/küçük harf ve Türkçe karakterler fark etmez.
          </p>
        </header>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Risk seviyeleri</h2>
          <ul data-testid="levels" className="mt-3 grid gap-3 sm:grid-cols-3">
            {LEVELS.map((l) => (
              <li
                key={l.id}
                data-testid="level-card"
                className="rounded-2xl glass p-4"
              >
                <p className={`font-semibold ${l.color}`}>{l.label}</p>
                <p className="mt-1 font-mono text-sm text-slate-600">{l.range} puan</p>
              </li>
            ))}
          </ul>
        </section>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Kurallar</h2>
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
                      className="rounded border border-slate-900/10 bg-slate-900/5 px-1.5 py-0.5 font-mono text-[10px] text-slate-600"
                    >
                      {r.id}
                    </span>
                    <span className="font-medium text-slate-800">{r.title}</span>
                  </span>
                  <span data-testid="rule-points" className="font-mono text-sm text-slate-600">
                    +{r.points}
                  </span>
                </div>
                <p className="mt-2 text-sm text-slate-600">{r.detail}</p>
                <div className="mt-3 h-1.5 overflow-hidden rounded-full bg-slate-900/5">
                  <div
                    className="h-full rounded-full bg-gradient-to-r from-blue-500 to-blue-300"
                    style={{ width: `${(r.points / 35) * 100}%` }}
                  />
                </div>
              </li>
            ))}
          </ul>
          <p className="mt-4 text-xs text-slate-600">
            Tek bir kural en fazla 35 puan verir; bu yüzden tek işaret tek başına &quot;Yüksek risk&quot; üretmez.
          </p>
          <div data-testid="link-rule" className="mt-4 rounded-2xl glass p-4">
            <p className="font-medium text-slate-800">R12 · Bağlantı şüpheli bir hedefe yönlendiriyor (+30)</p>
            <p className="mt-2 text-sm text-slate-600">
              İsteğe bağlıdır: &quot;Bağlantıların hedefini de kontrol et&quot; düğmesine basarsan bağlantılar sunucuda izlenir.
              Alan adı değişiyor ve yeni hedef riskli uzantılı ya da marka taklidiyse puan eklenir.
            </p>
          </div>
        </section>

        <section data-testid="accuracy" className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Ne kadar doğru?</h2>
          <p className="mt-3 max-w-2xl text-sm text-slate-600">
            Kurallar, iyileştirme sırasında bakılmayan {scams + safe} mesajla sınandı. Orta veya yüksek puan
            &quot;uyarı&quot; sayıldı.
          </p>
          <ul className="mt-3 grid gap-3 sm:grid-cols-3">
            <li className="rounded-2xl glass p-4">
              <p data-testid="caught" className="text-2xl font-bold">{now.yakalanan} / {scams}</p>
              <p className="mt-1 text-sm text-slate-600">dolandırıcılık mesajı yakalandı</p>
            </li>
            <li className="rounded-2xl glass p-4">
              <p data-testid="missed" className="text-2xl font-bold">{now.kacan} / {scams}</p>
              <p className="mt-1 text-sm text-slate-600">dolandırıcılık mesajı kaçtı</p>
            </li>
            <li className="rounded-2xl glass p-4">
              <p data-testid="false-alarm" className="text-2xl font-bold">{now.yanlisAlarm} / {safe}</p>
              <p className="mt-1 text-sm text-slate-600">güvenli mesaja yanlış alarm verildi</p>
            </li>
          </ul>
          <div className="mt-3 overflow-x-auto rounded-2xl glass p-4">
            <table className="w-full text-left text-sm">
              <thead className="text-slate-600">
                <tr>
                  <th className="py-1 font-medium">Sürüm</th>
                  <th className="py-1 font-medium">Kesinlik</th>
                  <th className="py-1 font-medium">Duyarlılık</th>
                  <th className="py-1 font-medium">F1</th>
                </tr>
              </thead>
              <tbody className="text-slate-800">
                {MEASUREMENTS.map(({ label, count }) => (
                  <tr key={label} data-testid="measurement">
                    <td className="py-1">{label}</td>
                    <td className="py-1 font-mono">{precision(count)}</td>
                    <td className="py-1 font-mono">{recall(count)}</td>
                    <td className="py-1 font-mono">{f1(count)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <p className="mt-2 text-xs text-slate-600">
              Kesinlik: uyarılanların kaçı gerçekten dolandırıcılıktı. Duyarlılık: dolandırıcılıkların kaçı yakalandı.
              F1 ikisinin ortak ölçüsüdür (1 en iyi).
            </p>
          </div>
          <div data-testid="comparison">
            <h3 className="mt-5 font-medium text-slate-800">Yapay zekâ aynı mesajlarda ne yaptı?</h3>
            <p className="mt-2 max-w-2xl text-sm text-slate-600">
              Aynı {scams + safe} mesaj, kurallar gösterilmeden bir dil modeline ({llm.model}) iki kez soruldu. Model
              bu ölçümde kurallardan belirgin biçimde daha başarılıydı.
            </p>
            <div className="mt-3 overflow-x-auto rounded-2xl glass p-4">
              <table className="w-full text-left text-sm">
                <thead className="text-slate-600">
                  <tr>
                    <th className="py-1 font-medium">Yöntem</th>
                    <th className="py-1 font-medium">Kaçan</th>
                    <th className="py-1 font-medium">Yanlış alarm</th>
                    <th className="py-1 font-medium">F1</th>
                  </tr>
                </thead>
                <tbody className="text-slate-800">
                  {COMPARISON.map(({ label, count }) => (
                    <tr key={label} data-testid="method">
                      <td className="py-1">{label}</td>
                      <td className="py-1 font-mono">{count.kacan}</td>
                      <td className="py-1 font-mono">{count.yanlisAlarm}</td>
                      <td className="py-1 font-mono">{f1(count)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="mt-3 overflow-x-auto rounded-2xl glass p-4">
              <table className="w-full text-left text-sm">
                <thead className="text-slate-600">
                  <tr>
                    <th className="py-1 pr-3 font-medium">Neden yine de kurallar?</th>
                    <th className="py-1 pr-3 font-medium">Kurallar</th>
                    <th className="py-1 font-medium">Yapay zekâ</th>
                  </tr>
                </thead>
                <tbody className="text-slate-800">
                  {TRADE_OFFS.map((row) => (
                    <tr key={row.topic} className="align-top">
                      <td className="py-1 pr-3 text-slate-600">{row.topic}</td>
                      <td className="py-1 pr-3">{row.rules}</td>
                      <td className="py-1">{row.model}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <p className="mt-2 text-xs text-slate-600">
              Ölçüm tarihi {llm.tarih}. Kurgu mesajları bir yapay zekâ yardımcısı yazdığı için başka bir model onları
              gerçek hayattaki mesajlardan daha kolay tanımış olabilir.
            </p>
          </div>
          <h3 className="mt-5 font-medium text-slate-800">Sınırlar</h3>
          <ul data-testid="limits" className="mt-2 list-disc space-y-1 pl-5 text-sm text-slate-600">
            {LIMITS.map((limit) => (
              <li key={limit}>{limit}</li>
            ))}
          </ul>
        </section>
      </main>
    </div>
  );
}
