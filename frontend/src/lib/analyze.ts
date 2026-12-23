import { clientId } from "./client";

export type RiskLevel = "DUSUK" | "ORTA" | "YUKSEK";

export type Signal = {
  id: string;
  reason: string;
  points: number;
};

export type AnalysisResult = {
  score: number;
  level: RiskLevel;
  reasons: string[];
  signals: Signal[];
};

export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Backend'e mesajı gönderir. Hata durumunda kullanıcıya gösterilecek metinle Error fırlatır. */
export async function analyzeText(text: string): Promise<AnalysisResult> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/analyze`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-Client-Id": clientId() },
      body: JSON.stringify({ text }),
    });
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  const data = await res.json();
  if (!res.ok) throw new Error(data.error ?? "Bir hata oluştu");
  return data as AnalysisResult;
}

/** Analiz motoru ayakta mı? */
export async function checkHealth(): Promise<boolean> {
  try {
    const res = await fetch(`${API_URL}/health`);
    return res.ok;
  } catch {
    return false;
  }
}
