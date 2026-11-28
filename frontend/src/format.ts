import { locale } from './i18n'

// Reading locale.value inside these keeps templates/computeds reactive to language changes.
function intlLocale(): string {
  return locale.value === 'de' ? 'de-DE' : 'en-US'
}

/** Currency formatting — EUR, localized grouping/decimal separators. */
export function money(n: number): string {
  return new Intl.NumberFormat(intlLocale(), {
    style: 'currency',
    currency: 'EUR',
    maximumFractionDigits: 2
  }).format(Number.isFinite(n) ? n : 0)
}

/** Signed currency, e.g. +€1,200.00 / −€48.90 (uses a true minus sign). */
export function signedMoney(n: number, sign: '+' | '-'): string {
  return (sign === '+' ? '+' : '−') + money(Math.abs(n))
}

/** Full date from an ISO yyyy-mm-dd string. */
export function formatDate(iso: string): string {
  if (!iso) return ''
  const d = new Date(iso + 'T00:00:00')
  if (Number.isNaN(d.getTime())) return iso
  return new Intl.DateTimeFormat(intlLocale(), { day: 'numeric', month: 'short', year: 'numeric' }).format(d)
}

/** Weekday + day label used in day-group headers. */
export function formatDayHead(iso: string): string {
  if (!iso) return ''
  const d = new Date(iso + 'T00:00:00')
  if (Number.isNaN(d.getTime())) return iso
  return new Intl.DateTimeFormat(intlLocale(), { weekday: 'long', day: 'numeric', month: 'long' }).format(d)
}

/** Short month label from a "yyyy-mm" string, for the cash-flow bar axis. */
export function monthLabel(ym: string): string {
  const [y, m] = (ym || '').split('-').map(Number)
  if (!y || !m) return ym
  const d = new Date(y, m - 1, 1)
  return new Intl.DateTimeFormat(intlLocale(), { month: 'short' }).format(d)
}

export function percent(n: number): string {
  return new Intl.NumberFormat(intlLocale(), { style: 'percent', maximumFractionDigits: 0 }).format(n / 100)
}
