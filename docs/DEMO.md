# Sunum demo senaryosu

Süre: yaklaşık 6 dakika. Canlı adres: `https://guvenlinet-web.onrender.com`

## Sunumdan önce
- Siteyi aç ve bir analiz yap: ücretsiz sunucu ilk istekte ~30-60 sn'de uyanır.
- İnternet kesilirse diye analiz sonucu, Actions sayfası ve rapor özetlerinin ekran görüntüsünü al.

Slaytlar: <https://claude.ai/artifact/UYqkPSrW7WP48RvLDCmCj3> (Share › Export ile PDF veya PowerPoint).

## Akış
1. **Analiz (1 dk):** "Ödül mesajı" örneği → Analiz et. Beklenen: 80/100, Yüksek risk, R1 + R2 + R3. İşaretli ifadeleri göster.
2. **Sistemin sınırı (30 sn):** Kutuya `Doğum günün kutlu olsun, hediyeni yarın getiriyorum` yaz → Orta risk (30).
   Kural tabanlı analizin yanlış alarmıdır. "Bu sonuç yanlış" → "Güvenli" ile bildir.
3. **Test et (45 sn):** "Zor" seviyeden bir iki soru çöz; "Bu soruda kurallar yanılıyor" uyarısını göster.
4. **Nasıl çalışır (1 dk):** "Ne kadar doğru?" bölümü ve yapay zekâ karşılaştırması: model daha çok yakalıyor, kurallar
   tekrarlanabilir ve açıklanabilir.
5. **Geçmiş ve İstatistik (30 sn):** Arama ve süzgeç; İstatistik'te tetiklenen kurallar.
6. **Pipeline (1,5 dk):** GitHub Actions'ta yeşil zincir: Unit → Integration ve kalite kapıları → E2E (Chrome, Firefox),
   performans, güvenlik → AI Agent → Deploy. AI Agent raporunda senaryoları, davranış taramasını ve eksik test önerilerini aç.
7. **Sonuç (30 sn):** [Test sonuç raporu](test-sonuc-raporu.md): ne sınandı, ne sınanmadı.

## Gelebilecek sorular
- **"Ne kadar doğru?"** Sınama kümesinde duyarlılık 0,54, kesinlik 0,87; veri kurgu. 0,87 F1 geliştirme kümesidir, onu söyleme.
- **"Doğrulama ile geçerleme farkı?"** Birincisi gereksinime uygunluk (testler), ikincisi işe yararlık (F1, deneme).
- **"Kapsama yüksek, o halde hatasız mı?"** Hayır. H-02 tüm testler geçerken canlıda vardı.
- **"Neden LLM puan vermiyor?"** Yakalamada model daha iyi (F1 0,95'e karşı 0,67); ama iki koşuda 100 mesajın 3'ünde
  karar değişti. Puan aynı girdide aynı olmalı, gerekçesi görünmeli ve sınanabilmeli.
