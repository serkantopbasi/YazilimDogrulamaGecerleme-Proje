"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

export const NAV_ITEMS = [
  { href: "/", label: "Ana sayfa", id: "anasayfa" },
  { href: "/analiz", label: "Analiz", id: "analiz" },
  { href: "/gecmis", label: "Geçmiş", id: "gecmis" },
  { href: "/istatistik", label: "İstatistik", id: "istatistik" },
  { href: "/nasil-calisir", label: "Nasıl çalışır", id: "nasil-calisir" },
  { href: "/rehber", label: "Rehber", id: "rehber" },
  { href: "/test", label: "Test et", id: "test" },
] as const;

/** Üstte yapışık, saydam menü çubuğu; dar ekranda menü ikinci satıra iner. */
export function SiteHeader() {
  const pathname = usePathname();
  return (
    <header className="glass glass-strong sticky top-0 z-20 border-x-0 border-t-0">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-x-6 gap-y-2 px-5 py-3">
        <Link href="/" data-testid="brand" className="flex items-center gap-2.5">
          <span
            aria-hidden
            className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-blue-600 to-indigo-600 text-white shadow-lg shadow-blue-600/30"
          >
            <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="2">
              <path d="M12 3l7 3v5c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6l7-3z" strokeLinejoin="round" />
              <path d="M9 12l2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </span>
          <span className="text-lg font-bold tracking-tight">GüvenliNet</span>
        </Link>

        <nav aria-label="Ana menü" data-testid="nav" className="flex flex-wrap gap-1">
          {NAV_ITEMS.map((item) => {
            const active = pathname === item.href;
            return (
              <Link
                key={item.href}
                href={item.href}
                data-testid={`nav-${item.id}`}
                aria-current={active ? "page" : undefined}
                className={`rounded-full px-3 py-1.5 text-sm font-medium transition ${
                  active ? "bg-slate-900 text-white" : "text-slate-600 hover:bg-slate-900/5 hover:text-slate-900"
                }`}
              >
                {item.label}
              </Link>
            );
          })}
        </nav>
      </div>
    </header>
  );
}
