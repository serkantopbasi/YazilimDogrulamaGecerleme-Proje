# GüvenliNet Test Sonuç Raporu

**Sınanan sürüm:** açık tema, üç seviyeli yarışma ve AI Agent davranış taraması dahil. **Tarih:** 02.01.2027.
**Kaynak:** yerel ölçüm; Firefox sonuçları PR #30 CI koşusundan, performans ve güvenlik sayıları CI koşusu 52252693263'ten (28.12.2026).
İlgili: [test planı](test-plani.md), [test tasarımı](test-tasarimi.md), [izlenebilirlik](izlenebilirlik.md),
[hata kayıtları](hata-kayitlari.md), [geçerleme raporu](gecerleme.md).

## 1. Sonuç
Test planındaki çıkış ölçütleri sağlandı: tüm testler geçti, kalite kapıları aşıldı, açık "yüksek" önemli hata yok.
Ürün, gereksinimlerde yazılan davranışı gösteriyor (doğrulama). Dolandırıcılığı yakalama başarısı ise **sınırlı**
(geçerleme): ayrılan sınama kümesinde dolandırıcılık mesajlarının yaklaşık yarısı kaçıyor.

## 2. Test seviyeleri

| Seviye | Koşulan | Geçen | Kalan |
|---|---|---|---|
| Unit (JUnit 5) | 373 | 373 | 0 |
| Integration (HTTP + H2) | 95 | 95 | 0 |
| Sistem, Chrome (Selenium) | 55 | 55 | 0 |
| Sistem, Firefox (Selenium) | 55 | 55 | 0 |
| Arayüz (Vitest) | 54 | 54 | 0 |
| AI Agent (LLM senaryoları) | 12 | 12 | 0 |
| AI Agent (beklenmedik davranış denetimi) | 77 | 77 | 0 |

## 3. Kalite ölçümleri

| Ölçüm | Eşik | Sonuç |
|---|---|---|
| Satır kapsaması (unit + integration) | %80 | %88,5 (1066/1204) |
| Dal kapsaması (unit + integration) | %70 | %83,8 (539/643) |
| Arayüz kapsaması, satır / dal | %80 / %70 | %99,7 / %93,8 |
| Mutasyon skoru (PIT) | %80 | %92 (212/231) |
| Checkstyle, SpotBugs | 0 | 0 |
| CodeQL açık uyarı | - | 0 |

## 4. Fonksiyonel olmayan testler

| Tür | Ölçüt | Sonuç |
|---|---|---|
| Performans (k6, 20 kullanıcı, 45 sn) | p95 < 300 ms, hata < %1 | p95 2,3 ms, hata %0, 7402 istek |
| Güvenlik (ZAP baseline) | yüksek riskli bulgu yok | yok |
| Erişilebilirlik (axe-core) | ciddi ihlal yok | ihlal yok |
| İkinci tarayıcı | tüm sistem testleri | Firefox'ta hepsi geçti |

ZAP'ın orta seviyedeki açık bulguları: `Content-Security-Policy` başlığı yok (arayüz ve API); CORS her adrese açık
(yalnızca CI ortamı, canlıda daraltılmış). Performans CI sunucusunda ölçüldü; canlı sunucunun süresi değildir.

## 5. Geçerleme

| Sınama kümesi (100 mesaj) | Kesinlik | Duyarlılık | F1 |
|---|---|---|---|
| İlk kurallar (R1-R11) | 0,75 | 0,30 | 0,43 |
| İyileştirilmiş kurallar | 0,87 | 0,54 | 0,67 |

Veri kurgudur ve kuralları bilen biri tarafından yazılmıştır; gerçek başarı bundan düşük olabilir.

Aynı kümede bir dil modeli (iki koşu) F1 0,95 ve 0,94 aldı; ayrıntı ve sınırlar [geçerleme raporunda](gecerleme.md).

## 6. Bulunan hatalar
16 kayıt: 15 kapalı, 1 açık. Açık olan H-13 (düşük önem): yerelde bir kez görülen E2E zaman aşımı, kök neden
belirlenemedi. Öne çıkanlar:
- **H-02:** istek sınırı yerel testlerde geçiyor ama canlıda işlemiyordu. Ders: ortama bağlı davranış canlıda da denenmeli.
- **H-03, H-16:** uzun girdide düzenli ifade kaynaklı çökme, iki ayrı yerde. Ders: her yeni kalıp uzun girdiyle sınanmalı.
- **H-05:** büyük harfle yazılan bağlantı tespitten kaçıyordu (Türkçe küçük harf dönüşümü).

## 7. Sınanmayanlar ve kalan riskler
- Yapay zekâ açıklaması otomatik testlerde sahte modelle sınanır. Canlıda gerçek modelle bir kez elle denendi
  (28.12.2026, Türkçe açıklama döndü); açıklamaların doğruluğu sistematik olarak ölçülmedi.
- AI Agent sonucu koşudan koşuya değişir; model beklenen puanı bazen yanlış hesaplar. Beklenmedik davranış taraması
  modelden bağımsızdır; eksik test önerileri ise doğrulanmamış bilgi amaçlıdır.
- Canlı ortamda yük testi yapılmadı. Geçmiş ve bildirimler sunucu yeniden başlayınca silinir.
- `main` dalı korumalı değildir: kapılar canlıya çıkışı durdurur, birleştirmeyi durdurmaz.
- Kullanılabilirlik denemesi henüz yapılmadı ([deneme formu](kullanilabilirlik.md)).
