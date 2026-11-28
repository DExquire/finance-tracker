import { defineStore } from 'pinia'
import {
  api,
  type TransactionResponse,
  type TransactionInput,
  type Stats,
  type TxQuery
} from '../api'

interface Filters {
  type: string
  category: string
  account: string
  q: string
  from: string
  to: string
}

const PAGE_SIZE = 20

export const useFinanceStore = defineStore('finance', {
  state: () => ({
    items: [] as TransactionResponse[],
    stats: null as Stats | null,
    page: 0,
    totalPages: 0,
    totalElements: 0,
    loading: false,
    error: '' as string,
    filters: { type: '', category: '', account: '', q: '', from: '', to: '' } as Filters
  }),
  actions: {
    query(): TxQuery {
      const f = this.filters
      return {
        type: f.type || undefined,
        category: f.category || undefined,
        account: f.account || undefined,
        q: f.q.trim() || undefined,
        from: f.from || undefined,
        to: f.to || undefined,
        page: this.page,
        size: PAGE_SIZE
      }
    },
    async load() {
      this.loading = true
      this.error = ''
      try {
        const [pageData, stats] = await Promise.all([api.list(this.query()), api.stats()])
        this.items = pageData.content
        this.page = pageData.page
        this.totalPages = pageData.totalPages
        this.totalElements = pageData.totalElements
        this.stats = stats
      } catch (e) {
        this.error = (e as Error).message || String(e)
      } finally {
        this.loading = false
      }
    },
    async applyFilters() {
      this.page = 0
      await this.load()
    },
    clearFilters() {
      this.filters = { type: '', category: '', account: '', q: '', from: '', to: '' }
      this.applyFilters()
    },
    async goToPage(p: number) {
      if (p < 0 || p >= this.totalPages) return
      this.page = p
      await this.load()
    },
    async save(input: TransactionInput, id?: number) {
      if (id != null) await api.update(id, input)
      else await api.create(input)
      await this.load()
    },
    async remove(id: number) {
      await api.remove(id)
      // if the last row on a page was removed, step back a page
      if (this.items.length === 1 && this.page > 0) this.page -= 1
      await this.load()
    }
  }
})
