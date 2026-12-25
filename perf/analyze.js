// k6 yük testi: POST /analyze (analiz + geçmişe yazma). Çalıştırma: k6 run perf/analyze.js
// Eşik aşılırsa k6 hata koduyla çıkar ve CI kırılır.
import http from "k6/http";
import { check, sleep } from "k6";

const API = __ENV.API_URL || "http://localhost:8080";

export const options = {
  stages: [
    { duration: "10s", target: 20 },
    { duration: "30s", target: 20 },
    { duration: "5s", target: 0 },
  ],
  thresholds: {
    http_req_duration: ["p(95)<300"],
    http_req_failed: ["rate<0.01"],
    checks: ["rate>0.99"],
  },
};

const MESSAGES = [
  "Kargonuz teslim edilemedi, hemen http://bit.ly/kargo adresine tıklayın.",
  "Tebrikler! Ödül kazandınız, TC kimlik numaranızı ve kart şifrenizi gönderin.",
  "Yarınki toplantı saat 14:00'te, notları paylaşırım.",
  "Acil: hesabınız kapatılacak. http://garanti-giris.xyz",
];

export default function () {
  // Sunucu istemci adresi başına dakikada 120 analize izin verir. Ayrı kullanıcılar gibi davranmak için
  // her istek farklı bir adres bildirir (canlıda Cloudflare bu başlığın üzerine yazar).
  const ip = `10.${__VU % 250}.${Math.floor(__ITER / 250) % 250}.${__ITER % 250}`;
  const vu = String(__VU).padStart(12, "0");
  const response = http.post(`${API}/analyze`, JSON.stringify({ text: MESSAGES[__ITER % MESSAGES.length] }), {
    headers: {
      "Content-Type": "application/json",
      "CF-Connecting-IP": ip,
      "X-Client-Id": `00000000-0000-4000-8000-${vu}`,
    },
  });
  check(response, {
    "200 döner": (r) => r.status === 200,
    "puan içerir": (r) => r.status === 200 && typeof r.json("score") === "number",
  });
  sleep(0.1);
}

export function handleSummary(data) {
  const m = data.metrics;
  const ms = (v) => `${v.toFixed(1)} ms`;
  const report = [
    "# Performans raporu (k6, POST /analyze)",
    "",
    "| Ölçüm | Değer | Eşik |",
    "|---|---|---|",
    `| İstek sayısı | ${m.http_reqs.values.count} | - |`,
    `| Saniyede istek | ${m.http_reqs.values.rate.toFixed(0)} | - |`,
    `| Yanıt süresi p95 | ${ms(m.http_req_duration.values["p(95)"])} | < 300 ms |`,
    `| Yanıt süresi en yüksek | ${ms(m.http_req_duration.values.max)} | - |`,
    `| Hata oranı | %${(m.http_req_failed.values.rate * 100).toFixed(2)} | < %1 |`,
    "",
  ].join("\n");
  return { stdout: report, "performans-raporu.md": report };
}
