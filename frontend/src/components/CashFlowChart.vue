<script setup lang="ts">
import { computed } from 'vue'
import type { MonthlyFlow } from '../api'
import { useI18n } from '../i18n'
import { money, monthLabel } from '../format'

const props = defineProps<{ data: MonthlyFlow[] }>()
const { t } = useI18n()

// Layout constants in the SVG's own coordinate system.
const GROUP_W = 74
const BAR_W = 20
const BAR_GAP = 8
const BASELINE = 150
const MAX_BAR_H = 118
const PAD_X = 10

const months = computed(() => props.data.slice(-6))

const maxVal = computed(() =>
  Math.max(1, ...months.value.flatMap((m) => [m.income, m.expense]))
)

const width = computed(() => months.value.length * GROUP_W + PAD_X * 2)

interface Bar { x: number; y: number; h: number }
interface Group { key: string; label: string; cx: number; income: Bar; expense: Bar; incomeVal: number; expenseVal: number }

const groups = computed<Group[]>(() => {
  const max = maxVal.value
  return months.value.map((m, i) => {
    const x0 = PAD_X + i * GROUP_W
    const startX = x0 + (GROUP_W - (BAR_W * 2 + BAR_GAP)) / 2
    const incH = (m.income / max) * MAX_BAR_H
    const expH = (m.expense / max) * MAX_BAR_H
    return {
      key: m.month,
      label: monthLabel(m.month),
      cx: x0 + GROUP_W / 2,
      incomeVal: m.income,
      expenseVal: m.expense,
      income: { x: startX, y: BASELINE - incH, h: incH },
      expense: { x: startX + BAR_W + BAR_GAP, y: BASELINE - expH, h: expH }
    }
  })
})
</script>

<template>
  <div class="card">
    <div class="chart-head">
      <h2>{{ t('chart.cashflow') }}</h2>
      <span class="sub">{{ t('chart.cashflowSub') }}</span>
    </div>

    <div v-if="groups.length" class="bars">
      <svg :viewBox="`0 0 ${width} 178`" preserveAspectRatio="xMidYMid meet" role="img" :aria-label="t('chart.cashflow')">
        <defs>
          <linearGradient id="cf-inc" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="var(--income)" stop-opacity="1" />
            <stop offset="100%" stop-color="var(--income)" stop-opacity="0.55" />
          </linearGradient>
          <linearGradient id="cf-exp" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="var(--expense)" stop-opacity="1" />
            <stop offset="100%" stop-color="var(--expense)" stop-opacity="0.55" />
          </linearGradient>
        </defs>

        <!-- baseline -->
        <line :x1="PAD_X" :y1="BASELINE" :x2="width - PAD_X" :y2="BASELINE" stroke="var(--line-strong)" stroke-width="1.5" />

        <g v-for="g in groups" :key="g.key">
          <rect :x="g.income.x" :y="g.income.y" :width="BAR_W" :height="g.income.h" rx="5" fill="url(#cf-inc)">
            <title>{{ t('chart.income') }}: {{ money(g.incomeVal) }}</title>
          </rect>
          <rect :x="g.expense.x" :y="g.expense.y" :width="BAR_W" :height="g.expense.h" rx="5" fill="url(#cf-exp)">
            <title>{{ t('chart.expense') }}: {{ money(g.expenseVal) }}</title>
          </rect>
          <text :x="g.cx" :y="BASELINE + 20" text-anchor="middle" class="axislbl">{{ g.label }}</text>
        </g>
      </svg>

      <div class="bar-legend">
        <span class="li"><span class="sw" style="background: var(--income)"></span>{{ t('chart.income') }}</span>
        <span class="li"><span class="sw" style="background: var(--expense)"></span>{{ t('chart.expense') }}</span>
      </div>
    </div>

    <div v-else class="empty">
      <div class="em-ico">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3v18h18"/><rect x="7" y="10" width="3" height="7"/><rect x="14" y="6" width="3" height="11"/></svg>
      </div>
      {{ t('chart.noFlow') }}
    </div>
  </div>
</template>

<style scoped>
.axislbl { fill: var(--dim); font-size: 11px; font-weight: 600; font-family: var(--sans); }
</style>
