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
  { id: "analiz", title: "Analiz et", detail: "Metin 11 kuralla taranır. Eşleşen her kural puanına katkı yapar." },
  { id: "oku", title: "Sonucu oku", detail: "0-100 risk puanını, hangi işaretlerin yakalandığını ve ne yapman gerektiğini gör." },
] as const;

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
      <main className="mx-auto w-full max-w-6xl px-5 py-8 sm:py-12">
        {/* Hero */}
        <section className="grid items-center gap-10 lg:grid-cols-[1.1fr_0.9fr]">
          <div>
            <span
              data-testid="hero-badge"
              className="glass inline-block rounded-full px-3 py-1 text-xs text-blue-300"
            >
              Kural tabanlı analiz · Eğitim projesi
            </span>
            <h1 className="mt-5 text-4xl font-bold leading-tight tracking-tight sm:text-5xl">
              Dolandırıcılık mesajlarını saniyeler içinde tanı
            </h1>
            <p className="mt-4 max-w-xl text-base text-slate-400">
              Şüpheli bir SMS, e-posta ya da bağlantıyı yapıştır. GüvenliNet risk puanını ve bu puanın
              gerekçelerini gösterir; tıklamadan, bilgi paylaşmadan önce karar vermene yardım eder.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link
                href="/analiz"
                data-testid="hero-cta"
                className="rounded-xl bg-blue-500 px-6 py-3 font-semibold text-slate-950 shadow-lg shadow-blue-600/25 transition hover:bg-blue-400"
              >
                Hemen analiz et
              </Link>
              <Link
                href="/nasil-calisir"
                data-testid="hero-secondary"
                className="glass rounded-xl px-6 py-3 font-semibold text-slate-200 transition hover:bg-white/10"
              >
                Nasıl çalışır?
              </Link>
            </div>
          </div>

          {/* Örnek sonuç önizlemesi (statik) */}
          <div data-testid="hero-preview" className="glass rounded-2xl p-6" aria-label="Örnek analiz sonucu">
            <p className="text-[11px] font-semibold uppercase tracking-widest text-slate-400">Örnek sonuç</p>
            <p className="mt-3 rounded-xl bg-black/30 p-3 font-mono text-xs text-slate-300">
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
                    <span className="rounded border border-white/10 bg-white/5 px-1.5 py-0.5 font-mono text-[10px] text-slate-400">{id}</span>
                    {reason}
                  </span>
                  <span className={`font-mono text-xs ${info.text}`}>{pts}</span>
                </li>
              ))}
            </ul>
          </div>
        </section>

        {/* Rakamlarla */}
        <section className="mt-14 grid gap-4 sm:grid-cols-3">
          <StatCard label="Aktif kural" value={RULES.length} hint="Her biri ayrı testlerle doğrulanır" />
          <StatCard label="Risk seviyesi" value="3" hint="Düşük, orta ve yüksek" />
          <StatCard label="Saklanan metin" value="80 karakter" hint="Tam mesaj hiçbir zaman saklanmaz" />
        </section>

        {/* Nasıl kullanılır */}
        <section className="mt-16">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Üç adımda</h2>
          <ol className="mt-4 grid gap-4 md:grid-cols-3">
            {STEPS.map((s, i) => (
              <li key={s.id} data-testid="step-card" className="glass rounded-2xl p-5">
                <span className="flex h-9 w-9 items-center justify-center rounded-full border border-blue-500/50 bg-blue-500/20 font-mono text-sm text-blue-200 shadow-[0_0_18px_-2px_var(--color-blue-500)]">
                  {i + 1}
                </span>
                <h3 data-testid="step-title" className="mt-4 text-lg font-semibold">{s.title}</h3>
                <p className="mt-1 text-sm text-slate-400">{s.detail}</p>
              </li>
            ))}
          </ol>
        </section>

        {/* Özellikler */}
        <section className="mt-16">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Neden GüvenliNet</h2>
          <ul className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {FEATURES.map((f) => (
              <li key={f.id} data-testid="feature-card" className="glass rounded-2xl p-5">
                <h3 className="font-semibold text-slate-100">{f.title}</h3>
                <p className="mt-1.5 text-sm text-slate-400">{f.detail}</p>
              </li>
            ))}
          </ul>
        </section>

        {/* Tanıdığı dolandırıcılık türleri */}
        <section className="mt-16">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-400">Tanıdığı işaretler</h2>
          <ul data-testid="landing-rules" className="mt-4 flex flex-wrap gap-2">
            {RULES.map((r) => (
              <li key={r.id} className="glass rounded-full px-3.5 py-1.5 text-sm text-slate-300">
                {r.title}
              </li>
            ))}
          </ul>
        </section>

        {/* Kapanış çağrısı */}
        <section className="glass mt-16 rounded-2xl p-8 text-center">
          <h2 className="text-2xl font-bold tracking-tight">Şüpheli bir mesaj mı aldın?</h2>
          <p className="mx-auto mt-2 max-w-lg text-sm text-slate-400">
            Tıklamadan önce kontrol et. Sonuç kesin bir karar değil, dikkatini çekmesi gereken işaretlerin özetidir.
          </p>
          <Link
            href="/analiz"
            data-testid="bottom-cta"
            className="mt-6 inline-block rounded-xl bg-blue-500 px-6 py-3 font-semibold text-slate-950 shadow-lg shadow-blue-600/25 transition hover:bg-blue-400"
          >
            Analiz sayfasına git
          </Link>
        </section>
      </main>
    </div>
  );
}
