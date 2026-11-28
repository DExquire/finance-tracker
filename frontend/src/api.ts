/* ======================================================================
   API client — Bearer token from localStorage, typed calls.
   Paginated list reads .content. Matches the finance-tracker contract.
   ====================================================================== */

export type TxType = 'INCOME' | 'EXPENSE'
export type Category =
  | 'SALARY' | 'FOOD' | 'TRANSPORT' | 'HOUSING' | 'ENTERTAINMENT'
  | 'HEALTH' | 'SHOPPING' | 'UTILITIES' | 'OTHER'
export type Account = 'CHECKING' | 'SAVINGS' | 'CARD' | 'CASH'

export const CATEGORIES: Category[] = [
  'SALARY', 'FOOD', 'TRANSPORT', 'HOUSING', 'ENTERTAINMENT',
  'HEALTH', 'SHOPPING', 'UTILITIES', 'OTHER'
]
export const ACCOUNTS: Account[] = ['CHECKING', 'SAVINGS', 'CARD', 'CASH']
export const TYPES: TxType[] = ['INCOME', 'EXPENSE']

export interface TransactionResponse {
  id: number
  description: string
  amount: number
  type: TxType
  category: Category
  account: Account
  date: string            // YYYY-MM-DD
  note: string | null
  createdAt: string
  updatedAt: string
}

/** Payload for create/update — the server owns id/createdAt/updatedAt. */
export interface TransactionInput {
  description: string
  amount: number
  type: TxType
  category: Category
  account: Account
  date: string
  note: string | null
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface CategoryTotal { category: Category; total: number }
export interface MonthlyFlow { month: string; income: number; expense: number }

export interface Stats {
  balance: number
  income: number
  expenses: number
  savingsRate: number
  byCategory: CategoryTotal[]
  monthly: MonthlyFlow[]
}

export interface AuthResult {
  token: string
  username: string
  role: string
}

export interface TxQuery {
  type?: string
  category?: string
  account?: string
  q?: string
  from?: string
  to?: string
  page?: number
  size?: number
}

const API_BASE = import.meta.env.VITE_API_BASE || '/api'
const BASE = `${API_BASE}/transactions`

/* ---- JWT token handling ---- */
let token: string | null = localStorage.getItem('token')
export function setToken(t: string | null) {
  token = t
  if (t) localStorage.setItem('token', t)
  else localStorage.removeItem('token')
}
export function getToken() { return token }

function headers(withBody = false): Record<string, string> {
  const h: Record<string, string> = {}
  if (withBody) h['Content-Type'] = 'application/json'
  if (token) h['Authorization'] = `Bearer ${token}`
  return h
}

async function json<T>(r: Response): Promise<T> {
  if (!r.ok) {
    let msg = `${r.status} ${r.statusText}`
    try {
      const body = await r.json()
      if (body?.message) msg = body.message
    } catch {
      /* ignore non-JSON error bodies */
    }
    throw new Error(msg)
  }
  return r.status === 204 ? (undefined as T) : r.json()
}

function qs(params: TxQuery): string {
  const sp = new URLSearchParams()
  if (params.type) sp.set('type', params.type)
  if (params.category) sp.set('category', params.category)
  if (params.account) sp.set('account', params.account)
  if (params.q) sp.set('q', params.q)
  if (params.from) sp.set('from', params.from)
  if (params.to) sp.set('to', params.to)
  if (params.page != null) sp.set('page', String(params.page))
  if (params.size != null) sp.set('size', String(params.size))
  const s = sp.toString()
  return s ? `?${s}` : ''
}

export const auth = {
  login: (username: string, password: string) =>
    fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    }).then(json<AuthResult>)
}

export const api = {
  list: (params: TxQuery = {}) =>
    fetch(`${BASE}${qs(params)}`, { headers: headers() }).then(json<PageResponse<TransactionResponse>>),
  get: (id: number) =>
    fetch(`${BASE}/${id}`, { headers: headers() }).then(json<TransactionResponse>),
  stats: () =>
    fetch(`${BASE}/stats`, { headers: headers() }).then(json<Stats>),
  create: (t: TransactionInput) =>
    fetch(BASE, { method: 'POST', headers: headers(true), body: JSON.stringify(t) }).then(json<TransactionResponse>),
  update: (id: number, t: TransactionInput) =>
    fetch(`${BASE}/${id}`, { method: 'PUT', headers: headers(true), body: JSON.stringify(t) }).then(json<TransactionResponse>),
  remove: (id: number) =>
    fetch(`${BASE}/${id}`, { method: 'DELETE', headers: headers() }).then(json<void>)
}
