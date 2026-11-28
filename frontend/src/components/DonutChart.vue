<script setup lang="ts">
import { computed } from 'vue'
import type { CategoryTotal } from '../api'
import { useI18n } from '../i18n'
import { money } from '../format'
import { categoryColor } from '../categories'

const props = defineProps<{ data: CategoryTotal[] }>()
const { t } = useI18n()

// Geometry: concentric ring drawn on a single <circle> per slice via
// stroke-dasharray (arc length + gap) and a negative stroke-dashoffset to
// rotate each slice to start where the previous one ended.
const R = 54
const C = 2 * Math.PI * R // circumference ≈ 339.29

const total = computed(() => props.data.reduce((s, d) => s + (d.total || 0), 0))

const slices = computed(() => {
  const tot = total.value
  if (tot <= 0) return []
  let acc = 0
  return props.data
    .filter((d) => d.total > 0)
    .map((d) => {
      const frac = d.total / tot
      const dash = frac * C
      const slice = {
        category: d.category,
        total: d.total,
        color: categoryColor(d.category),
        pct: Math.round(frac * 100),
        dash,
        gap: C - dash,
        offset: -acc
      }
      acc += dash
      return slice
    })
})
</script>

<template>
  <div class="card">
    <div class="chart-head">
      <h2>{{ t('chart.spending') }}</h2>
      <span class="sub">{{ t('chart.spendingSub') }}</span>
    </div>

    <div v-if="slices.length" class="donut-wrap">
      <div class="donut">
        <svg viewBox="0 0 128 128" role="img" :aria-label="t('chart.spending')">
          <circle cx="64" cy="64" :r="R" fill="none" stroke="var(--line)" stroke-width="14" opacity="0.5" />
          <circle
            v-for="s in slices"
            :key="s.category"
            cx="64" cy="64" :r="R"
            fill="none"
            :stroke="s.color"
            stroke-width="14"
            stroke-linecap="butt"
            :stroke-dasharray="`${s.dash} ${s.gap}`"
            :stroke-dashoffset="s.offset" />
        </svg>
        <div class="center">
          <div class="ct-lbl">{{ t('chart.total') }}</div>
          <div class="ct-val tnum">{{ money(total) }}</div>
        </div>
      </div>

      <div class="legend">
        <div class="li" v-for="s in slices" :key="s.category">
          <span class="sw" :style="{ background: s.color }"></span>
          <span class="nm">{{ t('cat.' + s.category) }}</span>
          <span class="vl">{{ money(s.total) }}</span>
          <span class="pc">{{ s.pct }}%</span>
        </div>
      </div>
    </div>

    <div v-else class="empty">
      <div class="em-ico">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21.2 15.9A10 10 0 1 1 8.1 2.8"/><path d="M22 12A10 10 0 0 0 12 2v10z"/></svg>
      </div>
      {{ t('chart.noSpending') }}
    </div>
  </div>
</template>
