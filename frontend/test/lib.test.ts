import { readFileSync } from "node:fs";
import { describe, expect, it, vi } from "vitest";
import { analyzeText, checkHealth } from "@/lib/analyze";
import { clientId } from "@/lib/client";
import { clearHistory, deleteEntry, downloadCsv, fetchHistory } from "@/lib/history";
import { LEVELS, RULES } from "@/lib/rules";
import { firstLink, traceLink } from "@/lib/trace";
import { fakeFetch, json } from "./helpers";

describe("analyzeText", () => {
  it("metni ve istemci kimliğini gönderir", async () => {
    const fetch = fakeFetch(json({ score: 15 }));

    await expect(analyzeText("hemen")).resolves.toEqual({ score: 15 });

    const init = fetch.mock.calls[0][1]!;
    expect(JSON.parse(init.body as string)).toEqual({ text: "hemen", followLinks: false });
    expect((init.headers as Record<string, string>)["X-Client-Id"]).toBe(clientId());
  });

  it.each([
    ["sunucunun hata metni", json({ error: "Metin bos olamaz" }, 400), "Metin bos olamaz"],
    ["metinsiz hata", json({}, 500), "Bir hata oluştu"],
    ["ağ hatası", new Error("kopuk"), "Sunucuya ulaşılamadı"],
  ])("%s kullanıcıya iletilir", async (_, answer, message) => {
    fakeFetch(answer);
    await expect(analyzeText("x")).rejects.toThrow(message);
  });

  it("motor durumu yanıt koduna göre belirlenir", async () => {
    fakeFetch(json({}), json({}, 503), new Error("kopuk"));
    expect([await checkHealth(), await checkHealth(), await checkHealth()]).toEqual([true, false, false]);
  });
});

describe("clientId", () => {
  it("bir kez üretilir ve saklanır", () => {
    const id = clientId();
    expect(id).toMatch(/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/);
    expect(clientId()).toBe(id);
  });

  it("randomUUID yoksa da UUID üretir", () => {
    vi.stubGlobal("crypto", { getRandomValues: (a: Uint8Array) => a.fill(7) });
    expect(clientId()).toMatch(/^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/);
  });

  it("depolama kapalıysa sekme boyunca aynı kimliği verir", () => {
    vi.spyOn(Storage.prototype, "getItem").mockImplementation(() => {
      throw new Error("kapalı");
    });
    expect(clientId()).toBe(clientId());
  });
});

describe("geçmiş istemcisi", () => {
  it("kayıtları getirir", async () => {
    fakeFetch(json([{ id: 1 }]));
    await expect(fetchHistory()).resolves.toEqual([{ id: 1 }]);
  });

  it.each([
    ["listeleme", () => fetchHistory(), "Geçmiş alınamadı"],
    ["temizleme", () => clearHistory(), "Geçmiş silinemedi"],
    ["tek silme", () => deleteEntry(1), "Kayıt silinemedi"],
    ["CSV", () => downloadCsv(), "CSV alınamadı"],
  ])("%s: sunucu ve ağ hataları bildirilir", async (_, action, message) => {
    fakeFetch(json({}, 500), new Error("kopuk"));
    await expect(action()).rejects.toThrow(message);
    await expect(action()).rejects.toThrow("Sunucuya ulaşılamadı");
  });

  it("zaten silinmiş kayıt (404) hata sayılmaz", async () => {
    fakeFetch(json({}, 404));
    await expect(deleteEntry(9)).resolves.toBeUndefined();
  });

  it("CSV dosya olarak indirilir", async () => {
    fakeFetch(new Response("a;b"));
    URL.createObjectURL = vi.fn(() => "blob:x");
    URL.revokeObjectURL = vi.fn();
    const click = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});

    await downloadCsv();

    expect(click).toHaveBeenCalledOnce();
    expect(URL.revokeObjectURL).toHaveBeenCalledWith("blob:x");
  });
});

describe("bağlantı izleme", () => {
  it.each([
    ["bak https://a.com/x şimdi", "https://a.com/x"],
    ["WWW.ornek.com", "WWW.ornek.com"],
    ["tıkla bit.ly/abc", "bit.ly/abc"],
    ["adresim ali@bit.ly", null],
    ["merhaba", null],
  ])("ilk bağlantı: %s", (text, expected) => {
    expect(firstLink(text)).toBe(expected);
  });

  it("sonucu ve hataları iletir", async () => {
    fakeFetch(json({ outcome: "TAMAM" }), json({ error: "Geçersiz" }, 400), json({}, 500), new Error("kopuk"));
    await expect(traceLink("a.com")).resolves.toEqual({ outcome: "TAMAM" });
    await expect(traceLink("a")).rejects.toThrow("Geçersiz");
    await expect(traceLink("a")).rejects.toThrow("Bir hata oluştu");
    await expect(traceLink("a")).rejects.toThrow("Sunucuya ulaşılamadı");
  });
});

describe("arayüzdeki kural tablosu", () => {
  const requirements = readFileSync("../docs/gereksinimler.md", "utf8");

  it("kimlik ve puanlar gereksinimlerle aynıdır", () => {
    const expected = [...requirements.matchAll(/^- (R\d+) .*?\(\+(\d+)\)/gm)].map((m) => [m[1], Number(m[2])]);
    expect(RULES.map((r) => [r.id, r.points])).toEqual(expected);
  });

  it("seviye aralıkları gereksinimlerle aynıdır", () => {
    for (const level of LEVELS) expect(requirements).toContain(`${level.range} ${level.id}`);
  });
});
