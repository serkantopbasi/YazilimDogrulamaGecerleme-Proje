# GüvenliNet Test Tasarımı

Hangi test verisinin neden seçildiği. Testlerin gereksinimlerle eşlemesi [izlenebilirlik matrisinde](izlenebilirlik.md).

## 1. Eşdeğerlik sınıfları

| Girdi | Geçerli sınıflar | Geçersiz sınıflar (beklenen) | Test |
|---|---|---|---|
| `text` | 1-5000 karakter metin | boş, yalnız boşluk, null (400); 5000'den uzun (400); sayı, nesne, dizi (400) | `GirdiSinirlariTest`, `GirdiKosullariIT`, `RiskAnalyzerTest` |
| İstek gövdesi | en fazla 64 KB JSON | bozuk JSON (400); 64 KB'tan büyük (413) | `AnalyzeEndpointIT`, `GirdiKosullariIT` |
| R1-R3, R9 ifadeleri | gereksinimdeki her ifade | benzer ama alakasız ifade (puan yok) | `AnahtarKelimeTest`, `YeniKurallarTest` |
| Bağlantı (R4) | riskli uzantı, kısaltma, IP | normal alan adı, e-posta adresi, "3.14" | `SuspiciousLinkRuleTest`, `AnahtarKelimeTest` |
| Alan adı (R10) | rakamla taklit; Türk marka adını içeren sahte alan | markanın gerçek alan adı | `BrandImpersonationRuleTest` |
| `X-Client-Id` | geçerli UUID (kaydedilir) | yok, "abc" (analiz olur, kaydedilmez) | `HistoryEndpointIT` |
| İzlenecek adres | http/https, 80/443, genel IP | başka şema, başka port, iç ağ IP'si, kullanıcı bilgisi, boşluk (400) | `UrlGuardTest` |

## 2. Sınır değer analizi

| Sınır | Denenen değerler | Test |
|---|---|---|
| Metin uzunluğu 5000 | 1, 4999, 5000 kabul; 5001 ret | `GirdiSinirlariTest` |
| Arayüz sayacı 5000 | 5000 düğme açık; 5001 kapalı | `GuvenliNetE2EIT.uzunMetinAnalizEdilemez` |
| Seviye eşikleri 30 ve 60 | -1, 0, 29, 30, 59, 60, 100, 101 | `RiskLevelTest` |
| Puan tavanı 100 | toplamı 100'ü aşan metin | `RiskAnalyzerTest`, `YeniKurallarTest` |
| Özet uzunluğu 80 | 10, 79, 80, 81, 500 | `HistoryRepositoryTest` |
| Geçmiş listesi 50 | 51 kayıttan 50'si | `GereksinimKapsamIT.gecmisEnFazla50Kayit` |
| İstek sınırı 120 ve 10 | son izinli istek ve bir sonrası | `GereksinimKapsamIT.varsayilanIstekSinirlari` |
| Sınır penceresi 60 sn | 59 999 ms ret, 60 000 ms kabul | `RateLimiterTest` |
| İzlenen bağlantı 3 | 4 bağlantıdan 3'ü | `GereksinimKapsamIT.baglantiIzlemeliAnalizinSinirlari` |
| İzleme adımı 8 | sonsuz zincir 8'de kesilir | `LinkTracerIT` |

## 3. Karar tabloları

E = var, H = yok, "-" = fark etmez.

**R5: IBAN veya hesap numarası isteme (+30)**

| | K1 | K2 | K3 |
|---|---|---|---|
| IBAN / hesap numarası sözü | E | E | H |
| Talep fiili | E | H | - |
| **R5 tetiklenir** | E | H | H |

**R6: Sahte kargo (+20)**

| | K1 | K2 | K3 | K4 |
|---|---|---|---|---|
| Kargo kelimesi | E | E | E | H |
| Sorun ifadesi | E | E | H | E |
| `http://`, `https://` veya `www.` | E | H | E | E |
| **R6 tetiklenir** | E | H | H | H |

**R7: Sahte ilan (+25) ve R8: Sahte iş ilanı (+25)**

| | K1 | K2 | K3 |
|---|---|---|---|
| İlan ifadesi (kiralık/satılık; iş ilanı kalıbı) | E | E | H |
| Ödeme isteği (kapora, ücret...) | E | H | E |
| **Kural tetiklenir** | E | H | H |

**R11: Kısaltılmış bağlantı + acele (+20)**

| | K1 | K2 | K3 | K4 |
|---|---|---|---|---|
| Kısaltılmış bağlantı | E | E | H | H |
| Acele ifadesi | E | H | E | H |
| **R11 tetiklenir** | E | H | H | H |

**R12: Gizlenen şüpheli hedef (+30)**

| | K1 | K2 | K3 | K4 |
|---|---|---|---|---|
| `followLinks: true` | E | E | E | H |
| Son alan adı farklı | E | H | E | - |
| Hedef R4, R10 veya R16 ile şüpheli | E | - | H | - |
| **R12 eklenir** | E | H | H | H |

K3 (alan adı değişiyor ama hedef temiz) için ayrı bir otomatik test yoktur; `supheliHedefDenetimi` hedef denetimini tek başına sınar.

## 4. Durum geçişi: bağlantı izleme

```mermaid
stateDiagram-v2
    [*] --> Denetim
    Denetim --> Ret400 : ilk adres geçersiz/güvensiz
    Denetim --> Istek : güvenli
    Istek --> TAMAM : yönlendirme yok veya Location yok
    Istek --> ZAMAN_ASIMI : süre doldu
    Istek --> ULASILAMADI : bağlanılamadı
    Istek --> ADIM_SINIRI : 8. adımda yine yönlendirme
    Istek --> SonrakiDenetim : 301/302/303/307/308
    SonrakiDenetim --> GUVENSIZ : sonraki adres güvensiz
    SonrakiDenetim --> DONGU : adres daha önce görüldü
    SonrakiDenetim --> Istek : güvenli ve yeni
```

| Geçiş | Test |
|---|---|
| Denetim → Ret | `LinkTracerIT.ilkAdresGecersizseIstisnaFirlatir`, `TraceEndpointIT` |
| Istek → TAMAM | `yonlendirmesizBaglanti...`, `locationOlmayanYonlendirmeOradaBiter`, `sunucuHatasiAdimda...` |
| Istek → ZAMAN_ASIMI | `yanitVermeyenSunucuZamanAsimiDoner` |
| Istek → ULASILAMADI | `ulasilamayanAdres...` |
| Istek → ADIM_SINIRI | `uzunZincirAdimSiniirindaKesilir` |
| SonrakiDenetim → GUVENSIZ | `yonlendirmeGuvensizSemayaGidiyorsaDurdurulur` |
| SonrakiDenetim → DONGU | `donguTespitEdilir` |
| SonrakiDenetim → Istek | `yonlendirmeZinciriAdimAdimIzlenir` |

Toplam süre bütçesinin (15 sn) aşılması için ayrı test yoktur; test edilen zaman aşımı adım başına olandır (5 sn).
