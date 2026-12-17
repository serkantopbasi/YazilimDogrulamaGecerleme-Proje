import type { Metadata } from "next";
import { PIPELINE } from "@/lib/rules";

export const metadata: Metadata = {
  title: "Proje ve pipeline · GüvenliNet",
  description: "Projenin CI/CD akışı ve kullanılan teknolojiler",
};

const STACK = [
  { id: "backend", title: "Backend", detail: "Java 21, Maven, JDK HttpServer, H2 (JDBC)" },
  { id: "frontend", title: "Frontend", detail: "Next.js, React, Tailwind CSS" },
  { id: "test", title: "Test", detail: "JUnit 5, Selenium (Page Object), AI Agent (Groq)" },
  { id: "ci", title: "CI/CD", detail: "GitHub Actions, Docker, Render" },
] as const;

export default function ProjectPage() {
  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-4xl px-5 py-8 sm:py-12">
        <header>
          <h1 className="text-xl font-bold tracking-tight">Proje ve pipeline</h1>
          <p className="mt-1 max-w-2xl text-sm text-slate-400">
            Yazılım Doğrulama ve Geçerleme dersi için geliştirildi. Her değişiklik, yayına çıkmadan önce aşağıdaki
            zincirden geçer; bir adım kırmızıysa sonraki adımlar çalışmaz.
          </p>
        </header>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-500">CI/CD akışı</h2>
          <ol data-testid="pipeline" className="mt-3 space-y-3">
            {PIPELINE.map((step, i) => (
              <li
                key={step.id}
                data-testid="pipeline-step"
                className="flex items-start gap-4 rounded-2xl border border-slate-800 bg-slate-900/60 p-4"
              >
                <span
                  aria-hidden
                  className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full border border-blue-500/40 bg-blue-500/10 font-mono text-sm text-blue-300"
                >
                  {i + 1}
                </span>
                <div>
                  <p data-testid="pipeline-title" className="font-medium text-slate-200">
                    {step.title}
                  </p>
                  <p className="mt-0.5 text-sm text-slate-400">{step.detail}</p>
                </div>
              </li>
            ))}
          </ol>
        </section>

        <section className="mt-8">
          <h2 className="text-xs font-semibold uppercase tracking-widest text-slate-500">Teknolojiler</h2>
          <ul data-testid="stack" className="mt-3 grid gap-3 sm:grid-cols-2">
            {STACK.map((s) => (
              <li key={s.id} className="rounded-2xl border border-slate-800 bg-slate-900/60 p-4">
                <p className="font-medium text-slate-200">{s.title}</p>
                <p className="mt-0.5 text-sm text-slate-400">{s.detail}</p>
              </li>
            ))}
          </ul>
        </section>
      </main>
    </div>
  );
}
