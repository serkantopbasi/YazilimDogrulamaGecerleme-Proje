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

/** Tek kaydı siler. */
export async function deleteEntry(id: number): Promise<void> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/history/${id}`, { method: "DELETE", headers: { "X-Client-Id": clientId() } });
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  // 404: kayıt zaten yok (ör. başka sekmede silinmiş); listeden kaldırmak yine doğru.
  if (!res.ok && res.status !== 404) throw new Error("Kayıt silinemedi");
}

/** Geçmişin tamamını CSV dosyası olarak indirir. Kimlik başlıkta gittiği için düz bağlantı yerine fetch kullanılır. */
export async function downloadCsv(): Promise<void> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/history/csv`, { cache: "no-store", headers: { "X-Client-Id": clientId() } });
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  if (!res.ok) throw new Error("CSV alınamadı");
  const url = URL.createObjectURL(await res.blob());
  const a = document.createElement("a");
  a.href = url;
  a.download = "guvenlinet-gecmis.csv";
  a.click();
  URL.revokeObjectURL(url);
}
