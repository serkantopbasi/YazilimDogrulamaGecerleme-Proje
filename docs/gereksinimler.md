# GüvenliNet Fonksiyonel Gereksinimler

[G-05] Sistem, kullanıcının verdiği Türkçe metni (mesaj veya bağlantı) analiz eder ve 0-100 arası bir risk puanı,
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
  markalarda yalnızca (a) denetlenir; bu yüzden "paypal-giris.xyz" R10 ile değil, R4 ve R16 ile eşleşir.
- R11 Kısaltılmış bağlantı + acele birleşimi (+20): metinde kısaltılmış bağlantı (bit.ly, tinyurl.com, t.co, cutt.ly) VE
  R3'teki acele ifadelerinden biri varsa. R4 ve R3 ayrıca puan verdiği için bit.ly + "hemen" toplam 15+25+20 = 60 (YUKSEK) olur.
- R13 Para veya ön ücret isteme (+30): "yatırmanız", "yatırmalısınız", "yatırın", "göndermen lazım", "gönderir misin",
  "gönderirseniz", "aktarmanız", "yollar mısın", "tl lazım", "lira lazım", "kapora atın", "dosya masrafı", "gümrük masraf",
  "işlem ücreti", "evrak ücreti", "başvuru ücreti", "avukatlık ücreti" veya "teminat" geçerse.
- R14 Tehdit ve korkutma (+20): "icra", "haciz", "yakalama kararı", "terör", "soruşturma", "cezanız", "kesilecek",
  "kapanacak", "silinecek", "kilitlendi" veya "bloke" geçerse.
- R15 Doğrulama kodu isteme (+35): ("kod", "haneli") VE ("bize iletin", "söyler misin", "paylaşır mısın", "bana at",
  "söyleyin", "okuyun") geçerse.
- R16 İşlem sözcüklü alan adı (+30): bağlantının alan adı tire içerir VE "odeme", "iade", "giris", "onay", "dogrula",
  "guncelle", "kampanya", "hediye", "destek", "sorgu", "bloke", "promosyon" veya "ceza" sözcüklerinden birini taşırsa.
  R10 ile eşleşen bağlantı ikinci kez sayılmaz.
- R2 istisnası: metinde "paylaşmayın", "söylemeyin", "vermeyin", "hiçbir zaman" veya "istemez" geçer VE hiç bağlantı yoksa
  R2 eşleşmez (bankaların kendi uyarı mesajları).
- [G-01] Kurallar R1-R11 ve R13-R16 sırasıyla işlenir; signals bu sırayla döner. Tek başına en yüksek kural puanı 35'tir,
  yani tek bir işaret YUKSEK seviyeye ulaşmaz (YUKSEK için en az iki işaret gerekir). [G-02]
- [G-03] Aynı kural bir metinde birden çok kez eşleşse bile puanı bir kez eklenir.
- [G-04] Toplam puan en fazla 100 olur.

## Girdi koşulları ve hata yanıtları
- [G-06] Metin en fazla 5000 karakterdir; 5001 ve üzeri 400 döner. Arayüz sayacı uyarır ve "Analiz et" düğmesini kapatır.
- [G-07] Bağlantılar büyük harfle ("BIT.LY") veya tireye benzeyen farklı bir karakterle yazılsa da tanınır.
- [G-08] Bağlantıdan hemen sonra gelen noktalama (".", ",", ")" vb.) alan adının parçası sayılmaz.
- [G-09] /analyze ve /trace istek gövdesi en fazla 64 KB'tır; aşılırsa 413 döner.
- [G-10] `text` ve `url` metin, `followLinks` true/false olmalıdır; başka tipte değer 400 döner.
- [G-11] /health, /analyze ve /trace yalnızca tam adresle çalışır; "/analyzeXYZ" veya "/analyze/" 404 döner.
- [G-12] /analyze için IP başına dakikada en fazla 120 istek; aşılırsa 429.
- [G-13] Beklenmeyen sunucu hatasında 500 ve genel bir {"error"} döner; iç hata ayrıntısı istemciye verilmez.

## İşaretleme ve bağlantı hedefi
- [G-14] POST /analyze yanıtında ayrıca `highlights` ({start, end, ruleIds}: özgün metinde eşleşen ifadelerin aralıkları, çakışanlar
  birleşik) ve `links` (metindeki bağlantılar, sondaki noktalama atılmış) bulunur.
- İstek gövdesinde `followLinks: true` verilirse en fazla 3 bağlantı izlenir ve yanıta `destinations` eklenir. Bir bağlantı başka
  alan adına yönlendiriyor VE son adres R4, R10 veya R16 ile eşleşiyorsa R12 (+30, "Bağlantı şüpheli bir hedefe yönlendiriyor")
  bir kez eklenir; toplam yine en fazla 100. Bu istekler izleme sınırına tabidir (429) ve geçmişe kaydedilmez. [R12]
