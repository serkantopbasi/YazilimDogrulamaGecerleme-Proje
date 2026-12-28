# Sunum demo senaryosu

Süre: yaklaşık 6 dakika. Canlı adres: `https://guvenlinet-web.onrender.com`

## Sunumdan önce
- Siteyi aç ve bir analiz yap: ücretsiz sunucu ilk istekte ~30-60 sn'de uyanır.
- Açıklama gösterilecekse Render'da `GROQ_API_KEY` tanımlı olmalı ve bir kez denenmeli; tanımlı değilse 5. adımı atla.
- İnternet kesilirse diye analiz sonucu, Actions sayfası ve rapor özetlerinin ekran görüntüsünü al.

Slaytlar: <https://claude.ai/artifact/UYqkPSrW7WP48RvLDCmCj3> (Share › Export ile PDF veya PowerPoint).

## Akış
1. **Analiz (1 dk):** "Ödül mesajı" örneği → Analiz et. Beklenen: 80/100, Yüksek risk, R1 + R2 + R3. İşaretli ifadeleri göster.
2. **Farklı kalıplar (1 dk):** "Sahte kiralık ilan" (80, R4 + R7 + R13), "Marka taklidi" (30, R10), "Zararsız mesaj" (0).
3. **Sistemin sınırı (30 sn):** Kutuya `Doğum günün kutlu olsun, hediyeni yarın getiriyorum` yaz → Orta risk (30).
   Kural tabanlı analizin yanlış alarmıdır. "Bu sonuç yanlış" → "Güvenli" ile bildir.
4. **Geçmiş ve İstatistik (45 sn):** Arama ve süzgeç; İstatistik'te tetiklenen kurallar. Geçmiş tarayıcıya özeldir.
5. **Yapay zekâ açıklaması (30 sn, isteğe bağlı):** "Neden riskli?" düğmesi. Puanı kurallar belirler, model yalnızca anlatır.
6. **Pipeline (1,5 dk):** GitHub Actions'ta yeşil zincir: Unit → Integration ve kalite kapıları → E2E (Chrome, Firefox),
   performans, güvenlik → AI Agent → Deploy. AI Agent raporunu ve geçerleme tablosunu aç.
7. **Sonuç (30 sn):** [Test sonuç raporu](test-sonuc-raporu.md): ne sınandı, ne sınanmadı.

## Gelebilecek sorular
- **"Ne kadar doğru?"** Sınama kümesinde duyarlılık 0,54, kesinlik 0,87; veri kurgu. 0,87 F1 geliştirme kümesidir, onu söyleme.
- **"Doğrulama ile geçerleme farkı?"** Birincisi gereksinime uygunluk (testler), ikincisi işe yararlık (F1, deneme).
- **"Kapsama yüksek, o halde hatasız mı?"** Hayır. H-02 tüm testler geçerken canlıda vardı.
- **"Neden LLM puan vermiyor?"** Aynı girdi aynı sonucu vermeli ve sınanabilmeli.
