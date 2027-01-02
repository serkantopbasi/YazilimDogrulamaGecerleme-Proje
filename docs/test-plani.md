# GüvenliNet Test Planı

Sürüm 1.0, 25.12.2026. İlgili dokümanlar: [gereksinimler](gereksinimler.md), [test tasarımı](test-tasarimi.md),
[izlenebilirlik matrisi](izlenebilirlik.md), [hata kayıtları](hata-kayitlari.md), [sonuç raporu](test-sonuc-raporu.md).

## 1. Amaç
Uygulamanın gereksinimlerde yazılan davranışı gösterdiğini (doğrulama) ve her değişiklikten sonra göstermeye devam
ettiğini (regresyon) kanıtlamak.

## 2. Kapsam
**Kapsamda:** kural motoru (R1-R16), HTTP API, analiz geçmişi ve H2 veritabanı, bağlantı izleme ve SSRF koruması,
web arayüzü; geri bildirim, istatistik ve isteğe bağlı yapay zekâ açıklaması (testlerde sahte LLM; gerçek
modelin açıklamasının doğruluğu sınanmaz); performans, güvenlik taraması, erişilebilirlik ve ikinci tarayıcı; kural motorunun doğruluk ölçümü
([geçerleme raporu](gecerleme.md)).

**Kapsam dışı:** Render ve Groq altyapısının kendisi.

## 3. Test seviyeleri

| Seviye | Ne sınanır | Araç | Dosya adı | Komut (`backend/` içinde) | Sayı |
|---|---|---|---|---|---|
| Unit | Tek sınıf: kurallar, sınırlar, CSV, hız sınırı, SSRF denetimi, AI Agent mantığı (sahte LLM) | JUnit 5 | `*Test.java` | `mvn test` | 374 |
| Integration | Gerçek HTTP sunucusu, gerçek H2, yerel sahte hedef sunucular | JUnit 5, `HttpClient` | `*IT.java` | `mvn verify -DskipUnitTests=true` | 93 |
| Sistem (E2E) | Gerçek tarayıcıda kullanıcı senaryoları, Page Object | Selenium, Chrome ve Firefox (headless), axe-core | `e2e/*E2EIT.java` | `mvn verify -Pe2e -DskipUnitTests=true` | 55 |
| Arayüz unit | İstemci kodu, bileşenler, analiz ve geçmiş sayfaları | Vitest, Testing Library | `frontend/test/` | `npm test` (`frontend/`) | 53 |
| AI Agent | LLM'in ürettiği 12 senaryo çalışan API'de | Java, Groq | `agent/AgentMain` | CI `ai-agent-test` | 12 senaryo |

Sayılar parametreli testlerin her değerini ayrı sayar.

## 4. Yaklaşım
- Test tasarım teknikleri: eşdeğerlik sınıfları, sınır değer analizi, karar tablosu, durum geçişi. Bkz. [test tasarımı](test-tasarimi.md).
- İzlenebilirlik otomatik denetlenir: testsiz gereksinim veya tanımsız etiket `mvn test`'i kırar (`IzlenebilirlikTest`).
- Regresyon: bulunan hata için önce onu gösteren test yazılır, sonra düzeltilir. Tüm testler her push'ta koşar.
- AI Agent'ta kalan bir senaryonun beklentisi modele sonuç gösterilmeden ikinci kez hesaplatılır; ikinci hesap uygulamayla
  uyuşursa "beklenti yanlış" sayılır ve raporda ayrıca gösterilir.
- AI Agent sonucu yardımcı kanıttır. Senaryolar her koşuda değiştiği için en fazla 2 senaryonun kalmasına izin verilir;
  deterministik testlerin yerini tutmaz.

### Kalite kapıları
CI'daki "Kalite Kapıları" ve "Frontend Build" işleri; biri kırılırsa E2E, AI Agent ve deploy çalışmaz.

| Kapı | Eşik | Komut | Son ölçüm |
|---|---|---|---|
| Kapsama (unit + integration birleşik) | satır %80, dal %70 | `mvn verify -Pquality` | %89 / %85 |
| Mutasyon (PIT): kural motoru, CSV, hız sınırı, SSRF denetimi | %80 | `mvn test-compile pitest:mutationCoverage -Pmutation` | %92 |
| Checkstyle (`backend/checkstyle.xml`, projeye özel kural seti) | 0 ihlal | `mvn verify -Pquality` | 0 |
| SpotBugs | orta ve üstü 0 bulgu (1 gerekçeli istisna) | `mvn verify -Pquality` | 0 |
| Arayüz kapsaması (`src/lib`, `src/components`, analiz ve geçmiş sayfaları) | satır %80, dal %70 | `npm run test:coverage` | %99 / %93 |

CodeQL ayrı bir iş akışıdır; bulguları GitHub Security sekmesinde gösterir ve deploy'u durdurmaz.
Durağan içerik sayfaları arayüz kapsamasına dahil değildir; E2E ile sınanır.

