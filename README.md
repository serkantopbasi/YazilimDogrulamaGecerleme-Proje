# GüvenliNet

Şüpheli mesaj veya bağlantıyı analiz edip risk puanı (0-100) ve gerekçeleri gösteren web uygulaması.
Yazılım Doğrulama ve Geçerleme dersi projesi. Eğitim amaçlıdır, kesin dolandırıcılık kararı vermez.

- `backend/` Java 21, Maven, JUnit 5, Selenium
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


## Canlıya alma (Render)

`render.yaml` iki ücretsiz servis tanımlar: `guvenlinet-api` (Docker, Java 21) ve `guvenlinet-web` (Next.js).
Otomatik deploy kapalıdır. Deploy'u CI'daki `deploy` job'ı, yalnızca tüm testler yeşilse Render Deploy Hook'ları
ile tetikler ve `/health` yanıtındaki `version` alanının bu commit ile eşleştiğini doğrular.
Gerekli GitHub Secret'ları: `RENDER_DEPLOY_HOOK_API`, `RENDER_DEPLOY_HOOK_WEB`, `GROQ_API_KEY`.