- [G-15] followLinks verilmezse hiçbir bağlantı açılmaz; sonuç deterministiktir.
- [G-16] Arayüzde sonuç, işaretli mesajla birlikte yazdırılabilir / PDF olarak kaydedilebilir.

## Seviyeler
- [G-17] 0-29 DUSUK, 30-59 ORTA, 60-100 YUKSEK.

## API
- [G-18] POST /analyze, gövde: {"text": "..."} -> 200 {score, level, reasons, signals}
  signals her eşleşen kural için {id, reason, points} içerir; points toplamı (100 sınırı öncesi) puanı verir.
- [G-19] Metin boş, eksik veya JSON geçersizse 400 ve {"error": "..."}.
- [G-20] GET /analyze -> 405.
- [G-21] Her başarılı analiz H2 veritabanındaki `analyses` tablosuna kaydedilir (hatalı istekler kaydedilmez).
  Gizlilik için tam metin değil, boşlukları sadeleştirilmiş ilk 80 karakter tutulur.
- [G-22] Geçmiş tarayıcıya özeldir: arayüz rastgele bir UUID üretir ve `X-Client-Id` başlığıyla gönderir. Herkes yalnızca kendi
  kayıtlarını görür ve siler. Başlık yoksa veya UUID değilse analiz yine yapılır ama kaydedilmez; GET /history boş liste
  döner, DELETE /history hiçbir şey silmez. Bu bir oturum açma sistemi değildir; kimlik yalnızca o tarayıcıda durur.
- [G-23] GET /history -> 200, o istemcinin en yeni başta en fazla 50 kaydı: [{id, summary, score, level, createdAt}] (createdAt ISO-8601 UTC).
- [G-24] DELETE /history -> 204, yalnızca o istemcinin geçmişini siler. Diğer yöntemler 405.
- [G-25] DELETE /history/{id} -> 204, yalnızca o istemciye ait tek kaydı siler. Kayıt yoksa, başkasına aitse veya kimlik
  başlığı yoksa 404. Diğer yöntemler 405.
- [G-26] GET /history/csv -> 200 `text/csv`, o istemcinin en fazla 50 kaydı (Tarih;Puan;Seviye;Mesaj özeti), Türkçe Excel için
  ";" ayraçlı ve UTF-8 BOM'lu. "=", "+", "-", "@" ile başlayan hücreler formül olarak çalışmasın diye "'" ile başlatılır.
  Diğer yöntemler 405. Bilinmeyen alt yol 404.
- [G-27] Geçmiş sayfasında mesaj özeti içinde arama (büyük/küçük harf ve ı/i farkı yok sayılır) ve risk seviyesine göre süzme
  yapılır. Süzme yalnızca görünümü değiştirir; özet kutuları ve CSV tüm kayıtları kapsar.
- [G-28] Veritabanı adresi `DB_URL` ortam değişkeniyle verilir (ör. jdbc:h2:file:./data/gecmis); verilmezse bellek içi H2 kullanılır
  (sunucu yeniden başlayınca geçmiş silinir; Render ücretsiz planda kalıcı disk yoktur).

## Bağlantı izleme ("Bağlantı nereye gidiyor?")
[G-29] Kullanıcı bir bağlantıyı yapıştırıp düğmeye basarsa bağlantı **sunucuda** izlenir; kullanıcının tarayıcısı, hesabı ve çerezleri
hedef siteye hiç gitmez. Sayfa içeriği indirilmez veya çalıştırılmaz, yalnızca yanıt durumu ve `Location` başlığı okunur.
- [G-30] POST /trace, gövde: {"url": "..."} -> 200 {hops, finalUrl, finalHost, hostChanged, outcome, message, elapsedMs}.
  `hops` her adım için {url, host, status} içerir (bağlanılamadıysa status 0). Şemasız adres ("bit.ly/abc") https sayılır.
- [G-31] `hostChanged`: son alan adı ilk alan adından farklıysa true ("www." farkı sayılmaz).
- [G-32] `outcome`: TAMAM, ADIM_SINIRI (8 adım), DONGU, GUVENSIZ (zincirin sonraki adımı güvenlik denetimini geçemedi),
  ZAMAN_ASIMI (adım başına 5 sn, toplam 15 sn) veya ULASILAMADI.
- [G-33] Önce HEAD denenir; sunucu 403/405/501 verirse gövdesi okunmayan GET kullanılır. İstekte çerez, Referer ve Authorization yoktur.
- [G-34] Güvenlik (SSRF): yalnızca http/https ve 80/443 portları; kullanıcı adı/şifre içeren adresler reddedilir; alan adı çözümlenir ve
  localhost, özel ağ (10/8, 172.16/12, 192.168/16), link-local (169.254/16, bulut metadata), CGNAT, ayrılmış ve IPv6 yerel
  adresler reddedilir. Aynı denetim yönlendirmenin **her adımında** tekrarlanır. Çözümlenen adreslerden biri bile iç ağdaysa red.
