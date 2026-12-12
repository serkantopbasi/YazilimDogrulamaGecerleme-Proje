import type { RiskLevel } from "./analyze";

export const RISK_INFO: Record<
  RiskLevel,
  { label: string; hint: string; text: string; bar: string; card: string }
> = {
  DUSUK: {
    label: "Düşük risk",
    hint: "Belirgin bir dolandırıcılık işareti bulunamadı. Yine de temkinli ol.",
    text: "text-emerald-700 dark:text-emerald-400",
    bar: "bg-emerald-500",
    card: "border-emerald-200 bg-emerald-50 dark:border-emerald-900 dark:bg-emerald-950/40",
  },
  ORTA: {
    label: "Orta risk",
    hint: "Bazı şüpheli işaretler var. Bağlantıya tıklamadan önce göndereni doğrula.",
    text: "text-amber-700 dark:text-amber-400",
    bar: "bg-amber-500",
    card: "border-amber-200 bg-amber-50 dark:border-amber-900 dark:bg-amber-950/40",
  },
  YUKSEK: {
    label: "Yüksek risk",
    hint: "Dolandırıcılık olma ihtimali yüksek. Bağlantıya tıklama, bilgi paylaşma.",
    text: "text-red-700 dark:text-red-400",
    bar: "bg-red-500",
    card: "border-red-200 bg-red-50 dark:border-red-900 dark:bg-red-950/40",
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
    id: "zararsiz",
    title: "Zararsız mesaj",
    text: "Merhaba, yarın saat 5'te toplantımız var, görüşürüz.",
  },
] as const;
