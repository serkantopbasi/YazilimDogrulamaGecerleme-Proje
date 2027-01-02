"use client";

import Image from "next/image";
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
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-x-6 gap-y-2 px-5 py-2">
        <Link href="/" data-testid="brand" className="flex items-center gap-2.5">
          <Image src="/logo.png" alt="" width={48} height={48} loading="eager" className="h-12 w-12 drop-shadow-md" />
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
