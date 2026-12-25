import { vi } from "vitest";

/** fetch yerine geçer; her çağrıda sıradaki yanıtı döner. Error verilirse ağ hatası olur. */
export function fakeFetch(...answers: (Response | Error)[]) {
  const mock = vi.fn<(url: string, init?: RequestInit) => Promise<Response>>(async () => {
    const next = answers.length > 1 ? answers.shift()! : answers[0];
    if (next instanceof Error) throw next;
    return next.clone();
  });
  vi.stubGlobal("fetch", mock);
  return mock;
}

export const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status });