### Fonksiyonel olmayan testler

| Tür | Ne sınanır | Geçme ölçütü | Nasıl koşulur | Rapor |
|---|---|---|---|---|
| Performans (k6) | `POST /analyze`, geçmişe yazma dahil; 20 sanal kullanıcı, 45 sn | p95 < 300 ms, hata < %1 | `k6 run perf/analyze.js` (backend açıkken) | CI özeti, `performance-report` |
| Güvenlik (OWASP ZAP baseline) | Yerelde açılan arayüz ve API; yalnızca pasif tarama | yüksek riskli bulgu yok | CI `security-test` | CI özeti, `zap-web`, `zap-api` |
| Erişilebilirlik (axe-core) | 8 sayfa, analiz sonucu, dolu geçmiş | ciddi veya kritik ihlal yok | E2E içinde | `target/erisilebilirlik-raporu.md`, CI özeti |
| İkinci tarayıcı | Tüm E2E testleri Firefox'ta | hepsi geçer | `E2E_BROWSER=firefox mvn verify -Pe2e` | CI `e2e-test (firefox)` |

Son CI ölçümü (25.12.2026): k6 7401 istek, p95 2,5 ms, hata %0; E2E Chrome 56/56 ve Firefox 56/56; axe 0 ihlal;
ZAP yüksek riskli bulgu yok. ZAP'ın orta seviyedeki açık bulguları: `Content-Security-Policy` başlığı yok (arayüz ve API),
CORS her adrese açık (yalnızca yerel/CI; canlıda `ALLOWED_ORIGIN` ile daraltılmıştır).

Sınırlar: performans CI sunucusunda ölçülür, canlı (ücretsiz Render) süresini göstermez. ZAP baseline saldırı denemesi
yapmaz; API için yalnızca verilen adresten ulaşılanları görür. axe otomatik bulunabilen ihlalleri yakalar, elle
klavye ve ekran okuyucu denemesinin yerini tutmaz.

## 5. Ortam
- Java 21, Maven, Node 22, Chrome ve Firefox (headless). Veritabanı bellek içi H2.
- E2E için 8080 (backend, testin içinde başlar) ve 3000 (frontend) portları boş olmalı; önce `cd frontend && npm run build`.
  8080 doluysa frontend `NEXT_PUBLIC_API_URL` ile, testler `E2E_BACKEND_PORT` ile başka porta alınır.
- CI: GitHub Actions, `ubuntu-latest`. Sıra: Unit → Integration, Frontend Build ve Kalite Kapıları → E2E (iki tarayıcı), Performans ve Güvenlik → AI Agent → Deploy.
- Canlı: Render. Deploy sonrası `/health` sürümü commit ile karşılaştırılır.

## 6. Giriş ve çıkış ölçütleri
**Bir seviyeye giriş:** önceki CI adımı yeşil.

**Çıkış (canlıya alma):**
- Unit, integration ve E2E testlerinin tamamı geçer.
- AI Agent'ta en fazla 2 senaryo kalır ve beklenmedik davranış taramasında aykırılık bulunmaz.
- Her gereksinimin en az bir testi vardır.
- Kalite kapıları geçer.
- Performans, güvenlik ve erişilebilirlik ölçütleri sağlanır.
- Açık "yüksek" önem dereceli hata kaydı yoktur.

**Askıya alma:** derleme kırılırsa veya test ortamı kurulamıyorsa sonraki seviyeler koşulmaz.

## 7. Riskler

| Risk | Etki | Önlem |
|---|---|---|
| LLM yanıtı değişken, yarım veya sınıra takılıyor | CI yanlış yere kırılır | Yeniden deneme, 2 senaryoluk pay |
| E2E yavaş makinede zaman aşımına düşüyor | Yanlış hata | Açık bekleme; tekrar koşup sonucu kaydetme (bkz. hata kayıtları, H-13) |
| Alt dizgi eşleştirmesi yanlış alarm veya kaçırma üretir | Kullanıcı yanıltılır | Arayüzde uyarı; doğruluk ölçümü ve F1 eşiği ([geçerleme raporu](gecerleme.md)) |
| Ücretsiz sunucu uyur, ilk istek gecikir | Demo aksar | Sunumdan önce siteyi açmak |
| Otomatik test edilmeyen noktalar: `DB_URL` değişkeninin okunması, canlı CORS ayarı, sıkı SSRF modunda ikinci adımın reddi (parçaları ayrı ayrı test edilir) | Gözden kaçan gerileme | Deploy sonrası elle kontrol |

## 8. Teslim edilenler
Bu plan, test tasarımı, izlenebilirlik matrisi, hata kayıtları, JaCoCo raporları ve AI Agent raporu (CI çıktıları).

## 9. Sorumluluklar
Ekip üyeleri ve görev dağılımı: _doldurulacak_.
