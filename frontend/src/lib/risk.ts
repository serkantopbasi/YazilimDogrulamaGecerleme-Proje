import type { RiskLevel } from "./analyze";

export const RISK_INFO: Record<
  RiskLevel,
  { label: string; hint: string; color: string; text: string; badge: string; actions: string[] }
> = {
  DUSUK: {
    label: "Düşük risk",
    hint: "Belirgin bir dolandırıcılık işareti bulunamadı.",
    color: "#34d399",
    text: "text-emerald-400",
    badge: "border-emerald-500/40 bg-emerald-500/10 text-emerald-300",
    actions: [
      "Göndereni tanıyorsan mesaj büyük olasılıkla güvenli.",
      "Beklenmedik bağlantılara yine de dikkat et.",
    ],
  },
  ORTA: {
    label: "Orta risk",
    hint: "Bazı şüpheli işaretler tespit edildi.",
    color: "#fbbf24",
    text: "text-amber-400",
    badge: "border-amber-500/40 bg-amber-500/10 text-amber-300",
    actions: [
      "Bağlantıya tıklamadan önce göndereni başka bir kanaldan doğrula.",
      "Kişisel bilgi ve ödeme bilgisi paylaşma.",
    ],
  },
  YUKSEK: {
    label: "Yüksek risk",
    hint: "Dolandırıcılık olma ihtimali yüksek.",
    color: "#f87171",
    text: "text-red-400",
    badge: "border-red-500/40 bg-red-500/10 text-red-300",
    actions: [
      "Bağlantıya tıklama ve mesaja yanıt verme.",
      "Banka bilgisi, şifre veya doğrulama kodu paylaşma.",
      "Mesajı engelle ve ilgili kuruma bildir.",
    ],
  },
};

export const EXAMPLES = [
  {
    id: "odul",
    title: "Ödül mesajı",
    text: "Tebrikler! 50.000 TL kazandınız. Ödülünüzü almak için hemen bağlantıya tıklayın ve banka bilgilerinizi girin.",
  },
  {
    id: "baglanti",
    title: "Şüpheli bağlantı",
    text: "Hesabınız askıya alınacak, hemen giriş yapın: http://paypal-giris.xyz/dogrula",
  },
  {
    id: "kargo",
    title: "Sahte kargo",
    text: "Kargonuz teslim edilemedi. Adres bilginizi hemen güncelleyin: http://kargo-takip.xyz/adres",
  },
  {
    id: "yatirim",
    title: "Kolay para vaadi",
    text: "Garantili kazanç fırsatı: yatırım yap, paranı ikiye katla. Hesabına yatırmamız için IBAN bilgini gönder.",
  },
  {
    id: "marka",
    title: "Marka taklidi",
    text: "Garanti hesabınızda işlem var, doğrulayın: http://garanti-giris.com/onay",
  },
  {
    id: "kira",
    title: "Sahte kiralık ilan",
    text: "Kiralık daire, aylık 5.000 TL. Fotoğraflar: https://bit.ly/kiralik-daire Kapora gönderirseniz anahtarı postalarız.",
  },
  {
    id: "is",
    title: "Sahte iş ilanı",
    text: "Evden çalışma fırsatı: günlük kazanç 3.000 TL! Başlamak için 500 TL kayıt ücreti yatırın, kontenjan 24 saat içinde dolacak.",
  },
  {
    id: "zararsiz",
    title: "Zararsız mesaj",
    text: "Merhaba, yarın saat 5'te toplantımız var, görüşürüz.",
  },
] as const;
