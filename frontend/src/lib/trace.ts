import { API_URL } from "./analyze";

export type Hop = { url: string; host: string; status: number };

export type TraceOutcome = "TAMAM" | "ADIM_SINIRI" | "DONGU" | "GUVENSIZ" | "ZAMAN_ASIMI" | "ULASILAMADI";

export type TraceResult = {
  hops: Hop[];
  finalUrl: string;
  finalHost: string;
  hostChanged: boolean;
  outcome: TraceOutcome;
  message: string;
  elapsedMs: number;
};

/** Bağlantıyı backend sunucusunda izletir. Sayfa kullanıcının tarayıcısında açılmaz. */
export async function traceLink(url: string): Promise<TraceResult> {
  let res: Response;
  try {
    res = await fetch(`${API_URL}/trace`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ url }),
    });
  } catch {
    throw new Error("Sunucuya ulaşılamadı");
  }
  const data = await res.json();
  if (!res.ok) throw new Error(data.error ?? "Bir hata oluştu");
  return data as TraceResult;
}

/** Metindeki ilk bağlantıyı bulur (şemalı, www. veya bit.ly/x gibi şemasız); yoksa null. */
export function firstLink(text: string): string | null {
  const withScheme = text.match(/(https?:\/\/|www\.)[^\s]+/i);
  if (withScheme) return withScheme[0];
  const bare = text.match(/(?<![\p{L}\p{N}@./-])(?:[a-z0-9-]+\.)+[a-z]{2,}(?:[/?#][^\s]*)?/iu);
  return bare ? bare[0] : null;
}
