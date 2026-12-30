# Hata Kayıtları

Geliştirme sırasında bulunan hatalar. Kaynak: commit geçmişi. Tarih, düzeltmenin commit tarihidir.

**Önem:** Yüksek = güvenlik, gizlilik veya çökme; Orta = yanlış sonuç veya pipeline'ı durdurur; Düşük = yanıltıcı mesaj veya test kusuru.

| No | Hata | Önem | Tarih | Düzeltme | Regresyon testi | Durum |
|---|---|---|---|---|---|---|
| H-01 | Geçmiş tüm ziyaretçilere ortaktı | Yüksek | 23.12.2026 | `8e3988e` | `HistoryEndpointIT.baskasi...` | Kapalı |
| H-02 | İstek sınırı canlıda işlemiyordu | Yüksek | 24.12.2026 | `cfe600b` | `GirdiKosullariIT.sinirGercekIstemciyeGoreIsler` | Kapalı |
| H-03 | Uzun veya tekrarlı girdi sunucuyu çökertiyordu | Yüksek | 24.12.2026 | `c78765c` | `GirdiSinirlariTest.tekrarliGirdiCokertmez` | Kapalı |
| H-04 | Cümle sonu noktalaması sonucu değiştiriyordu | Orta | 24.12.2026 | `c78765c` | `GirdiSinirlariTest.sondakiNoktalama...` | Kapalı |
| H-05 | Büyük harfli bağlantı tespitten kaçıyordu | Yüksek | 25.12.2026 | `a77c283` | `GirdiSinirlariTest.buyukHarfVeFarkliTireGizlemez` | Kapalı |
| H-06 | İzleme mesajı yönlendirme olduğu halde yanlıştı | Düşük | 23.12.2026 | `e3ef4e0` | `LinkTracerIT.yonlendirmeZinciriAdimAdimIzlenir` | Kapalı |
| H-07 | AI Agent token sınırına takılıp deploy'u durduruyordu | Orta | 23.12.2026 | `ad3db8f` | `GroqClientIT` | Kapalı |
| H-08 | Geçmiş E2E testi ara sıra boş yazı okuyordu | Düşük | 23.12.2026 | `e3ef4e0` | (testin kendisi) | Kapalı |
| H-09 | LLM'in yarım JSON'u pipeline'ı düşürüyordu | Orta | 24.12.2026 | `71204ab` | `AiTestAgentTest.yarimJsonGelirseBirKezDahaIstenir` | Kapalı |
| H-10 | AI Agent beklenen puanı yanlış hesaplıyordu | Orta | 25.12.2026 | `a77c283` | `ScenarioParserTest.puanVeSeviyeKuralListesindenHesaplanir` | Kapalı |
| H-11 | API her siteden çağrılabiliyordu (CORS `*`) | Orta | 25.12.2026 | `dc73b3c` | yok (ortam ayarı, canlıda başlıkla doğrulandı) | Kapalı |
| H-12 | `DELETE /history/<herhangi>` tüm geçmişi siliyordu | Orta | 24.12.2026 | `e155913` | `HistoryEndpointIT.gecersizAltYolGecmisiSilmez` | Kapalı |
| H-13 | E2E yerelde bir koşuda 42 testin 24'ünde zaman aşımına düştü | Düşük | - | - | - | Açık |
| H-14 | 8080 portunda başka bir program varken 2 E2E testi düşüyordu | Düşük | 25.12.2026 | E2E portu ayarlanabilir | (test ortamı) | Kapalı |
| H-15 | LLM boş yanıt dönünce yeniden denenmeden AI Agent işi düşüyordu | Orta | 25.12.2026 | Boş yanıt bir kez daha istenir | `GroqClientIT` | Kapalı |
| H-16 | Kişisel veri gizleme uzun rakam dizisinde StackOverflowError veriyordu (yayınlanmadan yakalandı) | Yüksek | 28.12.2026 | Grup tekrarı yerine karakter sınıfı | `GeriBildirimVeIstatistikTest` | Kapalı |

## Ayrıntılar

### H-01 Geçmiş herkese ortaktı
- **Adım:** Bir tarayıcıda analiz yap, başka tarayıcıda Geçmiş sayfasını aç.
- **Beklenen:** Boş liste. **Gerçekleşen:** Başkasının mesaj özeti görünüyor ve silinebiliyor.
- **Çözüm:** Tarayıcıya özel anonim `X-Client-Id`; kayıtlar buna göre ayrılır.

