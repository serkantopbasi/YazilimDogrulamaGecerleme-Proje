# GüvenliNet Fonksiyonel Gereksinimler

Sistem, kullanıcının verdiği Türkçe metni (mesaj veya bağlantı) analiz eder ve 0-100 arası bir risk puanı,
risk seviyesi ve gerekçeler döner. Büyük/küçük harf ve Türkçe karakterler (ı, İ, ş, ğ) fark etmez.

## Kurallar ve puanlar
- R1 Ödül iddiası (+30): metinde "kazandınız", "ödül", "çekiliş" veya "hediye" geçerse.
- R2 Banka/kart bilgisi isteme (+35): "banka bilgi", "kart numara", "kart bilgi", "şifreniz", "cvv", "doğrulama kodu" veya "tc kimlik" geçerse.
- R3 Acele ettirme (+15): "hemen", "acil", "son dakika", "askıya" veya "24 saat" geçerse.
- R4 Şüpheli bağlantı (+25): riskli uzantılı alan adı (.xyz, .top, .click, .icu, .tk), kısaltılmış bağlantı
  (bit.ly, tinyurl.com, t.co, cutt.ly) veya IP adresli bağlantı varsa. Bağlantı `http://`, `https://` veya `www.` ile
  başlamasa da tanınır ("paypal-giris.xyz", "bit.ly/abc123"). Şemasız kısa bağlantı için yol da gerekir: tek başına
  "bit.ly" sözü bağlantı sayılmaz. E-posta adresleri ("ali@bit.ly") bağlantı sayılmaz.
- R5 IBAN/hesap numarası isteme (+30): "iban", "hesap numara" veya "hesap no" geçer VE bir talep fiili
  ("gönder", "paylaş", "girin", "yazın", "bildir", "iletin", "doğrula", "güncelle") geçerse. IBAN'ı yalnızca paylaşan metin eşleşmez.
- R6 Sahte kargo bildirimi (+20): üç grubun her birinden en az biri geçerse: kargo kelimesi ("kargo", "paket", "gönderi", "kurye"),
  sorun ifadesi ("teslim edilemedi", "teslim edilemeyen", "adres güncelle", "adres bilgi", "gümrük", "ek ücret") ve
  bağlantı ("http://", "https://", "www.").
- R7 Sahte kiralık/satılık ilan (+25): "kiralık" veya "satılık" VE ("kapora", "ön ödeme", "depozito", "peşin", "havale") geçerse.
- R8 Sahte iş ilanı (+25): ("iş ilanı", "iş fırsatı", "evden çalış", "ek gelir", "part time", "işe alım") VE
  ("günlük kazanç", "kayıt ücreti", "başlangıç ücreti", "evrak ücreti", "ön ödeme", "kapora") geçerse.
- R9 Yatırım ve kolay para vaadi (+30): "garantili kazanç", "garantili getiri", "garantili kâr", "kesin kazanç", "kolay para",
  "hızlı para", "katlayın", "kat kazan", "risksiz" veya "yatırım yap" geçerse.
- R10 Marka taklidi alan adı (+30): bağlantının alan adı (a) rakamla taklit edilmiş bir marka içerirse (paypa1, g00gle, garant1, 1sbank)
  ya da (b) bir Türk banka/e-devlet marka adı (garanti, akbank, ziraat, isbank, yapikredi, e-devlet, edevlet) içerip markanın
  gerçek alan adı olmazsa (garanti-giris.com, şemasız yazılsa da eşleşir; garantibbva.com.tr ve turkiye.gov.tr eşleşmez). PayPal gibi yabancı
  markalarda yalnızca (a) denetlenir; bu yüzden "paypal-giris.xyz" yalnızca R4 ile eşleşir.
- R11 Kısaltılmış bağlantı + acele birleşimi (+20): metinde kısaltılmış bağlantı (bit.ly, tinyurl.com, t.co, cutt.ly) VE
  R3'teki acele ifadelerinden biri varsa. R4 ve R3 ayrıca puan verdiği için bit.ly + "hemen" toplam 15+25+20 = 60 (YUKSEK) olur.
- Kurallar R1-R11 sırasıyla işlenir; signals bu sırayla döner. Tek başına en yüksek kural puanı 35'tir,
  yani tek bir işaret YUKSEK seviyeye ulaşmaz (YUKSEK için en az iki işaret gerekir).
- Aynı kural bir metinde birden çok kez eşleşse bile puanı bir kez eklenir.
- Toplam puan en fazla 100 olur.

## Seviyeler
- 0-29 DUSUK, 30-59 ORTA, 60-100 YUKSEK.

## API
- POST /analyze, gövde: {"text": "..."} -> 200 {score, level, reasons, signals}
  signals her eşleşen kural için {id, reason, points} içerir; points toplamı (100 sınırı öncesi) puanı verir.
- Metin boş, eksik veya JSON geçersizse 400 ve {"error": "..."}.
- GET /analyze -> 405.
- Her başarılı analiz H2 veritabanındaki `analyses` tablosuna kaydedilir (hatalı istekler kaydedilmez).
  Gizlilik için tam metin değil, boşlukları sadeleştirilmiş ilk 80 karakter tutulur.
- GET /history -> 200, en yeni başta en fazla 50 kayıt: [{id, summary, score, level, createdAt}] (createdAt ISO-8601 UTC).
- DELETE /history -> 204, tüm geçmişi siler. Diğer yöntemler 405.
- Veritabanı adresi `DB_URL` ortam değişkeniyle verilir (ör. jdbc:h2:file:./data/gecmis); verilmezse bellek içi H2 kullanılır
  (sunucu yeniden başlayınca geçmiş silinir; Render ücretsiz planda kalıcı disk yoktur).
- GET /health -> 200 {"status":"UP"}.
