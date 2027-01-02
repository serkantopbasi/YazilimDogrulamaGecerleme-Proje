import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import AnalysisPage from "@/app/analiz/page";
import HistoryPage from "@/app/gecmis/page";
import { HighlightedMessage } from "@/components/HighlightedMessage";
import { HistoryCharts } from "@/components/HistoryCharts";
import { LinkTrace } from "@/components/LinkTrace";
import { Quiz } from "@/components/Quiz";
import { RiskResult } from "@/components/RiskResult";
import { SiteFooter } from "@/components/SiteFooter";
import { SiteHeader } from "@/components/SiteHeader";
import QUIZ from "@/data/quiz.json";
import type { AnalysisResult } from "@/lib/analyze";
import { fakeFetch, json } from "./helpers";

vi.mock("next/navigation", () => ({ usePathname: () => "/analiz" }));

const byId = (id: string) => screen.getByTestId(id);
const texts = (id: string) => screen.queryAllByTestId(id).map((e) => e.textContent);
const type = (id: string, value: string) => fireEvent.change(byId(id), { target: { value } });

const RESULT: AnalysisResult = {
  score: 45,
  level: "ORTA",
  reasons: ["Acele ettirme"],
  signals: [{ id: "R3", reason: "Acele ettirme", points: 15 }],
  highlights: [{ start: 0, end: 5, ruleIds: ["R3"] }],
  links: ["a.com", "b.com", "c.com"],
};

describe("HighlightedMessage", () => {
  it("yalnızca verilen aralıkları işaretler, metni bozmaz", () => {
    render(<HighlightedMessage text="hemen gel acil" highlights={[{ start: 10, end: 14, ruleIds: ["R3"] }]} />);
    expect(texts("highlight")).toEqual(["acil"]);
    expect(byId("highlighted-message").textContent).toBe("hemen gel acil");
  });
});

describe("RiskResult", () => {
  it("puanı, sinyalleri ve bağlantıları gösterir; düğmeler çalışır", () => {
    const follow = vi.fn();
    window.print = vi.fn();
    render(<RiskResult result={RESULT} text="hemen a.com" onFollowLinks={follow} following={false} />);

    expect(byId("score").textContent).toBe("45/100");
    expect(byId("level").textContent).toBe("Orta risk");
    expect(texts("signal-id")).toEqual(["R3"]);
    fireEvent.click(byId("follow-links"));
    fireEvent.click(byId("print-report"));
    expect(follow).toHaveBeenCalledOnce();
    expect(window.print).toHaveBeenCalledOnce();
  });

  it("hedef sonuçlarını açıklar ve kontrol düğmesini kaldırır", () => {
    const destination = (link: string, outcome: string, hostChanged = false) => ({
      link,
      outcome,
      hostChanged,
      finalUrl: link,
      finalHost: "son.com",
    });
    const destinations = [destination("a.com", "TAMAM", true), destination("b.com", "GUVENSIZ"), destination("c.com", "ULASILAMADI")];
    render(<RiskResult result={{ ...RESULT, destinations }} text="x" onFollowLinks={vi.fn()} following={false} />);

    expect(texts("link-destination")).toEqual([
      "Son durak: son.com (alan adı değişiyor)",
      "Güvenlik nedeniyle izlenmedi.",
      "Hedefe ulaşılamadı.",
    ]);
    expect(screen.queryByTestId("follow-links")).toBeNull();
  });

  it("sinyal ve bağlantı yoksa bunu söyler", () => {
    render(
      <RiskResult result={{ ...RESULT, signals: [], links: [] }} text="x" onFollowLinks={vi.fn()} following={false} />,
    );
    expect(screen.getByText("Hiçbir risk kuralı eşleşmedi.")).toBeTruthy();
    expect(screen.queryByTestId("links")).toBeNull();
  });
});

describe("LinkTrace", () => {
  it("mesajdaki bağlantıyı alır ve zinciri gösterir", async () => {
    fakeFetch(
      json({
        hops: [
          { url: "https://a.com", host: "a.com", status: 302 },
          { url: "https://b.com", host: "b.com", status: 404 },
          { url: "https://c.com", host: "c.com", status: 0 },
          { url: "https://d.com", host: "d.com", status: 200 },
        ],
        finalUrl: "https://d.com",
        finalHost: "d.com",
        hostChanged: true,
        message: "Bitti.",
        elapsedMs: 5,
      }),
    );
    render(<LinkTrace message="bak bit.ly/abc" />);
    expect((byId("trace-button") as HTMLButtonElement).disabled).toBe(true);

    fireEvent.click(byId("trace-from-message"));
    fireEvent.click(byId("trace-button"));

    await screen.findByTestId("trace-result");
    expect(texts("trace-hop-status")).toEqual(["302", "404", "—", "200"]);
    expect(byId("trace-final-host").textContent).toBe("d.com");
    expect(byId("trace-host-changed")).toBeTruthy();
  });

  it("hata mesajını gösterir", async () => {
    fakeFetch(json({ error: "Yalnızca http" }, 400));
    render(<LinkTrace message="" />);
    type("trace-input", "ftp://x");
    fireEvent.click(byId("trace-button"));
    expect((await screen.findByTestId("trace-error")).textContent).toBe("Yalnızca http");
  });
});

