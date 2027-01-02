import type { Metadata } from "next";
import Link from "next/link";
import { RiskGauge } from "@/components/RiskGauge";
import { StatCard } from "@/components/StatCard";
import { RISK_INFO } from "@/lib/risk";
import { RULES } from "@/lib/rules";

export const metadata: Metadata = {
  title: "GüvenliNet · Dolandırıcılık mesajı analizi",
  description: "Şüpheli mesaj veya bağlantıyı yapıştır, risk puanını ve gerekçelerini anında gör.",
};

const STEPS = [
  { id: "yapistir", title: "Yapıştır", detail: "Şüpheli SMS, e-posta ya da mesajı veya bağlantıyı analiz kutusuna yapıştır." },
  { id: "analiz", title: "Analiz et", detail: "Metin 15 kuralla taranır. Eşleşen her kural puanına katkı yapar." },
  { id: "oku", title: "Sonucu oku", detail: "0-100 risk puanını, hangi işaretlerin yakalandığını ve ne yapman gerektiğini gör." },
] as const;

const ICONS: Record<string, string> = {
  aciklanabilir: "M4 6h16M4 12h10M4 18h7M17 15l2 2 3-4",
  tutarli: "M4 12a8 8 0 0 1 14-5.3M20 12a8 8 0 0 1-14 5.3M18 3v4h-4M6 21v-4h4",
  baglanti: "M10 14a4 4 0 0 0 6 .4l3-3a4 4 0 0 0-5.7-5.7l-1.5 1.5M14 10a4 4 0 0 0-6-.4l-3 3a4 4 0 0 0 5.7 5.7l1.5-1.5",
  gizlilik: "M7 11V8a5 5 0 0 1 10 0v3M6 11h12v9H6z",
  gecmis: "M5 20V11M12 20V4M19 20v-6",
  test: "M12 3l7 3v5c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6zM9 12l2 2 4-4",
};

const FEATURES = [
  { id: "aciklanabilir", title: "Açıklanabilir sonuç", detail: "Her puan, tek tek listelenen kurallardan gelir. \"Neden riskli?\" sorusunun cevabı ekranda." },
  { id: "tutarli", title: "Tutarlı karar", detail: "Yapay zekâ tahmini yok. Aynı metin her seferinde aynı puanı alır, büyük/küçük harf ve Türkçe karakterler fark etmez." },
  { id: "baglanti", title: "Gizlenen bağlantıları yakalar", detail: "Kısaltılmış, riskli uzantılı ve marka taklidi alan adlarını, https:// yazılmamış olsa bile tanır." },
  { id: "gizlilik", title: "Mesajın tamamı saklanmaz", detail: "Geçmişini yalnızca sen görürsün ve mesajın ilk 80 karakteri tutulur. İstediğin an tek tuşla silebilirsin." },
  { id: "gecmis", title: "Geçmiş ve istatistik", detail: "Yaptığın analizleri, ortalama puanı ve risk dağılımını Geçmiş sayfasında izle." },
  { id: "test", title: "Baştan sona test edilir", detail: "Birim, entegrasyon, tarayıcı (E2E) ve yapay zekâ ajanı testleri her değişiklikte otomatik çalışır." },
] as const;

