import type { AnalysisResult } from "@/lib/analyze";

/** Analiz edilen mesajı, riskli ifadeler işaretli olarak gösterir. */
export function HighlightedMessage({ text, highlights }: { text: string; highlights: AnalysisResult["highlights"] }) {
  const parts: React.ReactNode[] = [];
  let at = 0;
  for (const h of highlights) {
    parts.push(text.slice(at, h.start));
    parts.push(
      <mark
        key={h.start}
        data-testid="highlight"
        title={h.ruleIds.join(", ")}
        className="rounded bg-amber-400/25 px-0.5 text-amber-100 underline decoration-amber-400 decoration-2 underline-offset-4"
      >
        {text.slice(h.start, h.end)}
      </mark>,
    );
    at = h.end;
  }
  parts.push(text.slice(at));
  return (
    <p data-testid="highlighted-message" className="whitespace-pre-wrap break-words font-mono text-sm text-slate-300">
      {parts}
    </p>
  );
}
