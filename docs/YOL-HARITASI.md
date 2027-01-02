# GüvenliNet Yol Haritası

Her parça kendi başına bitirilebilir. Bir parça bitince: testler yazılır, `mvn verify` ve `-Pe2e` yeşil olur,
CI yeşil olur, commit edilir. Hocanın istediği zincir: Commit → Unit → Integration → E2E → AI Agent → Deploy.

## Şu an hazır olanlar
- Java 21 + Maven backend (HttpServer), `POST /analyze`, `GET /health`
- 15 kural (R1-R11, R13-R16) ve R12 yönlendirme kuralı, puanlama, seviyeler, `signals` çıktısı
- Next.js tek sayfa: tehdit konsolu arayüzü
- Testler: 373 unit, 95 integration, 55 Selenium E2E (Chrome ve Firefox), 54 arayüz testi; performans, güvenlik ve erişilebilirlik testleri; kalite kapıları (kapsama, mutasyon, statik analiz)
- Java AI Agent (Groq): senaryo üretir, çalıştırır, beklenmedik davranışı tarar, eksik test önerir, hata analizi yapar, rapor yazar
- GitHub Actions: Unit → Integration/Frontend Build → E2E → AI Agent (hepsi yeşil)
- H2 veritabanı ve `GET/DELETE /history` (parça 3)
- AI Agent 3 bölümlü rapor üretir (senaryolar, eksik test önerileri, hata nedeni analizi), CI Step Summary'ye yazar
- Bağlantı izleme: `POST /trace` (sunucu tarafında yönlendirme zinciri, SSRF koruması, istek sınırı) ve arayüzde "Bağlantı nereye gidiyor?" kartı
- Sonuçta riskli ifadelerin işaretlenmesi, mesajdaki bağlantıların isteğe bağlı kontrolü (R12) ve yazdırılabilir rapor
- Çok sayfalı site: Ana sayfa (tanıtım), Analiz, Geçmiş, Nasıl çalışır, 404 (parça 4; "Proje" sayfası sonradan kaldırıldı)
- "Bu sonuç yanlış" bildirimi, İstatistik sayfası, isteğe bağlı yapay zekâ açıklaması (G-46..G-50)
- Geçmişte arama, seviye süzgeci, tek kayıt silme ve CSV indirme; Rehber ve "Test et" sayfaları

## Parçalar (önerilen sıra)

### 1. Deploy (iskelet yayına çıksın)
- Backend için Dockerfile, frontend için build ayarı; Render (ücretsiz) üzerinde yayın
- `NEXT_PUBLIC_API_URL` ortam değişkeniyle frontend'i canlı backend'e bağla, CORS'u gerçek adrese daralt
- CI'a `deploy` job'ı: `needs: ai-agent-test`, sadece `main`'de, deploy sonrası `/health` doğrulaması
- Bitti sayılır: push → tüm testler yeşil → site otomatik güncellenir, doğrulama adımı yeşil

### 2. Kural motorunu genişlet
- Yeni kurallar: IBAN/hesap numarası isteme, sahte kargo/kira/iş ilanı kalıpları, yatırım ve kolay para vaadi,
  marka taklidi alan adı (ör. `paypa1`, `garanti-giris`), kısaltılmış bağlantı + acele birleşimi
- Her kural için: sınır değer birim testi, `gereksinimler.md` güncellemesi, E2E'de en az bir görünür senaryo
- Bitti sayılır: ≥ 8 kural, her biri testli, AI Agent yeni gereksinimle de geçiyor

### 3. Veritabanı ve analiz geçmişi
- H2 (gömülü) + JDBC, Spring yok. `analyses` tablosu (metin özeti, puan, seviye, zaman)
- API: `GET /history`, `DELETE /history`; gizlilik için tam metin yerine ilk 80 karakter
- Integration testleri gerçek veritabanıyla (hocanın "veritabanı entegrasyonu" maddesi)
- Bitti sayılır: analizler kaydedilir, geçmiş listelenir, testler H2 üzerinde yeşil

### 4. Çok sayfalı site
- Sayfalar: Analiz (mevcut), Geçmiş, Nasıl çalışır (kurallar ve puanlar), Proje/Pipeline (CI/CD akış şeması), 404
- Ortak üst menü ve alt bilgi, tutarlı açık tema, mobil uyum
- Her sayfa için Page Object + E2E testi
- Bitti sayılır: menüden gezilebilir, tüm sayfalar E2E ile doğrulanmış

### 5. AI Agent'ı genişlet
- Hocanın listesi: gereksinimden senaryo üretme (var), mevcut testlerdeki eksikleri bulma (yok),
  beklenmedik davranış tespiti (kısmen), log inceleyip hata nedeni değerlendirme (kısmen), anlamlı rapor (var)
- Eklenecek: mevcut test dosyalarını okuyup eksik durum önerisi, sunucu loglarını analize katma,
  raporu CI özetine (GitHub Step Summary) yazma
- Ürün içinde isteğe bağlı: LLM ile "neden riskli" Türkçe açıklaması (puan yine kural tabanlı kalır)
- Bitti sayılır: rapor 3 bölüm içerir (senaryolar, eksik test önerileri, hata nedeni analizi)

### 6. Cila ve teslim
- Test kapsama raporu (JaCoCo), README ve mimari şema, CI rozeti
- Node 20 uyarısı için action sürümlerini yükselt, Dependabot aç
- Sunum için demo senaryosu ve ekran görüntüleri
- Bitti sayılır: depo tek başına anlaşılır, canlı site ve yeşil pipeline gösterilebilir

## Çalışma kuralları
- Backend, testler ve AI Agent **Java** (Maven, Spring Boot yok). Sadece arayüz Next.js
- Anahtarlar repoya girmez: yerelde `GROQ_API_KEY` ortam değişkeni, CI'da GitHub Secret
- Proje klasörü iCloud dışında kalmalı (`~/DersProjeleri`)
- Push etmeden önce kullanıcı onayı alınır
