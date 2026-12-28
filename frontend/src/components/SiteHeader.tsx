"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import type { ReactNode } from "react";
import { ThemeSwitcher } from "./ThemeSwitcher";

const ICON = "h-4.5 w-4.5 shrink-0";
const svg = (d: ReactNode) => (
  <svg viewBox="0 0 24 24" className={ICON} fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden>
    {d}
  </svg>
);

export const NAV_ITEMS = [
  { href: "/", label: "Ana sayfa", id: "anasayfa", icon: svg(<><path d="M3 11l9-8 9 8" /><path d="M5 10v10h14V10" /></>) },
  { href: "/analiz", label: "Analiz", id: "analiz", icon: svg(<><circle cx="11" cy="11" r="7" /><path d="M21 21l-4.3-4.3" /></>) },
  { href: "/gecmis", label: "Geçmiş", id: "gecmis", icon: svg(<><path d="M3 12a9 9 0 1 0 3-6.7" /><path d="M3 4v5h5" /><path d="M12 7v5l3 2" /></>) },
  { href: "/istatistik", label: "İstatistik", id: "istatistik", icon: svg(<><path d="M5 20V10M12 20V4M19 20v-7" /></>) },
  { href: "/nasil-calisir", label: "Nasıl çalışır", id: "nasil-calisir", icon: svg(<><path d="M4 6h16M4 12h16M4 18h10" /></>) },
  { href: "/rehber", label: "Rehber", id: "rehber", icon: svg(<><path d="M5 4h10l4 4v12H5z" /><path d="M9 12h6M9 16h6" /></>) },
  { href: "/test", label: "Test et", id: "test", icon: svg(<><circle cx="12" cy="12" r="9" /><path d="M9.5 9.5a2.5 2.5 0 1 1 3.5 2.3c-.7.3-1 .9-1 1.7" /><path d="M12 17h.01" /></>) },
  { href: "/proje", label: "Proje", id: "proje", icon: svg(<><path d="M12 3l9 5-9 5-9-5 9-5z" /><path d="M3 13l9 5 9-5" /></>) },
] as const;

/** Masaüstünde sol kenar çubuğu, dar ekranda üst çubuk. */
export function SiteHeader() {
  const pathname = usePathname();
  return (
    <aside className="glass-strong z-20 border-b lg:fixed lg:inset-y-0 lg:left-0 lg:flex lg:w-64 lg:flex-col lg:border-b-0 lg:border-r">
      <div className="flex items-center gap-4 px-5 py-4 lg:px-6 lg:py-6">
        <Link href="/" data-testid="brand" className="flex items-center gap-3">
          <span
            aria-hidden
            className="flex h-10 w-10 items-center justify-center rounded-xl border border-blue-500/40 bg-blue-500/15 text-blue-300 shadow-[0_0_24px_-4px_var(--color-blue-500)]"
          >
            <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="2">
              <path d="M12 3l7 3v5c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6l7-3z" strokeLinejoin="round" />
              <path d="M9 12l2 2 4-4" strokeLinecap="round" strokeLinejoin="round" />
            </svg>
          </span>
          <span className="leading-tight">
            <span className="block text-lg font-bold tracking-tight">GüvenliNet</span>
            <span className="hidden text-[11px] text-slate-400 lg:block">Tehdit analiz paneli</span>
          </span>
        </Link>
      </div>

      <nav aria-label="Ana menü" data-testid="nav" className="flex flex-wrap gap-1 px-3 pb-3 lg:flex-1 lg:flex-col lg:flex-nowrap lg:px-4 lg:pb-0">
        {NAV_ITEMS.map((item) => {
          const active = pathname === item.href;
          return (
            <Link
              key={item.href}
              href={item.href}
              data-testid={`nav-${item.id}`}
              aria-current={active ? "page" : undefined}
              className={`flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm transition ${
                active
                  ? "bg-blue-500/15 text-blue-300 shadow-[inset_0_0_0_1px_color-mix(in_srgb,var(--color-blue-500)_35%,transparent)]"
                  : "text-slate-400 hover:bg-white/5 hover:text-slate-100"
              }`}
            >
              {item.icon}
              {item.label}
            </Link>
          );
        })}
      </nav>

      <div className="hidden border-t border-white/5 px-6 py-5 lg:block">
        <p className="mb-3 text-[11px] font-semibold uppercase tracking-widest text-slate-400">Tema</p>
        <ThemeSwitcher />
      </div>
    </aside>
  );
}
