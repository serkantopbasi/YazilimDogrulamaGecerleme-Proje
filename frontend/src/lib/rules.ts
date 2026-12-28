/** "Nasıl çalışır" sayfası için kural özeti. Kaynak: docs/gereksinimler.md (backend ile aynı tutulmalı). */
export const RULES = [
  { id: "R1", points: 30, title: "Ödül iddiası", detail: "\"kazandınız\", \"ödül\", \"çekiliş\", \"hediye\"" },
  { id: "R2", points: 35, title: "Banka/kart bilgisi isteme", detail: "\"kart numara\", \"şifreniz\", \"cvv\", \"doğrulama kodu\", \"tc kimlik\" (bağlantısız güvenlik uyarıları hariç)" },
  { id: "R3", points: 15, title: "Acele ettirme", detail: "\"hemen\", \"acil\", \"son dakika\", \"askıya\", \"24 saat\"" },
  { id: "R4", points: 25, title: "Şüpheli bağlantı", detail: "Riskli uzantı (.xyz, .top, .click...), kısaltılmış bağlantı veya IP adresli bağlantı" },
  { id: "R5", points: 30, title: "IBAN/hesap numarası isteme", detail: "IBAN veya hesap numarası ile bir talep fiili (gönder, paylaş, girin...) birlikte" },
  { id: "R6", points: 20, title: "Sahte kargo bildirimi", detail: "Kargo kelimesi + teslim sorunu ifadesi + bağlantı üçlüsü" },
  { id: "R7", points: 25, title: "Sahte kiralık/satılık ilan", detail: "\"kiralık\"/\"satılık\" ile kapora, ön ödeme, depozito gibi ifadeler" },
  { id: "R8", points: 25, title: "Sahte iş ilanı", detail: "İş ilanı ifadeleri ile kayıt ücreti, günlük kazanç gibi ifadeler" },
  { id: "R9", points: 30, title: "Yatırım ve kolay para vaadi", detail: "\"garantili kazanç\", \"kolay para\", \"katlayın\", \"risksiz\"" },
  { id: "R10", points: 30, title: "Marka taklidi alan adı", detail: "paypa1, g00gle gibi taklitler veya garanti-giris.com gibi sahte banka adresleri" },
  { id: "R11", points: 20, title: "Kısa bağlantı + acele", detail: "Kısaltılmış bağlantı ile acele ifadesinin birleşimi" },
  { id: "R13", points: 30, title: "Para veya ön ücret isteme", detail: "\"yatırın\", \"dosya masrafı\", \"işlem ücreti\", \"teminat\", \"tl lazım\"" },
  { id: "R14", points: 20, title: "Tehdit ve korkutma", detail: "\"icra\", \"haciz\", \"kesilecek\", \"kapanacak\", \"bloke\"" },
  { id: "R15", points: 35, title: "Doğrulama kodu isteme", detail: "Kod veya haneli numara ile \"bize iletin\", \"bana at\", \"okuyun\" gibi bir istek" },
  { id: "R16", points: 30, title: "İşlem sözcüklü alan adı", detail: "ptt-kargo-odeme.com gibi tireli ve ödeme, giriş, iade sözcüklü adresler" },
] as const;

export const LEVELS = [
  { id: "DUSUK", label: "Düşük risk", range: "0-29", color: "text-emerald-400" },
  { id: "ORTA", label: "Orta risk", range: "30-59", color: "text-amber-400" },
  { id: "YUKSEK", label: "Yüksek risk", range: "60-100", color: "text-red-400" },
] as const;
