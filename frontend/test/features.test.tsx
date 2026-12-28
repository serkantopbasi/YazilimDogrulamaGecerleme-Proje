import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import StatsPage from "@/app/istatistik/page";
import { Explanation, Feedback } from "@/components/ResultExtras";
import { fakeFetch, json } from "./helpers";

const byId = (id: string) => screen.getByTestId(id);

describe("yapay zekâ açıklaması", () => {
  it("istenince getirir", async () => {
    const fetch = fakeFetch(json({ explanation: "Riskli." }));
    render(<Explanation text="hemen" />);
    expect(fetch).not.toHaveBeenCalled();

    fireEvent.click(byId("explain-button"));

    expect((await screen.findByTestId("explanation")).textContent).toBe("Riskli.");
  });

  it.each([
    ["kapalı", json({ error: "Kapalı." }, 503), "Kapalı."],
    ["hata metni yok", new Response("x", { status: 500 }), "Açıklama alınamadı"],
    ["ağ hatası", new Error("kopuk"), "Sunucuya ulaşılamadı"],
  ])("%s: hatayı gösterir", async (_, answer, expected) => {
    fakeFetch(answer);
    render(<Explanation text="x" />);
    fireEvent.click(byId("explain-button"));
    expect((await screen.findByTestId("explain-error")).textContent).toBe(expected);
  });
});

describe("yanlış sonuç bildirimi", () => {
  it.each([
    ["feedback-scam", "DOLANDIRICILIK"],
    ["feedback-safe", "GUVENLI"],
  ])("%s seçimini gönderir", async (button, verdict) => {
    const fetch = fakeFetch(new Response(null, { status: 204 }));
    render(<Feedback text="mesaj" />);
    fireEvent.click(byId("feedback-open"));
    fireEvent.click(byId(button));

    await screen.findByTestId("feedback-thanks");
    expect(JSON.parse(fetch.mock.calls[0][1]!.body as string)).toEqual({ text: "mesaj", verdict });
  });

  it("gönderilemezse hata gösterir ve yeniden denenebilir", async () => {
    fakeFetch(json({}, 500));
    render(<Feedback text="x" />);
    fireEvent.click(byId("feedback-open"));
    fireEvent.click(byId("feedback-safe"));
    expect((await screen.findByTestId("feedback-error")).textContent).toBe("Bildirim gönderilemedi");
    expect((byId("feedback-safe") as HTMLButtonElement).disabled).toBe(false);
  });
});

describe("istatistik sayfası", () => {
  it("sayıları ve kural adlarını gösterir", async () => {
    fakeFetch(json({ total: 3, levels: { ORTA: 1 }, rules: [{ id: "R3", count: 2 }, { id: "R12", count: 1 }] }));
    render(<StatsPage />);
    await screen.findByTestId("stats-total");
    expect(byId("stats-ORTA").textContent).toContain("1");
    expect(byId("stats-YUKSEK").textContent).toContain("0");
    const rows = screen.getAllByTestId("stats-rule").map((r) => r.textContent);
    expect(rows).toEqual(["R3Acele ettirme2", "R12Bağlantı hedefi1"]);
  });

  it.each([
    [json({ total: 0, levels: {}, rules: [] }), "stats-empty"],
    [json({ total: 1, levels: { DUSUK: 1 }, rules: [] }), "stats-total"],
    [json({}, 500), "error"],
  ])("boş, kuralsız ve hatalı durum", async (answer, id) => {
    fakeFetch(answer);
    render(<StatsPage />);
    expect(await screen.findByTestId(id)).toBeTruthy();
  });
});
