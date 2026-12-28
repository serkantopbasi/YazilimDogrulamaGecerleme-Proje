import { API_URL, type RiskLevel } from "./analyze";
import { clientId } from "./client";

export type Stats = {
  total: number;
  levels: Partial<Record<RiskLevel, number>>;
  rules: { id: string; count: number }[];
};

export type Verdict = "DOLANDIRICILIK" | "GUVENLI";

/** İsteği gönderir; ağ ve sunucu hatalarını kullanıcıya gösterilecek metinle fırlatır. */
async function request(path: string, init: RequestInit, fallback: string): Promise<Response> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}${path}`, init);
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.error ?? fallback);
  }
  return res;
}

const post = (body: unknown): RequestInit => ({
  method: "POST",
  headers: { "Content-Type": "application/json", "X-Client-Id": clientId() },
  body: JSON.stringify(body),
});

export async function fetchStats(): Promise<Stats> {
  const init: RequestInit = { cache: "no-store", headers: { "X-Client-Id": clientId() } };
  return (await request("/stats", init, "İstatistik alınamadı")).json();
}

export async function sendFeedback(text: string, verdict: Verdict): Promise<void> {
  await request("/feedback", post({ text, verdict }), "Bildirim gönderilemedi");
}

export async function fetchExplanation(text: string): Promise<string> {
  const data = await (await request("/explain", post({ text }), "Açıklama alınamadı")).json();
  return data.explanation;
}
