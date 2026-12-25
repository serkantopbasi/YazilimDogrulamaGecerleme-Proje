# Sunum demo senaryosu

Süre: yaklaşık 5 dakika. Canlı adres: `https://guvenlinet-web.onrender.com` (ücretsiz plan ilk istekte uyanması için ~30 sn gerekebilir; sunumdan önce bir kez aç).

1. **Pipeline (1 dk):** GitHub Actions sayfasında yeşil zinciri göster: Unit → Integration → E2E, performans, güvenlik → AI Agent → Deploy. AI Agent job'ının Summary sayfasında 3 bölümlü raporu aç.
2. **Ana sayfa ve Analiz (1 dk):** Ana sayfadaki tanıtımı göster, "Hemen analiz et" ile geçiş yap. "Ödül mesajı" örneğini seç, Analiz et. Beklenen: 80/100, Yüksek risk, R1 + R2 + R3.
3. **Kural çeşitliliği (1 dk):** "Marka taklidi" (30, Orta, R10) ve "Sahte kargo" (60, Yüksek, R3 + R4 + R6) örneklerini dene. "Zararsız mesaj" 0/100 verir.
4. **İşaretleme ve rapor (30 sn):** Sonuçta mesajın üzerindeki işaretli ifadeleri göster. "Bağlantıların hedefini de kontrol et" düğmesini, ardından "Raporu yazdır / PDF olarak kaydet" düğmesini dene.
4b. **Bağlantı izleme (30 sn):** Analiz sayfasının altındaki "Bağlantı nereye gidiyor?" kartına kısaltılmış bir bağlantı yapıştır, düğmeye bas. Zinciri ve gerçek hedefi göster. Vurgu: bağlantı kullanıcının hesabından bağımsız, sunucuda izlenir; iç ağ adresleri engellenir.
5. **Geçmiş (30 sn):** Geçmiş sayfasında yapılan analizleri göster; herkesin yalnızca kendi tarayıcısındaki geçmişi gördüğünü ve mesajın yalnızca ilk 80 karakterinin saklandığını anlat. Arama, seviye süzgeci, tek kayıt silme, CSV indirme ve temizle butonunu göster.
5b. **Rehber ve Test et (30 sn):** Rehber sayfasındaki "Başıma gelirse" adımlarını göster; Test et'te bir iki soru cevapla. 7. soru kural tabanlı analizin yanlış alarm verebildiğini gösterir.
6. **Nasıl çalışır / Proje (30 sn):** Kural tablosunu ve CI/CD akışını göster.
7. **Test piramidi (1 dk):** 329 unit, 85 integration, 56 E2E (Chrome ve Firefox) ve 42 arayüz testi; kapsama raporu (`backend/target/site/jacoco/index.html`).

Ekran görüntüleri sunumdan hemen önce canlı siteden alınmalı.
