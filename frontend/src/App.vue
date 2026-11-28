<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useFinanceStore } from './stores/finance'
import { useAuthStore } from './stores/auth'
import { useI18n } from './i18n'
import { theme, toggleTheme } from './theme'
import { money, signedMoney, formatDate, formatDayHead } from './format'
import { categoryColor, monogram } from './categories'
import {
  TYPES, CATEGORIES, ACCOUNTS,
  type TransactionResponse, type TransactionInput
} from './api'
import LoginView from './components/LoginView.vue'
import TxForm from './components/TxForm.vue'
import SelectBox from './components/SelectBox.vue'
import DonutChart from './components/DonutChart.vue'
import CashFlowChart from './components/CashFlowChart.vue'

const store = useFinanceStore()
const auth = useAuthStore()
const { t, locale, setLocale } = useI18n()

const editing = ref<TransactionResponse | null>(null)
const showForm = ref(false)

// Load once authenticated (reads require a valid JWT).
watch(() => auth.isAuthed, (v) => { if (v) store.load() }, { immediate: true })

/* ---- filter option lists ---- */
const typeOptions = computed(() => [
  { value: '', label: t('filter.allTypes') },
  ...TYPES.map((v) => ({ value: v as string, label: t('type.' + v) }))
])
const categoryOptions = computed(() => [
  { value: '', label: t('filter.allCategories') },
  ...CATEGORIES.map((v) => ({ value: v as string, label: t('cat.' + v) }))
])
const accountOptions = computed(() => [
  { value: '', label: t('filter.allAccounts') },
  ...ACCOUNTS.map((v) => ({ value: v as string, label: t('acc.' + v) }))
])

/* ---- debounced search ---- */
let searchTimer: ReturnType<typeof setTimeout> | undefined
function onSearch(v: string) {
  store.filters.q = v
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => store.applyFilters(), 300)
}
function setFilter(key: 'type' | 'category' | 'account' | 'from' | 'to', v: string) {
  store.filters[key] = v
  store.applyFilters()
}

/* ---- hero figures ---- */
const net = computed(() => (store.stats ? store.stats.income - store.stats.expenses : 0))
const savingsPct = computed(() => {
  const sr = store.stats?.savingsRate ?? 0
  // accept either a 0..1 ratio or an already-scaled percentage
  return Math.abs(sr) <= 1 ? sr * 100 : sr
})

/* ---- group transactions by date, preserving backend order ---- */
interface DayGroup { date: string; items: TransactionResponse[]; total: number }
const grouped = computed<DayGroup[]>(() => {
  const groups: DayGroup[] = []
  const index = new Map<string, DayGroup>()
  for (const tx of store.items) {
    let g = index.get(tx.date)
    if (!g) {
      g = { date: tx.date, items: [], total: 0 }
      index.set(tx.date, g)
      groups.push(g)
    }
    g.items.push(tx)
    g.total += tx.type === 'INCOME' ? tx.amount : -tx.amount
  }
  return groups
})

/* ---- modal + crud ---- */
function openNew() { editing.value = null; showForm.value = true }
function openEdit(tx: TransactionResponse) { editing.value = tx; showForm.value = true }
async function onSave(payload: { input: TransactionInput; id?: number }) {
  await store.save(payload.input, payload.id)
  showForm.value = false
}
async function onDelete(tx: TransactionResponse) {
  if (!auth.isAdmin) return
  await store.remove(tx.id)
}

function monoStyle(cat: string) {
  const c = categoryColor(cat)
  return { background: `color-mix(in srgb, ${c} 18%, transparent)`, color: c }
}
</script>

