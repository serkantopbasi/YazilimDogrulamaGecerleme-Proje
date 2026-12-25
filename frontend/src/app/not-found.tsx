import Link from "next/link";

export default function NotFound() {
  return (
    <div className="console-bg flex flex-1 items-center justify-center">
      <main className="mx-auto w-full max-w-md px-5 py-16 text-center">
        <p data-testid="not-found-code" className="font-mono text-6xl font-bold text-blue-400">
          404
        </p>
        <h1 className="mt-4 text-xl font-bold tracking-tight">Sayfa bulunamadı</h1>
        <p className="mt-2 text-sm text-slate-400">Aradığın sayfa taşınmış veya hiç var olmamış olabilir.</p>
        <Link
          href="/"
          data-testid="not-found-home"
          className="mt-6 inline-block rounded-xl bg-blue-500 px-6 py-3 font-semibold text-slate-950 transition hover:bg-blue-400"
        >
          Analiz sayfasına dön
        </Link>
      </main>
    </div>
  );
}
