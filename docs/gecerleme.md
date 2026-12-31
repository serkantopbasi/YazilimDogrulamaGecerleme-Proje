# Geçerleme Raporu: kural motoru ne kadar doğru?

Doğrulama "ürünü doğru mu yaptık" sorusunu (gereksinime uygunluk), geçerleme "doğru ürünü mü yaptık" sorusunu yanıtlar:
kurallar gerçekten dolandırıcılık mesajlarını yakalıyor mu?

## Veri
`backend/src/test/resources/veri/`: 219 Türkçe mesaj, her biri D (dolandırıcılık) veya G (güvenli) etiketli.

| Bölüm | D | G | Kullanımı |
|---|---|---|---|
| `gelistirme.tsv` | 69 | 70 | Hatalarına bakılarak kurallar iyileştirildi |
| `sinama.tsv` | 50 | 50 | Yalnızca toplam sayılar ölçüldü; hataları incelenmedi |

Her iki bölüm de ilk ölçümden **önce** yazılıp commit edildi.

## Ölçüm
ORTA veya YUKSEK seviye (30 puan ve üzeri) "uyarı" sayılır. `mvn test` her çalıştığında `DogrulukTest` ölçer,
`backend/target/dogruluk-raporu.md` dosyasını yazar ve F1 eşiğin altındaysa build kırılır.

| Bölüm | Durum | DP | YP | YN | DN | Kesinlik | Duyarlılık | F1 |
|---|---|---|---|---|---|---|---|---|
| Geliştirme | önce | 26 | 12 | 43 | 58 | 0,68 | 0,38 | 0,49 |
| Geliştirme | sonra | 61 | 10 | 8 | 60 | 0,86 | 0,88 | 0,87 |
| Sınama | önce | 15 | 5 | 35 | 45 | 0,75 | 0,30 | 0,43 |
| Sınama | sonra | 27 | 4 | 23 | 46 | 0,87 | 0,54 | 0,67 |

DP: yakalanan dolandırıcılık, YP: yanlış alarm, YN: kaçan dolandırıcılık, DN: doğru şekilde uyarılmayan güvenli mesaj.

## Yapılan iyileştirmeler
- R13 para veya ön ücret isteme, R14 tehdit ve korkutma, R15 doğrulama kodu isteme, R16 işlem sözcüklü alan adı eklendi.
- R9'a yeni kazanç vaadi ifadeleri eklendi.
- R2, bağlantısız güvenlik uyarılarında ("kimseyle paylaşmayın") artık puan vermiyor.

## Sonucun yorumu
- Geliştirme (0,87) ile sınama (0,67) arasındaki fark, kuralların görülen örneklere uyduğunu gösterir. Gerçek başarıya
  yakın olan sınama sayısıdır: dolandırıcılık mesajlarının yaklaşık yarısı hâlâ kaçıyor.
- Sabit ifade listesi, aynı şeyi başka sözlerle söyleyen mesajı yakalayamaz. Bu, yaklaşımın temel sınırıdır.

## Kurallar ve dil modeli karşılaştırması (01.01.2027)
Aynı 100 sınama mesajı, kurallar gösterilmeden `openai/gpt-oss-120b` modeline iki kez sınıflandırtıldı
(20'şerli gruplar, sıcaklık 0,2). Ham etiketler `veri/yz-etiketleri.tsv` dosyasındadır.

| Yöntem | DP | YP | YN | DN | Kesinlik | Duyarlılık | F1 |
|---|---|---|---|---|---|---|---|
| Kurallar | 27 | 4 | 23 | 46 | 0,87 | 0,54 | 0,67 |
| Model, 1. koşu | 49 | 4 | 1 | 46 | 0,92 | 0,98 | 0,95 |
| Model, 2. koşu | 49 | 5 | 1 | 45 | 0,91 | 0,98 | 0,94 |

- Model bu kümede belirgin biçimde daha başarılı; fark esas olarak kaçan mesajlarda (23'e karşı 1).
- İki koşu arasında 100 mesajın 3'ünde karar değişti. Kural motoru aynı girdiye her zaman aynı sonucu verir.
- Kurallar gerekçe gösterir, mesajı dış servise göndermez ve dış bağımlılığı yoktur.
- Mesajlar kurgudur ve bir yapay zekâ yardımcısı tarafından yazılmıştır; model onları gerçek mesajlardan kolay tanımış
  olabilir. İki koşu aynı modelledir, başka modeller denenmemiştir.

Yeniden ölçmek için (`backend/` içinde, `GROQ_API_KEY` tanımlıyken):
`mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.yazilimdogrulama.karsilastirma.CompareMain`

## Geçerliliğe yönelik tehditler
- **Veri kurgudur.** Gerçek mesaj toplanmadı.
- **Yazar bağımsız değildir.** İki bölümü de kuralları bilen kişi (AI asistanı) yazdı. Sınama sayıları gerçek hayata
  göre iyimser olabilir.
- R2 istisnası kötüye kullanılabilir: bağlantısız bir dolandırıcılık mesajına "paylaşmayın" eklemek R2'yi susturur.
- Kalan yanlış alarmların çoğu tek başına "hediye"/"ödül" (R1) ve geçmiş zamanlı "IBAN ... gönderdim" (R5) kaynaklıdır.

Sonraki adım: ekipçe gerçek mesaj toplayıp (kişisel bilgiler silinerek) yeni bir sınama bölümüyle yeniden ölçmek.