describe("Quiz", () => {
  it.each(["kolay", "orta", "zor"] as const)("%s seviyede doğru cevapları sayar ve baştan başlatır", (level) => {
    render(<Quiz />);
    fireEvent.click(byId(`quiz-level-${level}`));
    for (const question of QUIZ[level]) {
      fireEvent.click(byId(question.scam ? "quiz-scam" : "quiz-safe"));
      expect(byId("quiz-feedback").textContent).toContain("Doğru!");
      fireEvent.click(byId("quiz-next"));
    }
    expect(byId("quiz-score").textContent).toBe(`${QUIZ[level].length}/${QUIZ[level].length}`);
    expect(byId("quiz-verdict").textContent).toContain("Çok iyi");
    fireEvent.click(byId("quiz-restart"));
    expect(byId("quiz-progress").textContent).toContain("1/20");
  });

  it("yanlış cevapları puana eklemez, sonda başka seviyeye dönülür", () => {
    render(<Quiz />);
    fireEvent.click(byId("quiz-level-kolay"));
    for (const question of QUIZ.kolay) {
      fireEvent.click(byId(question.scam ? "quiz-safe" : "quiz-scam"));
      expect(byId("quiz-feedback").textContent).toContain("Yanlış.");
      fireEvent.click(byId("quiz-next"));
    }
    expect(byId("quiz-score").textContent).toBe("0/20");
    expect(byId("quiz-verdict").textContent).toContain("Dikkatli ol");
    fireEvent.click(byId("quiz-change-level"));
    expect(byId("quiz-level-zor")).toBeTruthy();
  });
});

describe("site çerçevesi", () => {
  it("aktif menü öğesini işaretler ve alt bilgiyi gösterir", () => {
    const { container } = render(
      <>
        <SiteHeader />
        <SiteFooter />
      </>,
    );
    expect(container.querySelector('[aria-current="page"]')?.textContent).toContain("Analiz");
    expect(container.querySelector("footer")).toBeTruthy();
  });
});

describe("analiz sayfası", () => {
  it("örnek seçip analiz eder, sonra hedefleri kontrol eder", async () => {
    const fetch = fakeFetch(json({}), json(RESULT));
    render(<AnalysisPage />);
    fireEvent.click(byId("example-odul"));
    fireEvent.click(byId("analyze-button"));
    await screen.findByTestId("result");

    fireEvent.click(byId("follow-links"));
    await waitFor(() => expect(fetch.mock.calls.at(-1)![1]!.body).toContain('"followLinks":true'));
  });

  it("sunucuya ulaşılamazsa uyarır ve motoru çevrimdışı gösterir", async () => {
    fakeFetch(new Error("kopuk"));
    render(<AnalysisPage />);
    type("message-input", "hemen");
    fireEvent.click(byId("analyze-button"));
    expect((await screen.findByTestId("error")).textContent).toBe("Sunucuya ulaşılamadı");
    expect(byId("engine-status").textContent).toContain("çevrimdışı");
  });

  it("5000 karakter aşılınca düğme kapanır", () => {
    fakeFetch(json({}));
    render(<AnalysisPage />);
    type("message-input", "a".repeat(5001));
    expect((byId("analyze-button") as HTMLButtonElement).disabled).toBe(true);
    expect(byId("char-count").textContent).toContain("en fazla 5000");
  });
});

describe("geçmiş sayfası", () => {
  const entry = (id: number, summary: string, score: number, level: string) => ({
    id,
    summary,
    score,
    level,
    createdAt: id === 1 ? "2026-12-25T10:00:00Z" : "bozuk-tarih",
  });
  const ENTRIES = [entry(1, "bit.ly/abc hemen", 60, "YUKSEK"), entry(2, "toplantı yarın", 0, "DUSUK")];

  it("özetler, arar (ı/i farkı olmadan), süzer ve siler", async () => {
    fakeFetch(json(ENTRIES), json({}), json({}));
    render(<HistoryPage />);
    await screen.findByTestId("history-list");
    expect(byId("stat-average").textContent).toContain("30/100");

    type("history-search", "BIT.LY");
    expect(texts("history-summary")).toEqual(["bit.ly/abc hemen"]);
    type("history-filter", "DUSUK");
    expect(byId("history-no-match")).toBeTruthy();
    type("history-search", "");
    expect(texts("history-summary")).toEqual(["toplantı yarın"]);

    fireEvent.click(byId("history-delete"));
    await waitFor(() => expect(byId("stat-total").textContent).toContain("1"));
    fireEvent.click(byId("history-clear"));
    expect(await screen.findByTestId("history-empty")).toBeTruthy();
  });

  it.each(["history-delete", "history-clear", "history-csv"])("%s başarısız olursa hata gösterir", async (button) => {
    fakeFetch(json(ENTRIES), json({}, 500));
    render(<HistoryPage />);
    await screen.findByTestId("history-list");
    fireEvent.click(screen.getAllByTestId(button)[0]);
    expect((await screen.findByTestId("error")).textContent).toMatch(/silinemedi|alınamadı/);
  });

  it("liste alınamazsa hata gösterir", async () => {
    fakeFetch(json({}, 500));
    render(<HistoryPage />);
    expect((await screen.findByTestId("error")).textContent).toBe("Geçmiş alınamadı");
  });

  it("grafikler boş olmayan geçmişte çizilir", () => {
    const { container } = render(<HistoryCharts entries={ENTRIES as never} />);
    expect(container.querySelector("svg")).toBeTruthy();
  });
});
