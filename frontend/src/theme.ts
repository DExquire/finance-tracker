import { ref } from 'vue'

export type Theme = 'light' | 'dark'

// Fintech apps are dark-first: default to dark when no saved preference exists.
const stored = localStorage.getItem('theme') as Theme | null
export const theme = ref<Theme>(stored ?? 'dark')

export function applyTheme() {
  document.documentElement.setAttribute('data-theme', theme.value)
}

export function toggleTheme() {
  theme.value = theme.value === 'light' ? 'dark' : 'light'
  localStorage.setItem('theme', theme.value)
  applyTheme()
}

// apply persisted (or default-dark) theme on load
applyTheme()
