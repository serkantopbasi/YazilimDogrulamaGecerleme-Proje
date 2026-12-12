# GüvenliNet Fonksiyonel Gereksinimler

Sistem, kullanıcının verdiği Türkçe metni (mesaj veya bağlantı) analiz eder ve 0-100 arası bir risk puanı,
risk seviyesi ve gerekçeler döner. Büyük/küçük harf ve Türkçe karakterler (ı, İ, ş, ğ) fark etmez.

## Kurallar ve puanlar
- R1 Ödül iddiası (+30): metinde "kazandınız", "ödül", "çekiliş" veya "hediye" geçerse.
- R2 Banka/kart bilgisi isteme (+35): "banka bilgi", "kart numara", "kart bilgi", "şifreniz", "cvv", "doğrulama kodu" veya "tc kimlik" geçerse.
- R3 Acele ettirme (+15): "hemen", "acil", "son dakika", "askıya" veya "24 saat" geçerse.
- R4 Şüpheli bağlantı (+25): riskli uzantılı alan adı (.xyz, .top, .click, .icu, .tk), kısaltılmış bağlantı
  (bit.ly, tinyurl.com, t.co, cutt.ly) veya IP adresli bağlantı varsa.
- Aynı kural bir metinde birden çok kez eşleşse bile puanı bir kez eklenir.
- Toplam puan en fazla 100 olur.

## Seviyeler
- 0-29 DUSUK, 30-59 ORTA, 60-100 YUKSEK.

## API
- POST /analyze, gövde: {"text": "..."} -> 200 {score, level, reasons, signals}
  signals her eşleşen kural için {id, reason, points} içerir; points toplamı (100 sınırı öncesi) puanı verir.
- Metin boş, eksik veya JSON geçersizse 400 ve {"error": "..."}.
- GET /analyze -> 405.
- GET /health -> 200 {"status":"UP"}.