export default function LandingPage() {
  const info = RISK_INFO.YUKSEK;
  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-6xl px-5 py-12 sm:py-20">
        {/* Hero */}
        <section className="grid items-center gap-12 lg:grid-cols-[1.15fr_0.85fr]">
          <div>
            <span
              data-testid="hero-badge"
              className="glass inline-block rounded-full px-4 py-1.5 text-xs font-medium text-blue-700"
            >
              Kural tabanlı analiz · Eğitim projesi
            </span>
            <h1 className="mt-6 text-4xl font-bold leading-[1.08] tracking-tight text-balance sm:text-6xl">
              Dolandırıcılık mesajlarını{" "}
              <span className="bg-gradient-to-r from-blue-700 to-indigo-600 bg-clip-text text-transparent">
                saniyeler içinde tanı
              </span>
            </h1>
            <p className="mt-6 max-w-xl text-lg leading-relaxed text-slate-600">
              Şüpheli bir SMS, e-posta ya da bağlantıyı yapıştır. GüvenliNet risk puanını ve bu puanın
              gerekçelerini gösterir; tıklamadan, bilgi paylaşmadan önce karar vermene yardım eder.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link
                href="/analiz"
                data-testid="hero-cta"
                className="rounded-xl bg-blue-600 px-6 py-3 font-semibold text-white shadow-lg shadow-blue-600/25 transition hover:bg-blue-700"
              >
                Hemen analiz et
              </Link>
              <Link
                href="/nasil-calisir"
                data-testid="hero-secondary"
                className="glass rounded-xl px-6 py-3 font-semibold text-slate-800 transition hover:bg-white/80"
              >
                Nasıl çalışır?
              </Link>
            </div>
          </div>

          {/* Örnek sonuç önizlemesi (statik) */}
          <div data-testid="hero-preview" className="glass rounded-3xl p-7" aria-label="Örnek analiz sonucu">
            <p className="text-[11px] font-semibold uppercase tracking-widest text-slate-600">Örnek sonuç</p>
            <p className="mt-3 rounded-xl bg-white/60 p-3 font-mono text-xs text-slate-700">
              &quot;Tebrikler! 50.000 TL kazandınız. Hemen bağlantıya tıklayın ve banka bilgilerinizi girin.&quot;
            </p>
            <div className="relative mx-auto mt-4 w-full max-w-[14rem]">
              <RiskGauge score={80} color={info.color} />
              <p className={`absolute inset-x-0 bottom-0 text-center text-3xl font-bold tabular-nums ${info.text}`}>80/100</p>
            </div>
            <ul className="mt-4 space-y-2 text-sm">
              {[
                ["R1", "Ödül kazandığınız iddiası", "+30"],
                ["R2", "Banka veya kart bilgisi isteme", "+35"],
                ["R3", "Acele ettirme", "+15"],
              ].map(([id, reason, pts]) => (
                <li key={id} className="flex items-center justify-between gap-3">
                  <span className="flex items-center gap-2">
                    <span className="rounded border border-slate-900/10 bg-slate-900/5 px-1.5 py-0.5 font-mono text-[10px] text-slate-600">{id}</span>
                    {reason}
                  </span>
                  <span className={`font-mono text-xs ${info.text}`}>{pts}</span>
                </li>
              ))}
            </ul>
          </div>
        </section>

        {/* Rakamlarla */}
        <section className="mt-20 grid gap-4 sm:grid-cols-3">
          <StatCard label="Aktif kural" value={RULES.length} hint="Her biri ayrı testlerle doğrulanır" />
          <StatCard label="Risk seviyesi" value="3" hint="Düşük, orta ve yüksek" />
          <StatCard label="Saklanan metin" value="80 karakter" hint="Tam mesaj hiçbir zaman saklanmaz" />
        </section>

        {/* Nasıl kullanılır */}
        <section className="mt-24">
          <h2 className="text-2xl font-bold tracking-tight sm:text-3xl">Üç adımda</h2>
          <ol className="mt-8 grid gap-4 md:grid-cols-3">
            {STEPS.map((s, i) => (
              <li key={s.id} data-testid="step-card" className="glass lift rounded-3xl p-7">
                <span className="flex h-10 w-10 items-center justify-center rounded-2xl bg-gradient-to-br from-blue-600 to-indigo-600 font-mono text-sm font-semibold text-white shadow-lg shadow-blue-600/25">
                  {i + 1}
                </span>
                <h3 data-testid="step-title" className="mt-4 text-lg font-semibold">{s.title}</h3>
                <p className="mt-1 text-sm text-slate-600">{s.detail}</p>
              </li>
            ))}
          </ol>
        </section>

        {/* Özellikler */}
        <section className="mt-24">
          <h2 className="text-2xl font-bold tracking-tight sm:text-3xl">Neden GüvenliNet</h2>
          <ul className="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {FEATURES.map((f) => (
              <li key={f.id} data-testid="feature-card" className="glass lift rounded-3xl p-7">
                <span aria-hidden className="mb-5 flex h-11 w-11 items-center justify-center rounded-2xl bg-blue-600/10 text-blue-700">
                  <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                    <path d={ICONS[f.id]} />
                  </svg>
                </span>
                <h3 className="font-semibold text-slate-900">{f.title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-slate-600">{f.detail}</p>
              </li>
            ))}
          </ul>
        </section>

        {/* Tanıdığı dolandırıcılık türleri */}
        <section className="mt-24">
          <h2 className="text-2xl font-bold tracking-tight sm:text-3xl">Tanıdığı işaretler</h2>
          <ul data-testid="landing-rules" className="mt-8 flex flex-wrap gap-2.5">
            {RULES.map((r) => (
              <li key={r.id} className="glass rounded-full px-3.5 py-1.5 text-sm text-slate-700">
                {r.title}
              </li>
            ))}
          </ul>
        </section>

        {/* Kapanış çağrısı */}
        <section className="mt-24 rounded-3xl bg-gradient-to-br from-blue-700 to-indigo-700 px-8 py-14 text-center text-white shadow-2xl shadow-blue-900/25">
          <h2 className="text-3xl font-bold tracking-tight">Şüpheli bir mesaj mı aldın?</h2>
          <p className="mx-auto mt-3 max-w-lg text-sm text-blue-100">
            Tıklamadan önce kontrol et. Sonuç kesin bir karar değil, dikkatini çekmesi gereken işaretlerin özetidir.
          </p>
          <Link
            href="/analiz"
            data-testid="bottom-cta"
            className="mt-8 inline-block rounded-xl bg-white px-6 py-3 font-semibold text-blue-700 shadow-lg transition hover:bg-blue-50"
          >
            Analiz sayfasına git
          </Link>
        </section>
      </main>
    </div>
  );
}
