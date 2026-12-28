# GüvenliNet

[![CI/CD](https://github.com/serkantopbasi/YazilimDogrulamaGecerleme-Proje/actions/workflows/ci.yml/badge.svg)](https://github.com/serkantopbasi/YazilimDogrulamaGecerleme-Proje/actions/workflows/ci.yml)

Şüpheli mesaj veya bağlantıyı analiz edip risk puanı (0-100) ve gerekçeleri gösteren web uygulaması.
Yazılım Doğrulama ve Geçerleme dersi projesi. Eğitim amaçlıdır, kesin dolandırıcılık kararı vermez.

- `backend/` Java 21, Maven, JUnit 5, Selenium
- `perf/` k6 yük testi
- `frontend/` Next.js
- `.github/workflows/` CI/CD pipeline

## Çalıştırma

```bash
# Backend (http://localhost:8080)
cd backend && mvn compile exec:java -Dexec.mainClass=com.yazilimdogrulama.Main

# Frontend (http://localhost:3000)
cd frontend && npm install && npm run dev
```

## Testler

```bash
cd backend
mvn test                          # unit testler
mvn verify -DskipUnitTests=true   # integration testler
mvn verify -Pe2e -DskipUnitTests=true  # Selenium E2E (once: cd ../frontend && npm run build)
```

```bash
cd backend
E2E_BROWSER=firefox mvn verify -Pe2e -DskipUnitTests=true  # E2E Firefox'ta
k6 run ../perf/analyze.js                              # yük testi (backend açıkken)
mvn verify -Pquality                                   # Checkstyle, SpotBugs, birleşik kapsama eşiği
mvn test-compile pitest:mutationCoverage -Pmutation    # mutasyon testi
cd ../frontend && npm run test:coverage                # arayüz unit testleri
```

İsteğe bağlı ayarlar (backend ortam değişkenleri; repoya yazılmaz):
`GROQ_API_KEY` yapay zekâ açıklamasını açar, `FEEDBACK_TOKEN` bildirimleri dışa aktarmayı açar:

```bash
curl -H "X-Admin-Token: $FEEDBACK_TOKEN" https://guvenlinet-api.onrender.com/feedback/export
```

Bildirimler ve geçmiş, `DB_URL` verilmedikçe bellekte tutulur; sunucu yeniden başlayınca silinir.

Dokümanlar: [test planı](docs/test-plani.md), [test tasarımı](docs/test-tasarimi.md),
[izlenebilirlik matrisi](docs/izlenebilirlik.md), [hata kayıtları](docs/hata-kayitlari.md).
Yeni test veya gereksinim ekleyince matrisi güncelle: `mvn test -Dtraceability.update=true`.

Kod kapsama raporu (JaCoCo): `mvn verify` sonrası `backend/target/site/jacoco/index.html` (unit) ve
`backend/target/site/jacoco-it/index.html` (integration). CI'da `jacoco-unit` ve `jacoco-integration` artifact'ları olarak yüklenir.
Son yerel ölçüm (unit + integration birleşik): satır kapsama %89, dal kapsama %85; kural motorunda mutasyon skoru %92.

Geçerleme (kurgu veriyle, ayrıntı: [geçerleme raporu](docs/gecerleme.md)): sınama kümesinde F1 0,43 → 0,67.

## Mimari

```mermaid
flowchart LR
    K[Kullanıcı] --> F["Next.js frontend<br/>Analiz · Geçmiş · Nasıl çalışır · Rehber · Test et · Proje"]
    F -- "POST /analyze" --> B["Java backend (HttpServer)"]
    F -- "GET/DELETE /history, /history/{id}, /history/csv" --> B
    F -- "POST /trace" --> B
    B --> R["RiskAnalyzer<br/>kurallar R1-R16"]
    B --> H[("H2 veritabanı<br/>analyses")]
    A["AI Agent (Groq LLM)"] -- "senaryo üretir, çalıştırır" --> B
```

## CI/CD akışı

Commit → Unit → Integration + Frontend Build + Kalite Kapıları → E2E (Chrome ve Firefox), Performans (k6), Güvenlik (ZAP) → AI Agent → Deploy (Render).
Bağımlılıklar Dependabot ile haftalık güncellenir (`.github/dependabot.yml`).

## Canlıya alma (Render)

`render.yaml` iki ücretsiz servis tanımlar: `guvenlinet-api` (Docker, Java 21) ve `guvenlinet-web` (Next.js).
Otomatik deploy kapalıdır. Deploy'u CI'daki `deploy` job'ı, yalnızca tüm testler yeşilse Render Deploy Hook'ları
ile tetikler ve `/health` yanıtındaki `version` alanının bu commit ile eşleştiğini doğrular.
API, tarayıcıdan yalnızca `ALLOWED_ORIGIN` adresine izin verir (`render.yaml` içinde canlı web adresi; yerelde tanımsızsa `*`).
Gerekli GitHub Secret'ları: `RENDER_DEPLOY_HOOK_API`, `RENDER_DEPLOY_HOOK_WEB`, `GROQ_API_KEY`.
