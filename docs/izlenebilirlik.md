# İzlenebilirlik matrisi

Bu dosya testlerdeki `@Tag` etiketlerinden üretilir, elle düzenlenmez: `mvn test -Dtraceability.update=true`.

| Kimlik | Gereksinim | Unit | Integration | E2E |
|---|---|---|---|---|
| G-05 | Sistem, kullanıcının verdiği Türkçe metni (mesaj veya bağlantı) analiz… | RiskAnalyzerTest.buyukHarfVeTurkceKarakterlerdeAyniSonuc<br>YeniKurallarTest.r5TurkceBuyukI | - | - |
| R1 | Ödül iddiası (+30): metinde "kazandınız", "ödül", "çekiliş" veya "hedi… | AnahtarKelimeTest.r1 | - | - |
| R2 | istisnası: metinde "paylaşmayın", "söylemeyin", "vermeyin", "hiçbir za… | AnahtarKelimeTest.r2<br>GecerlemeKurallariTest.baglantiVarsaUyariCumlesiSusturamaz<br>GecerlemeKurallariTest.uyariMesajiKartKuraliniSusturur | - | - |
| R3 | Acele ettirme (+15): "hemen", "acil", "son dakika", "askıya" veya "24… | AnahtarKelimeTest.r3 | - | - |
| R4 | Şüpheli bağlantı (+25): riskli uzantılı alan adı (.xyz, .top, .click,… | AnahtarKelimeTest.r4<br>GirdiSinirlariTest.baglantiSayilmaz<br>GirdiSinirlariTest.semasizAlanAdiAyrilir<br>SuspiciousLinkRuleTest | - | - |
| R5 | IBAN/hesap numarası isteme (+30): "iban", "hesap numara" veya "hesap n… | AnahtarKelimeTest.r5HerTalepFiili<br>YeniKurallarTest.r5Negatif<br>YeniKurallarTest.r5Pozitif<br>YeniKurallarTest.r5TurkceBuyukI | - | - |
| R6 | Sahte kargo bildirimi (+20): üç grubun her birinden en az biri geçerse… | YeniKurallarTest.r6Negatif<br>YeniKurallarTest.r6Pozitif | - | GuvenliNetE2EIT.sahteKargoOrnegiYuksekRisk |
| R7 | Sahte kiralık/satılık ilan (+25): "kiralık" veya "satılık" VE ("kapora… | AnahtarKelimeTest.r7HerOdemeIfadesi<br>YeniKurallarTest.r7Negatif<br>YeniKurallarTest.r7Pozitif | - | GuvenliNetE2EIT.sahteKiralikIlanYuksekRisk |
| R8 | Sahte iş ilanı (+25): ("iş ilanı", "iş fırsatı", "evden çalış", "ek ge… | AnahtarKelimeTest.r8HerIlanIfadesi<br>AnahtarKelimeTest.r8HerUcretIfadesi<br>YeniKurallarTest.r8Negatif<br>YeniKurallarTest.r8Pozitif | - | GuvenliNetE2EIT.sahteIsIlaniYuksekRisk |
| R9 | Yatırım ve kolay para vaadi (+30): "garantili kazanç", "garantili geti… | AnahtarKelimeTest.r9<br>GecerlemeKurallariTest.genisletilmisKazancVaadi<br>YeniKurallarTest.r9Negatif<br>YeniKurallarTest.r9Pozitif | - | GuvenliNetE2EIT.yatirimOrnegiYuksekRisk |
| R10 | Marka taklidi alan adı (+30): bağlantının alan adı (a) rakamla taklit… | BrandImpersonationRuleTest<br>YeniKurallarTest.r10Puani | - | GuvenliNetE2EIT.markaTaklidiOrnegiOrtaRisk |
| R11 | Kısaltılmış bağlantı + acele birleşimi (+20): metinde kısaltılmış bağl… | ShortLinkUrgencyRuleTest<br>YeniKurallarTest.r11Negatif<br>YeniKurallarTest.r11Pozitif | - | GuvenliNetE2EIT.kisaltilmisBaglantiVeAceleYuksekRisk |
| R13 | Para veya ön ücret isteme (+30): "yatırmanız", "yatırmalısınız", "yatı… | GecerlemeKurallariTest.paraIsteme<br>GecerlemeKurallariTest.paraIstemeyen | - | - |
| R14 | Tehdit ve korkutma (+20): "icra", "haciz", "yakalama kararı", "terör",… | GecerlemeKurallariTest.tehditTekBasinaDusukBaglantiylaOrta | - | - |
| R15 | Doğrulama kodu isteme (+35): ("kod", "haneli") VE ("bize iletin", "söy… | GecerlemeKurallariTest.kodGonderenMesajKodIstemiyor<br>GecerlemeKurallariTest.kodIsteme | - | - |
| R16 | İşlem sözcüklü alan adı (+30): bağlantının alan adı tire içerir VE "od… | GecerlemeKurallariTest.islemSozcukluAlanAdi<br>GecerlemeKurallariTest.islemSozcukluHedefSuphelidir | - | - |
| G-01 | Kurallar R1-R11 ve R13-R16 sırasıyla işlenir; signals bu sırayla döner… | YeniKurallarTest.varsayilanKuralSayisi | - | - |
| G-02 | yani tek bir işaret YUKSEK seviyeye ulaşmaz (YUKSEK için en az iki işa… | AnahtarKelimeTest.tekKuralEnFazla35<br>YeniKurallarTest.tekIsaretYuksekOlmaz | - | - |
| G-03 | Aynı kural bir metinde birden çok kez eşleşse bile puanı bir kez eklen… | RiskAnalyzerTest.ayniKuralBirdenFazlaKezGecseBirKezSayilir | - | - |
| G-04 | Toplam puan en fazla 100 olur. | HighlightTest.sinyalEklenincePuanYuzuGecmez<br>RiskAnalyzerTest.puanYuzuAsmaz<br>YeniKurallarTest.tumKurallarYuzuAsmaz | - | - |
| G-06 | Metin en fazla 5000 karakterdir; 5001 ve üzeri 400 döner. Arayüz sayac… | GirdiSinirlariTest.sinirUstuMetinReddedilir<br>GirdiSinirlariTest.sinirdakiMetinKabulEdilir<br>GirdiSinirlariTest.tekrarliGirdiCokertmez | GirdiKosullariIT.uzunMetin400 | GuvenliNetE2EIT.karakterSayaciGuncellenir<br>GuvenliNetE2EIT.uzunMetinAnalizEdilemez |
| G-07 | Bağlantılar büyük harfle ("BIT.LY") veya tireye benzeyen farklı bir ka… | GirdiSinirlariTest.buyukHarfVeFarkliTireGizlemez<br>GirdiSinirlariTest.buyukHarfliBaglantiIsaretlenir | - | - |
| G-08 | Bağlantıdan hemen sonra gelen noktalama (".", ",", ")" vb.) alan adını… | GirdiSinirlariTest.sondakiNoktalamaSonucuDegistirmez | - | - |
| G-09 | /analyze ve /trace istek gövdesi en fazla 64 KB'tır; aşılırsa 413 döne… | - | GirdiKosullariIT.buyukGovde413 | - |
| G-10 | `text` ve `url` metin, `followLinks` true/false olmalıdır; başka tipte… | - | GirdiKosullariIT.yanlisTip400 | - |
| G-11 | /health, /analyze ve /trace yalnızca tam adresle çalışır; "/analyzeXYZ… | - | GirdiKosullariIT.tanimsizAdres404 | - |
| G-12 | /analyze için IP başına dakikada en fazla 120 istek; aşılırsa 429. | RateLimiterTest | GereksinimKapsamIT.varsayilanIstekSinirlari<br>GirdiKosullariIT.analizSiniri429<br>GirdiKosullariIT.sinirGercekIstemciyeGoreIsler | - |
| G-13 | Beklenmeyen sunucu hatasında 500 ve genel bir {"error"} döner; iç hata… | - | GirdiKosullariIT.beklenmeyenHata500 | - |
| G-14 | POST /analyze yanıtında ayrıca `highlights` ({start, end, ruleIds}: öz… | HighlightTest.ayniBaglantiBirKezListelenir<br>HighlightTest.ayniIfadeninHerGecisiIsaretlenir<br>HighlightTest.baglantilarNoktalamaOlmadanVeBuyukKucukHarfKorunarakListelenir<br>HighlightTest.cakisanAraliklarBirlesirVeKurallarToplanir<br>HighlightTest.eslesenIfadelerOzgunYazimlaIsaretlenir<br>HighlightTest.zararsizMetindeIsaretYoktur | - | BaglantiIzlemeE2EIT.riskliIfadelerIsaretlenir |
| R12 | bir kez eklenir; toplam yine en fazla 100. Bu istekler izleme sınırına… | GecerlemeKurallariTest.islemSozcukluHedefSuphelidir<br>HighlightTest.supheliHedefDenetimi | GereksinimKapsamIT.baglantiIzlemeliAnalizinSinirlari<br>TraceEndpointIT.baglantiIzlemeliAnalizSinirlidir<br>TraceEndpointIT.supheliHedefeGidenBaglantiR12Ekler<br>TraceEndpointIT.supheliOlmayanHedefPuaniDegistirmez | BaglantiIzlemeE2EIT.baglantiHedefiKontrolEdilir |
| G-15 | followLinks verilmezse hiçbir bağlantı açılmaz; sonuç deterministiktir… | - | GereksinimKapsamIT.followLinksYoksaBaglantiAcilmaz | - |
| G-16 | Arayüzde sonuç, işaretli mesajla birlikte yazdırılabilir / PDF olarak… | - | - | BaglantiIzlemeE2EIT.raporYazdirilir |
| G-17 | 0-29 DUSUK, 30-59 ORTA, 60-100 YUKSEK. | RiskLevelTest | - | - |
| G-18 | POST /analyze, gövde: {"text": "..."} -> 200 {score, level, reasons, s… | RiskAnalyzerTest.sinyallerKuralKimligiGerekceVePuaniIcerir | AnalyzeEndpointIT.supheliMesajYuksekRiskDoner | GuvenliNetE2EIT.dolandiricilikMesajiYuksekRisk |
| G-19 | Metin boş, eksik veya JSON geçersizse 400 ve {"error": "..."}. | RiskAnalyzerTest.bosVeNullMetinHataFirlatir | AnalyzeEndpointIT.bosMetinde400Doner<br>AnalyzeEndpointIT.gecersizJsondaVeyaMetinYoksa400Doner | GuvenliNetE2EIT.bosMesajHataGosterir |
| G-20 | GET /analyze -> 405. | - | AnalyzeEndpointIT.getIleAnalyzeCagrilirsa405Doner | - |
| G-21 | Her başarılı analiz H2 veritabanındaki `analyses` tablosuna kaydedilir… | HistoryRepositoryTest.kaydedilenAnalizGeriOkunur<br>HistoryRepositoryTest.ozetEnFazla80Karakter<br>HistoryRepositoryTest.ozetteSatirSonlariVeFazlaBosluklarTekBoslugaIner<br>HistoryRepositoryTest.uzunMetinVeritabaninaYalnizcaOzetOlarakYazilir | GereksinimKapsamIT.baglantiIzlemeliAnalizinSinirlari<br>HistoryEndpointIT.analizYapilincaGecmiseKaydedilir<br>HistoryEndpointIT.gecmisteTamMetinDegilIlk80KarakterVardir<br>HistoryEndpointIT.hataliIstekGecmiseYazilmaz | SiteGezintiE2EIT.analizGecmiseDuser |
| G-22 | Geçmiş tarayıcıya özeldir: arayüz rastgele bir UUID üretir ve `X-Clien… | HistoryRepositoryTest.herIstemciYalnizcaKendiKaydiniGorur<br>HistoryRepositoryTest.temizlemeBaskasininKaydiniSilmez | HistoryEndpointIT.baskasiGecmisimiGoremez<br>HistoryEndpointIT.baskasiGecmisimiSilemez<br>HistoryEndpointIT.kimliksizVeyaGecersizKimlikliAnalizKaydedilmez | SiteGezintiE2EIT.gecmisTarayiciyaOzeldir |
| G-23 | GET /history -> 200, o istemcinin en yeni başta en fazla 50 kaydı: [{i… | HistoryRepositoryTest.enYeniKayitBastaGelir<br>HistoryRepositoryTest.limitKadarKayitDoner | GereksinimKapsamIT.gecmisEnFazla50Kayit<br>HistoryEndpointIT.baslangictaGecmisBos<br>HistoryEndpointIT.enYeniAnalizListeninBasindadir | - |
| G-24 | DELETE /history -> 204, yalnızca o istemcinin geçmişini siler. Diğer y… | HistoryRepositoryTest.temizleTumKayitlariSiler | HistoryEndpointIT.deleteGecmisiTemizler<br>HistoryEndpointIT.desteklenmeyenYontemde405Doner | - |
| G-25 | DELETE /history/{id} -> 204, yalnızca o istemciye ait tek kaydı siler.… | HistoryRepositoryTest.baskasininKaydiTekTekDeSilinemez<br>HistoryRepositoryTest.tekKayitSilinirDigerleriKalir | GereksinimKapsamIT.gecmisAltYollari<br>HistoryEndpointIT.baskasininKaydiniSilmeDenemesi404DonerVeKayitKalir<br>HistoryEndpointIT.gecersizAltYolGecmisiSilmez<br>HistoryEndpointIT.tekKayitSilinir | SiteGezintiE2EIT.gecmistenTekKayitSilinir |
| G-26 | GET /history/csv -> 200 `text/csv`, o istemcinin en fazla 50 kaydı (Ta… | HistoryCsvTest | GereksinimKapsamIT.gecmisAltYollari<br>HistoryEndpointIT.csvYalnizcaKendiKayitlariniIcerir | - |
| G-27 | Geçmiş sayfasında mesaj özeti içinde arama (büyük/küçük harf ve ı/i fa… | - | - | SiteGezintiE2EIT.gecmisteAramaVeSuzgec |
| G-28 | Veritabanı adresi `DB_URL` ortam değişkeniyle verilir (ör. jdbc:h2:fil… | HistoryRepositoryTest.ayniVeritabaniTekrarAcilincaKayitlarKorunur | - | - |
| G-29 | Kullanıcı bir bağlantıyı yapıştırıp düğmeye basarsa bağlantı **sunucud… | - | LinkTracerIT.goreliLocationBasligiCozulur<br>LinkTracerIT.yonlendirmeZinciriAdimAdimIzlenir | BaglantiIzlemeE2EIT.mesajdakiBaglantiAlinir<br>BaglantiIzlemeE2EIT.yonlendirmeZinciriGorunur |
| G-30 | POST /trace, gövde: {"url": "..."} -> 200 {hops, finalUrl, finalHost,… | UrlGuardTest.semasizAdresHttpsOlarakTamamlanir | LinkTracerIT.yonlendirmesizBaglantiTekAdimdirVeTamamDoner<br>TraceEndpointIT.zinciriVeSonHedefiDoner | - |
| G-31 | `hostChanged`: son alan adı ilk alan adından farklıysa true ("www." fa… | - | LinkTracerIT.sonAlanAdiFarkliysaHostChangedTrueDoner<br>LinkTracerIT.wwwFarkiAlanAdiDegisikligiSayilmaz | - |
| G-32 | `outcome`: TAMAM, ADIM_SINIRI (8 adım), DONGU, GUVENSIZ (zincirin sonr… | - | LinkTracerIT.donguTespitEdilir<br>LinkTracerIT.ulasilamayanAdresULASILAMADIDoner<br>LinkTracerIT.uzunZincirAdimSiniirindaKesilir<br>LinkTracerIT.yanitVermeyenSunucuZamanAsimiDoner<br>LinkTracerIT.yonlendirmeGuvensizSemayaGidiyorsaDurdurulur | - |
| G-33 | Önce HEAD denenir; sunucu 403/405/501 verirse gövdesi okunmayan GET ku… | - | LinkTracerIT.headIcinDigerRetKodlarindaDaGetDenenir<br>LinkTracerIT.headReddedilirseGetIleDenenir<br>LinkTracerIT.istekteCerezVeRefererYoktur | - |
| G-34 | Güvenlik (SSRF): yalnızca http/https ve 80/443 portları; kullanıcı adı… | UrlGuardTest | TraceEndpointIT.canliAyardaYerelAdresReddedilir | - |
| G-35 | İlk adres geçersiz veya güvensizse 400 {"error"}; JSON geçersiz veya `… | - | LinkTracerIT.ilkAdresGecersizseIstisnaFirlatir<br>TraceEndpointIT.bozukJsonda400Doner<br>TraceEndpointIT.gecersizAdresteIstekBasarisizOlur400<br>TraceEndpointIT.postDisindaYontem405Doner<br>TraceEndpointIT.urlAlaniYoksa400Doner | BaglantiIzlemeE2EIT.desteklenmeyenAdresHataVerir |
| G-36 | IP başına dakikada en fazla 10 istek; aşılırsa 429. | RateLimiterTest | GereksinimKapsamIT.varsayilanIstekSinirlari<br>TraceEndpointIT.istekSiniriAsilinca429Doner | - |
| G-37 | GET /health -> 200 {"status":"UP"}. | - | AnalyzeEndpointIT.healthEndpointCalisir | - |
| G-38 | /rehber: sık görülen 7 dolandırıcılık türü (kurgu örneklerle) ve başa… | - | - | SiteGezintiE2EIT.rehberTurleriVeAdimlariGosterir |
| G-39 | /test: 8 soruluk "dolandırıcılık mı, güvenli mi?" yarışması. Her cevap… | QuizDataTest | - | SiteGezintiE2EIT.testEtSkoruSayar |
| G-40 | Ana sayfa, Analiz, Geçmiş, Nasıl çalışır, Rehber, Test et ve Proje say… | - | - | SiteGezintiE2EIT.anaSayfaCagrilariAnalizeGoturur<br>SiteGezintiE2EIT.anaSayfaTanitimiGosterir<br>SiteGezintiE2EIT.markaAnaSayfayaGoturur<br>SiteGezintiE2EIT.menuVeAltBilgiHerSayfadaGorunur<br>SiteGezintiE2EIT.menuyleSayfalarArasindaGezilir<br>SiteGezintiE2EIT.olmayanAdres404Gosterir<br>SiteGezintiE2EIT.temaSecimiKorunur |
| G-41 | "Nasıl çalışır" R1-R11 ve R13-R16 kurallarını puanlarıyla ve 3 risk se… | - | - | SiteGezintiE2EIT.nasilCalisirKurallariListeler<br>SiteGezintiE2EIT.projeSayfasiPipelineGosterir |
| G-42 | Analiz sayfası analiz motorunun çevrimiçi/çevrimdışı durumunu gösterir… | - | - | GuvenliNetE2EIT.motorDurumuCevrimiciGosterilir<br>GuvenliNetE2EIT.sunucuKapaliykenUyariGosterir<br>SiteGezintiE2EIT.sunucuKapaliykenGecmisUyariGosterir |
| G-43 | Arayüz sayfalarında axe-core ile ciddi veya kritik erişilebilirlik ihl… | - | - | ErisilebilirlikE2EIT.sayfadaCiddiIhlalYok<br>ErisilebilirlikE2EIT.sonucVeGecmisteCiddiIhlalYok<br>ErisilebilirlikE2EIT.temalardaCiddiIhlalYok |
| G-44 | Arayüz `X-Content-Type-Options`, `X-Frame-Options` ve `Referrer-Policy… | - | - | ErisilebilirlikE2EIT.guvenlikBasliklari |
| G-45 | Etiketli mesaj kümesinde kural motorunun F1 değeri geliştirme bölümünd… | DogrulukTest.dogrulukRaporu | - | - |
