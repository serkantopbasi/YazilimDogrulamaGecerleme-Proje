const RADIUS = 80;
const ARC_LENGTH = Math.PI * RADIUS;

/** Yarım daire risk göstergesi. score null ise boş (henüz analiz yok) görünür. */
export function RiskGauge({ score, color }: { score: number | null; color: string }) {
  const value = score ?? 0;
  const offset = ARC_LENGTH * (1 - value / 100);
  const arc = `M ${100 - RADIUS} 100 A ${RADIUS} ${RADIUS} 0 0 1 ${100 + RADIUS} 100`;
  return (
    <svg viewBox="0 0 200 112" className="w-full" aria-hidden>
      <path d={arc} fill="none" stroke="rgba(148,163,184,0.15)" strokeWidth="14" strokeLinecap="round" />
      <path
        d={arc}
        fill="none"
        stroke={color}
        strokeWidth="14"
        strokeLinecap="round"
        strokeDasharray={ARC_LENGTH}
        strokeDashoffset={offset}
        style={{ transition: "stroke-dashoffset 0.8s ease, stroke 0.4s", filter: `drop-shadow(0 0 6px ${color}88)` }}
      />
      {/* 30 ve 60 puan eşikleri */}
      {[30, 60].map((t) => {
        const angle = Math.PI * (1 - t / 100);
        const x1 = 100 + (RADIUS - 11) * Math.cos(angle);
        const y1 = 100 - (RADIUS - 11) * Math.sin(angle);
        const x2 = 100 + (RADIUS + 11) * Math.cos(angle);
        const y2 = 100 - (RADIUS + 11) * Math.sin(angle);
        return <line key={t} x1={x1} y1={y1} x2={x2} y2={y2} stroke="#070b14" strokeWidth="2.5" />;
      })}
    </svg>
  );
}
