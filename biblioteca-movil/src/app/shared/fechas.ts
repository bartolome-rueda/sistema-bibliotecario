/** "2026-11-10" -> Date local (evita el corrimiento de un dia que produce new Date("2026-11-10")). */
export function fechaLocal(iso: string | null | undefined): Date | null {
  if (!iso) { return null; }
  const [a, m, d] = iso.split('-').map(Number);
  return new Date(a, m - 1, d);
}

const FORMATO = new Intl.DateTimeFormat('es', { day: '2-digit', month: 'short', year: 'numeric' });

/** "2026-11-10" -> "10 nov 2026" */
export function fechaCorta(iso: string | null | undefined): string {
  const f = fechaLocal(iso);
  return f ? FORMATO.format(f).replace(/\./g, '') : '—';
}

/** Texto de vencimiento segun los dias que faltan (negativo = ya vencio). */
export function textoVencimiento(dias: number | null | undefined): string {
  if (dias === null || dias === undefined) { return ''; }
  if (dias === 0) { return 'Vence hoy'; }
  if (dias === 1) { return 'Vence mañana'; }
  if (dias > 1) { return `Vence en ${dias} días`; }
  if (dias === -1) { return 'Venció ayer'; }
  return `Venció hace ${-dias} días`;
}
