import type { Metadata } from "next";
import Link from "next/link";

export const metadata: Metadata = {
  title: "Rehber · GüvenliNet",
  description: "Sık görülen dolandırıcılık türleri ve başına gelirse yapılacaklar",
};

const TYPES = [
  { title: "Sahte ödül ve çekiliş", example: "Tebrikler, telefon kazandınız! Teslim için kart bilginizi girin.", tip: "Katılmadığın çekilişi kazanamazsın. Ödül için ödeme veya kart bilgisi istenmez." },
  { title: "Sahte kargo bildirimi", example: "Kargonuz teslim edilemedi, adresinizi güncelleyin: kargo-teslim.top", tip: "Kargonu mesajdaki bağlantıdan değil, firmanın kendi sitesinden veya uygulamasından sorgula." },
  { title: "Banka ve marka taklidi", example: "Hesabınız askıya alınacak: garanti-giris.com", tip: "Adresi harf harf oku. Bankanın uygulamasını kendin aç; mesajdan giriş yapma." },
  { title: "Sahte iş ilanı", example: "Evden çalışıp günlük kazanç elde edin, kayıt ücreti yatırın.", tip: "Gerçek işveren işe almak için senden para istemez." },
  { title: "Sahte kiralık veya satılık ilan", example: "Daireyi görmeden ayırtmak için kapora gönderin.", tip: "Görmediğin, sahibini doğrulamadığın bir ilana kapora gönderme." },
  { title: "Yatırım ve kolay para vaadi", example: "Garantili kazanç: paranızı bir haftada katlayın.", tip: "Getiri garantisi veren yatırım teklifine güvenme." },
  { title: "Yakın taklidi", example: "Anne telefonum bozuldu, bu yeni numaram. Bana biraz para gönderebilir misin?", tip: "Bilinen eski numarasından arayıp sesini duymadan para gönderme. Kural tabanlı analiz bu türü yakalayamayabilir." },
];

const STEPS = [
  { title: "Bankanı hemen ara", text: "Kart veya hesap bilgisi verdiysen ya da para gönderdiysen, kartının arkasındaki numaradan bankayı ara; kartı kapattır ve işleme itiraz et." },
  { title: "Şifrelerini değiştir", text: "Girdiğin şifreyi başka yerde de kullanıyorsan hepsini değiştir ve iki adımlı doğrulamayı aç." },
  { title: "Kanıtları sakla", text: "Mesajı, bağlantıyı, numarayı ve dekontu silme; ekran görüntüsü al." },
  { title: "Şikayette bulun", text: "Kanıtlarla birlikte polise, jandarmaya veya Cumhuriyet Başsavcılığına başvur." },
  { title: "Adresi bildir", text: "Sahte siteyi USOM'a (usom.gov.tr) bildirerek başkalarının da zarar görmesini önleyebilirsin." },
];

export default function GuidePage() {
  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-5xl px-5 py-8 sm:py-12">
        <header>
          <h1 className="text-xl font-bold tracking-tight">Dolandırıcılık rehberi</h1>
          <p className="mt-1 max-w-2xl text-sm text-slate-600">
            Sık görülen tuzaklar ve başına gelirse yapman gerekenler. Örnek mesajlar kurgudur.
          </p>
        </header>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Sık görülen türler</h2>
          <ul className="mt-3 grid gap-3 md:grid-cols-2">
            {TYPES.map((t) => (
              <li key={t.title} data-testid="scam-type" className="rounded-2xl glass p-4">
                <p className="font-medium text-slate-800">{t.title}</p>
                <p className="mt-2 rounded-lg bg-slate-900/5 px-3 py-2 font-mono text-xs text-slate-700">{t.example}</p>
                <p className="mt-2 text-sm text-slate-600">{t.tip}</p>
              </li>
            ))}
          </ul>
        </section>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-600">Başıma gelirse ne yapmalıyım?</h2>
          <ol className="mt-3 space-y-3">
            {STEPS.map((s, i) => (
              <li key={s.title} data-testid="help-step" className="flex gap-4 rounded-2xl glass p-4">
                <span className="font-mono text-lg text-blue-700">{i + 1}</span>
                <div>
                  <p className="font-medium text-slate-800">{s.title}</p>
                  <p className="mt-1 text-sm text-slate-600">{s.text}</p>
                </div>
              </li>
            ))}
          </ol>
        </section>

        <p className="mt-8 text-sm text-slate-600">
          Elinde şüpheli bir mesaj mı var?{" "}
          <Link href="/analiz" data-testid="guide-analyze" className="text-blue-700 underline">
            Analiz et
          </Link>
        </p>
      </main>
    </div>
  );
}
