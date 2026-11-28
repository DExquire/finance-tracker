import type { Category } from './api'

/** Stable color per category — used by the donut chart and the row monograms. */
export const CATEGORY_COLOR: Record<Category, string> = {
  SALARY: '#22d3ee',
  FOOD: '#2fe6a8',
  TRANSPORT: '#8b7bf6',
  HOUSING: '#38bdf8',
  ENTERTAINMENT: '#fbbf24',
  HEALTH: '#fb7185',
  SHOPPING: '#f472b6',
  UTILITIES: '#34d399',
  OTHER: '#94a3b8'
}

export function categoryColor(c: string): string {
  return CATEGORY_COLOR[c as Category] ?? '#94a3b8'
}

/** Two-letter monogram for a category's round glyph. */
export function monogram(c: string): string {
  return (c || '?').slice(0, 2).toUpperCase()
}