<template>
  <LoginView v-if="!auth.isAuthed" />

  <div class="app" v-else>
    <!-- top bar -->
    <header class="topbar">
      <div class="brand">
        <div class="logo">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 17l5-5 4 4 7-8" /><path d="M16 8h5v5" />
          </svg>
        </div>
        <div>
          <h1>{{ t('app.title') }} <span class="accent">{{ t('app.titleAccent') }}</span></h1>
          <span class="tag">{{ t('app.tagline') }}</span>
        </div>
      </div>
      <div class="toolset">
        <button class="ghost ticon" @click="toggleTheme()" :title="theme === 'dark' ? 'Light mode' : 'Dark mode'">
          {{ theme === 'dark' ? '☀' : '☾' }}
        </button>
        <div class="langsw">
          <button class="ghost" :class="{ active: locale === 'en' }" @click="setLocale('en')">EN</button>
          <button class="ghost" :class="{ active: locale === 'de' }" @click="setLocale('de')">DE</button>
        </div>
        <span class="userchip">{{ auth.username }} · <span class="role">{{ auth.role }}</span></span>
        <button class="ghost" @click="auth.logout()">{{ t('header.logout') }}</button>
        <button v-if="auth.canWrite" @click="openNew">{{ t('header.add') }}</button>
      </div>
    </header>

    <!-- overview: balance hero + income/expense figures -->
    <section class="overview" v-if="store.stats">
      <div class="card hero">
        <div class="lbl">{{ t('hero.balance') }}</div>
        <div class="balance tnum" :class="{ neg: store.stats.balance < 0 }">{{ money(store.stats.balance) }}</div>
        <span class="pill" :class="net >= 0 ? 'up' : 'down'">
          <svg v-if="net >= 0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M6 15l6-6 6 6"/></svg>
          <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9l6 6 6-6"/></svg>
          {{ t('hero.net') }} {{ signedMoney(net, net >= 0 ? '+' : '-') }}
        </span>
        <div class="savings">{{ t('hero.savings') }}: <b>{{ Math.round(savingsPct) }}%</b></div>
      </div>

      <div class="card figure inc">
        <div class="lbl">
          <span class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M12 19V5"/><path d="M5 12l7-7 7 7"/></svg></span>
          {{ t('hero.income') }}
        </div>
        <div class="amt tnum">{{ money(store.stats.income) }}</div>
        <div class="meta">{{ t('hero.period') }}</div>
      </div>

      <div class="card figure exp">
        <div class="lbl">
          <span class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M12 5v14"/><path d="M19 12l-7 7-7-7"/></svg></span>
          {{ t('hero.expenses') }}
        </div>
        <div class="amt tnum">{{ money(store.stats.expenses) }}</div>
        <div class="meta">{{ t('hero.period') }}</div>
      </div>
    </section>

    <!-- charts -->
    <section class="charts" v-if="store.stats">
      <DonutChart :data="store.stats.byCategory" />
      <CashFlowChart :data="store.stats.monthly" />
    </section>

    <!-- filters -->
    <div class="toolbar">
      <div class="search">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M21 21l-4-4"/></svg>
        <input :value="store.filters.q" @input="onSearch(($event.target as HTMLInputElement).value)" :placeholder="t('filter.search')" />
      </div>
      <SelectBox class="filter-sb" :model-value="store.filters.type" :options="typeOptions" @update:model-value="setFilter('type', $event)" />
      <SelectBox class="filter-sb" :model-value="store.filters.category" :options="categoryOptions" @update:model-value="setFilter('category', $event)" />
      <SelectBox class="filter-sb" :model-value="store.filters.account" :options="accountOptions" @update:model-value="setFilter('account', $event)" />
      <div class="daterange">
        <span>{{ t('filter.from') }}</span>
        <input type="date" :value="store.filters.from" @change="setFilter('from', ($event.target as HTMLInputElement).value)" />
        <span>{{ t('filter.to') }}</span>
        <input type="date" :value="store.filters.to" @change="setFilter('to', ($event.target as HTMLInputElement).value)" />
      </div>
      <button class="ghost" @click="store.clearFilters()">{{ t('filter.clear') }}</button>
    </div>

    <!-- transaction list -->
    <div class="card listwrap">
      <div class="chart-head" style="padding:4px 6px 12px">
        <h2>{{ t('list.title') }}</h2>
        <span class="sub" v-if="store.stats">{{ t('list.count', { n: store.totalElements }) }}</span>
      </div>

      <p v-if="store.error" class="err" style="color:var(--expense);padding:0 6px 10px;margin:0">{{ store.error }}</p>

      <template v-if="grouped.length">
        <div class="daygroup" v-for="g in grouped" :key="g.date">
          <div class="dayhead">
            <span>{{ formatDayHead(g.date) }}</span>
            <span class="daytotal" :style="{ color: g.total >= 0 ? 'var(--income)' : 'var(--expense)' }">
              {{ signedMoney(g.total, g.total >= 0 ? '+' : '-') }}
            </span>
          </div>

          <div class="txrow" v-for="tx in g.items" :key="tx.id">
            <div class="mono-ico" :style="monoStyle(tx.category)">{{ monogram(t('cat.' + tx.category)) }}</div>
            <div class="txmain">
              <div class="desc">{{ tx.description }}</div>
              <div class="sub">
                <span>{{ t('cat.' + tx.category) }}</span>
                <span class="sep">·</span>
                <span>{{ t('acc.' + tx.account) }}</span>
                <span class="sep">·</span>
                <span>{{ formatDate(tx.date) }}</span>
                <template v-if="tx.note"><span class="sep">·</span><span class="txnote">{{ tx.note }}</span></template>
              </div>
            </div>
            <div class="txamt tnum" :class="tx.type === 'INCOME' ? 'inc' : 'exp'">
              {{ signedMoney(tx.amount, tx.type === 'INCOME' ? '+' : '-') }}
            </div>
            <div class="txactions">
              <template v-if="auth.canWrite">
                <button class="iconbtn" @click="openEdit(tx)" :aria-label="t('common.save')">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg>
                </button>
                <button v-if="auth.isAdmin" class="iconbtn del" @click="onDelete(tx)" :aria-label="t('common.delete')">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M8 6V4h8v2"/><path d="M19 6l-1 14H6L5 6"/></svg>
                </button>
              </template>
              <span v-else class="dim" style="font-size:11px">{{ t('list.readOnly') }}</span>
            </div>
          </div>
        </div>
      </template>

      <div v-else class="empty">
        <div class="em-ico">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="5" width="20" height="14" rx="2.5"/><path d="M2 10h20"/></svg>
        </div>
        {{ store.loading ? t('common.loading') : t('list.empty') }}
      </div>

      <!-- pager -->
      <div class="pager" v-if="store.totalPages > 1">
        <button class="ghost" :disabled="store.page <= 0" @click="store.goToPage(store.page - 1)">{{ t('pager.prev') }}</button>
        <span class="pginfo">{{ t('pager.page', { page: store.page + 1, total: store.totalPages }) }}</span>
        <button class="ghost" :disabled="store.page >= store.totalPages - 1" @click="store.goToPage(store.page + 1)">{{ t('pager.next') }}</button>
      </div>
    </div>

    <!-- add / edit modal (USER + ADMIN) -->
    <div class="overlay" v-if="showForm && auth.canWrite" @click.self="showForm = false">
      <TxForm class="modal" :model="editing" @save="onSave" @cancel="showForm = false" />
    </div>
  </div>
</template>
