import type { Metadata } from "next";
import { Quiz } from "@/components/Quiz";

export const metadata: Metadata = {
  title: "Test et · GüvenliNet",
  description: "Bu mesaj dolandırıcılık mı? Kendini dene.",
};

export default function QuizPage() {
  return (
    <div className="console-bg flex-1">
      <main className="mx-auto w-full max-w-3xl px-5 py-8 sm:py-12">
        <header>
          <h1 className="text-xl font-bold tracking-tight">Bu mesaj dolandırıcılık mı?</h1>
          <p className="mt-1 text-sm text-slate-400">
            Mesajı oku, kararını ver. Cevabından sonra GüvenliNet kurallarının ne gördüğünü de gösteririz.
          </p>
        </header>
        <Quiz />
      </main>
    </div>
  );
}
