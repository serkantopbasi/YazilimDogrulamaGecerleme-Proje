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
  highlights: { start: number; end: number; ruleIds: string[] }[];
  links: string[];
  destinations?: { link: string; finalUrl: string; finalHost: string; hostChanged: boolean; outcome: string }[];
};

export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Backend'in kabul ettiği en uzun metin (RiskAnalyzer.MAX_TEXT_LENGTH ile aynı). */
export const MAX_TEXT_LENGTH = 5000;

/** Backend'e mesajı gönderir. Hata durumunda kullanıcıya gösterilecek metinle Error fırlatır. */
export async function analyzeText(text: string, followLinks = false): Promise<AnalysisResult> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/analyze`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-Client-Id": clientId() },
      body: JSON.stringify({ text, followLinks }),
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
