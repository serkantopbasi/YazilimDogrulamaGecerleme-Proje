# GüvenliNet: 2. tur planı (taslak, 25.12.2026)

Dersin değerlendirme ölçütleri elimizde yok; ölçütler gelince sıra ve kapsam buna göre güncellenecek.

## Başlangıç durumu (ölçüldü)

| Konu | Durum |
|---|---|
| Unit / integration testleri | 255 / 74, hepsi geçti (yerelde) |
| Satır / dal kapsaması, unit | %51,7 / %55,7 |
| Satır / dal kapsaması, integration | %77,8 / %61,2 |
| E2E | son CI koşusunda yeşil (yerelde koşulmadı) |
| Kapsama eşiği, mutasyon testi, statik analiz | yok |
| Frontend unit testi | yok |
| Performans, güvenlik, erişilebilirlik testi | yok |
| `main` dal koruması | yok |
| AI Agent | son koşu: ilk denemede 3 senaryo kaldı, ikincide 2 (sınır 2) |
| Push edilmemiş commit | `a77c283` (AI Agent beklenen puan düzeltmesi) |
| Canlı CORS | `*` |
| Açık Dependabot PR | 14 |

## Aşama 0: Sağlamlaştır
- `a77c283` push edilir, AI Agent'ın kararlılığı CI'da izlenir.
- CORS canlı web adresine daraltılır. README'ye R12 eklenir.
- Dependabot PR'ları ayıklanır: küçük güncellemeler alınır, büyük sürüm atlamaları (TypeScript 7, JUnit 6) ayrıca denenir.
- **Bitti:** pipeline ilk denemede yeşil, canlı sürüm son commit.

## Aşama 1: Doğrulama dokümanları
- Test planı: kapsam, test seviyeleri, ortam, giriş/çıkış ölçütleri, riskler.
- Test tasarımı: eşdeğerlik sınıfları, sınır değer, karar tablosu (R5-R8), durum geçişi (bağlantı izleme).
- İzlenebilirlik matrisi: gereksinim → test. Testsiz gereksinim kalırsa CI kırılır.
- Hata kayıtları: geçmişte bulunan gerçek hatalar GitHub Issues'a işlenir (adım, beklenen, gerçekleşen, düzelten commit).
- **Bitti:** her gereksinim en az bir teste bağlı.

## Aşama 2: Kalite kapıları
- PIT mutasyon testi, hedef: kural motorunda en az %80 mutasyon skoru.
- JaCoCo eşiği: unit + integration birleşik satır %80, dal %70. Altında build kırılır.
- SpotBugs, Checkstyle, CodeQL.
- Frontend unit testleri (Vitest).
- Dal koruması ve PR ile çalışma.
- **Bitti:** eşiklerin altındaki kod `main`'e giremez.

## Aşama 3: Fonksiyonel olmayan testler
- Performans (k6): yerel sunucuda `/analyze` için p95 < 300 ms, hata oranı < %1.
- Güvenlik (OWASP ZAP baseline): yüksek seviyeli bulgu yok.
- Erişilebilirlik (axe): ciddi ihlal yok.
- E2E ikinci tarayıcıda (Firefox).
- **Bitti:** dördü de CI'da rapor üretir.

## Aşama 4: Geçerleme (model ne kadar doğru?)
- Etiketli veri kümesi: en az 200 mesaj (dolandırıcılık / güvenli), kişisel bilgiler silinmiş.
- Kesinlik, duyarlılık, F1 ve karışıklık matrisi CI'da hesaplanır.
- Kurallar bir geliştirme kümesiyle iyileştirilir, sonuç ayrı tutulan test kümesinde ölçülür.
- **Bitti:** önce/sonra tablosu var. Hedef değer ilk ölçümden sonra konur.

## Aşama 5: Ürün özellikleri
- "Bu sonuç yanlış" geri bildirimi (veri kümesine aday üretir).
- İstatistik sayfası (hangi kural kaç kez tetiklendi).
- İsteğe bağlı: LLM ile "neden riskli" açıklaması; puan kural tabanlı kalır.
- **Bitti:** her özellik için unit, integration ve E2E testi, güncel gereksinim.

## Aşama 6: Teslim
- Test sonuç raporu, demo senaryosu, sunum, 3-5 kişiyle kullanılabilirlik denemesi.

## Ekibin yapacakları
- Ödev yönergesi / puanlama ölçütleri, teslim tarihi, ekipteki kişi sayısı.
- Veri kümesi için gerçek örnek mesaj toplamak.
- Kullanılabilirlik denemesini yapmak.
- Render panelinde gereken ayarlar ve dal koruması onayı.