### H-02 İstek sınırı canlıda işlemiyordu
- **Adım:** Canlı `/analyze` adresine 4 saniyede 150 istek gönder.
- **Beklenen:** 120'den sonrası 429. **Gerçekleşen:** 150 isteğin hepsi 200.
- **Kök neden:** `X-Forwarded-For`'un son girdisi her istekte değişen bir vekildi.
- **Not:** Yerel testler geçiyordu; hata yalnızca canlı ortamda görülebildi.

### H-03 Uzun girdide çökme
- **Adım:** Çok uzun veya tekrarlı metin (`"a."` yinelenmiş) gönder.
- **Beklenen:** Yanıt veya 400. **Gerçekleşen:** `StackOverflowError` ve `OutOfMemoryError`.
- **Çözüm:** Özyinelemesiz alan adı araması, 5000 karakter ve 64 KB sınırı.

### H-04 Sondaki noktalama
- **Adım:** `https://x.xyz.` içeren ve bankanın gerçek adresi noktayla biten mesajları analiz et.
- **Gerçekleşen:** Birincisi şüpheli sayılmıyor, ikincisi yanlış alarm veriyor.

### H-05 Büyük harfle atlatma
- **Adım:** `GARANTI-GIRIS.TOP` yaz. **Beklenen:** R4 ve R10. **Gerçekleşen:** Bağlantı bulunmuyor.
- **Kök neden:** Türkçe küçültme büyük `I` harfini `ı` yapıyor.

### H-06, H-08 İzleme mesajı ve kararsız test
- H-06: Yönlendirme olduğu halde "yönlendirmeden ulaştı" yazıyordu.
- H-08: Giriş animasyonu sırasında (`opacity: 0`) Selenium yazıyı boş okuyordu; test görünene kadar bekliyor.

### H-07, H-09, H-10 AI Agent
- H-07: HTTP 429 ve 413. Çözüm: bekleyip yeniden deneme, gönderilen test kaynağını küçültme.
- H-09: Yanıt okunamazsa senaryolar yeniden istenir (30.12.2026 itibarıyla toplam 4 deneme; boş yanıtta da 4).
- H-10: Puan artık modelin bildirdiği kurallardan kodla hesaplanır.

### H-11 CORS
- **Beklenen:** Yalnızca canlı web adresi. **Gerçekleşen:** `Access-Control-Allow-Origin: *`.

### H-12 Geçmiş alt yolları
- Tek kayıt silme eklenirken görüldü: sunucu yolu önek olarak eşleştirdiği için alt yola gelen DELETE tüm geçmişi siliyordu.

### H-13 E2E zaman aşımı (açık)
- **Görülen:** 25.12.2026, yerelde: `message-input` 10 sn içinde görünür olmadı; 24 test hata verdi.
- Makine yükü yüksekti (yük ortalaması yaklaşık 10). Frontend yeniden derlenip testler tekrar koşulunca 42/42 geçti.
- **Kök neden belirlenmedi.** Tekrarlarsa: tarayıcı ekran görüntüsü ve frontend çıktısı kaydedilmeli
  (`TestOrtami` şu an çıktıyı atıyor).

### H-14 E2E dolu porta bağlı
- **Görülen:** 8080'de başka bir programın (Firestore emülatörü) dinlediği makinede "sunucu kapalı" testleri,
  durdurulan backend yerine o programdan yanıt aldı.
- **Çözüm:** `E2E_BACKEND_PORT` değişkeni.

### H-17 AI Agent istekleri token sınırını aşıyor
- **Görülen:** 28.12.2026, `main` pipeline'ı: senaryo kalınca hata analizi isteği HTTP 413 (8000 sınır, 8111 istenen) verip
  işi düşürdü ve deploy atlandı; eksik test önerisi isteği de 413 alıyordu (9315).
- **Kök neden:** Gereksinim dosyasının tamamı gönderiliyordu; dosya büyüdükçe H-07'deki küçültme yetmedi.
- **Çözüm:** Yalnızca kural ve seviye bölümleri gönderilir, hata ayrıntısı ve günlük kısaltılır, analiz hatası işi düşürmez.
  Gerçek gereksinim dosyasıyla istem boyutu testi eklendi.
