const KEY = "guvenlinet-client-id";
let memoryId: string | null = null;

function newId(): string {
  // randomUUID yalnızca güvenli bağlamda (https veya localhost) vardır.
  if (typeof crypto.randomUUID === "function") return crypto.randomUUID();
  return "10000000-1000-4000-8000-100000000000".replace(/[018]/g, (c) =>
    (Number(c) ^ (crypto.getRandomValues(new Uint8Array(1))[0] & (15 >> (Number(c) / 4)))).toString(16),
  );
}

/** Bu tarayıcının anonim kimliği; geçmişin yalnızca sahibine görünmesini sağlar. Kişisel bilgi içermez. */
export function clientId(): string {
  try {
    let id = localStorage.getItem(KEY);
    if (!id) {
      id = newId();
      localStorage.setItem(KEY, id);
    }
    return id;
  } catch {
    // Depolama kapalıysa kimlik yalnızca bu sekme açıkken geçerlidir.
    memoryId ??= newId();
    return memoryId;
  }
}