- [G-35] İlk adres geçersiz veya güvensizse 400 {"error"}; JSON geçersiz veya `url` yoksa 400; POST dışı yöntem 405.
- [G-36] IP başına dakikada en fazla 10 istek; aşılırsa 429.
- Bilinen sınır: DNS çözümlemesi denetim anında yapılır, bağlantı anında HttpClient yeniden çözer (DNS rebinding teorik riski).
  Canlıda Render'ın iç ağ erişimi ayrıca kısıtlıdır.

- [G-37] GET /health -> 200 {"status":"UP"}.

## Rehber ve "Test et"
- [G-38] /rehber: sık görülen 7 dolandırıcılık türü (kurgu örneklerle) ve başa gelirse yapılacak 5 adım.
- [G-39] /test: kolay, orta ve zor seviyelerinde 20'şer soruluk "dolandırıcılık mı, güvenli mi?" yarışması. Her cevaptan sonra açıklama ve GüvenliNet'in eşleştirdiği
  kurallar gösterilir, sonda doğru sayısı verilir. Sorulardaki kural kimlikleri gerçek analiz motoruyla testte karşılaştırılır.
  Kuralların yanıldığı sorularda (kaçan tuzak veya yanlış alarm) bu açıkça belirtilir; sonda seviye sonucu
  yorumlanır ve başka seviye seçilebilir.

## Site
- [G-40] Ana sayfa, Analiz, Geçmiş, Nasıl çalışır, Rehber ve Test et sayfaları ortak menü ve alt bilgiyle gezilir;
  var olmayan adres 404 sayfası gösterir.
- [G-41] "Nasıl çalışır" R1-R11 ve R13-R16 kurallarını puanlarıyla ve 3 risk seviyesini gösterir.
- [G-42] Analiz sayfası analiz motorunun çevrimiçi/çevrimdışı durumunu gösterir; sunucuya ulaşılamazsa kullanıcı uyarılır.

## Erişilebilirlik ve güvenlik başlıkları
- [G-43] Arayüz sayfalarında axe-core ile ciddi veya kritik erişilebilirlik ihlali bulunmaz.
- [G-44] Arayüz `X-Content-Type-Options`, `X-Frame-Options` ve `Referrer-Policy` başlıklarını gönderir; `X-Powered-By` göndermez.

## Geçerleme
- [G-45] Etiketli mesaj kümesinde kural motorunun F1 değeri geliştirme bölümünde en az 0,85, sınama bölümünde en az 0,65'tir
  (ORTA ve YUKSEK seviye "uyarı" sayılır).
- [G-51] "Nasıl çalışır" sayfası sınama kümesindeki sonucu (yakalanan, kaçan, yanlış alarm, kesinlik, duyarlılık, F1) ve aracın
  sınırlarını gösterir; yayımlanan sayılar güncel ölçümle aynıdır.
- [G-52] "Nasıl çalışır" sayfası aynı sınama kümesinde bir dil modelinin iki koşuluk sonucunu kurallarla yan yana gösterir;
  yayımlanan sayılar saklanan ham etiketlerden hesaplananla aynıdır.

## Geri bildirim, istatistik ve açıklama
- [G-46] Sonuçtaki "Bu sonuç yanlış" ile POST /feedback {text, verdict: DOLANDIRICILIK|GUVENLI} gönderilir, 204 döner. Puan
  sunucuda hesaplanır; en fazla 1000 bildirim tutulur; IP başına dakikada 20 istek, aşılırsa 429. Geçersiz girdi 400.
- [G-47] GET /feedback/export bildirimleri veri kümesi biçiminde (D/G, sekme, mesaj) verir; yalnızca `X-Admin-Token` başlığı
  `FEEDBACK_TOKEN` ortam değişkenine eşitse. Anahtar tanımlı değilse veya yanlışsa 404.
- [G-48] GET /stats istemcinin geçmişinden {total, levels, rules:[{id, count}]} döner, en çok tetiklenen kural başta.
  Kimlik yoksa sıfırdır; geçmiş silinince istatistik de sıfırlanır. "İstatistik" sayfası bunları gösterir.
- [G-49] POST /explain isteğe bağlı bir yapay zekâ açıklaması verir; puanı ve seviyeyi değiştirmez. LLM anahtarı yoksa 503,
  LLM hatasında 502, IP başına dakikada 5 ve toplamda 20 isteği aşınca 429. Arayüz metnin dış servise gideceğini söyler.
- [G-50] Bildirimde saklanan ve LLM'e gönderilen metinde e-posta, IBAN ve 4 veya daha fazla rakamlı diziler gizlenir.
