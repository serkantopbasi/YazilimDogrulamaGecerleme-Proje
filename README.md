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
```

> Not: Masaüstü iCloud ile senkronsa `frontend/node_modules` klasörü `node_modules.nosync` içine kurulup symlink ile bağlanmalı, aksi halde araçlar çok yavaşlar.
