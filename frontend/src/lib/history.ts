import { API_URL, type RiskLevel } from "./analyze";
import { clientId } from "./client";

export type HistoryEntry = {
  id: number;
  summary: string;
  score: number;
  level: RiskLevel;
  createdAt: string;
};

/** Son analizleri (en yeni başta) getirir. */
export async function fetchHistory(): Promise<HistoryEntry[]> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/history`, { cache: "no-store", headers: { "X-Client-Id": clientId() } });
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  if (!res.ok) throw new Error("Geçmiş alınamadı");
  return (await res.json()) as HistoryEntry[];
}

/** Tüm geçmişi siler. */
export async function clearHistory(): Promise<void> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/history`, { method: "DELETE", headers: { "X-Client-Id": clientId() } });
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  if (!res.ok) throw new Error("Geçmiş silinemedi");
}
