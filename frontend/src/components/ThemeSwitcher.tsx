"use client";

import { useEffect, useSyncExternalStore } from "react";

export const THEMES = [
  { id: "aurora", label: "Aurora", color: "#6366f1" },
  { id: "okyanus", label: "Okyanus", color: "#06b6d4" },
  { id: "gunbatimi", label: "Gün batımı", color: "#f97316" },
  { id: "orman", label: "Orman", color: "#10b981" },
  { id: "menekse", label: "Menekşe", color: "#a855f7" },
] as const;

const KEY = "guvenlinet-tema";
const EVENT = "guvenlinet-tema-degisti";

function subscribe(callback: () => void) {
  window.addEventListener("storage", callback);
  window.addEventListener(EVENT, callback);
  return () => {
    window.removeEventListener("storage", callback);
    window.removeEventListener(EVENT, callback);
  };
}
const getSnapshot = () => localStorage.getItem(KEY) ?? "aurora";
const getServerSnapshot = () => "aurora";

/** Beş renk temasından birini seçtirir; seçim tarayıcıda saklanır. */
export function ThemeSwitcher() {
  const theme = useSyncExternalStore(subscribe, getSnapshot, getServerSnapshot);

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
  }, [theme]);

  function choose(id: string) {
    localStorage.setItem(KEY, id);
    window.dispatchEvent(new Event(EVENT));
  }

  return (
    <div data-testid="theme-switcher" role="group" aria-label="Renk teması" className="flex items-center gap-2">
      {THEMES.map((t) => (
        <button
          key={t.id}
          type="button"
          title={t.label}
          aria-label={`${t.label} teması`}
          aria-pressed={theme === t.id}
          data-testid={`theme-${t.id}`}
          onClick={() => choose(t.id)}
          className={`h-5 w-5 rounded-full border-2 transition ${
            theme === t.id ? "scale-110 border-white" : "border-transparent opacity-70 hover:opacity-100"
          }`}
          style={{ background: t.color }}
        />
      ))}
    </div>
  );
}
