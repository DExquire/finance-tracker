<script setup lang="ts">
import { reactive, watch } from 'vue'
import { useI18n } from '../i18n'
import SelectBox from './SelectBox.vue'
import NumberField from './NumberField.vue'
import {
  CATEGORIES, ACCOUNTS, TYPES,
  type TransactionResponse, type TransactionInput,
  type TxType, type Category, type Account
} from '../api'

const props = defineProps<{ model: TransactionResponse | null }>()
const emit = defineEmits<{ (e: 'save', payload: { input: TransactionInput; id?: number }): void; (e: 'cancel'): void }>()
const { t } = useI18n()

const today = new Date().toISOString().slice(0, 10)

const empty = (): TransactionInput => ({
  description: '',
  amount: 0,
  type: 'EXPENSE',
  category: 'FOOD',
  account: 'CHECKING',
  date: today,
  note: ''
})

const form = reactive<TransactionInput>(empty())

watch(
  () => props.model,
  (m) => {
    if (m) {
      Object.assign(form, {
        description: m.description,
        amount: m.amount,
        type: m.type,
        category: m.category,
        account: m.account,
        date: m.date,
        note: m.note ?? ''
      })
    } else {
      Object.assign(form, empty())
    }
  },
  { immediate: true }
)

// Union-typed <SelectBox> bindings need an explicit cast back from the string the
// component emits, to satisfy strict vue-tsc.
const typeOptions = TYPES.map((v) => ({ value: v, label: t('type.' + v) }))
const categoryOptions = CATEGORIES.map((v) => ({ value: v, label: t('cat.' + v) }))
const accountOptions = ACCOUNTS.map((v) => ({ value: v, label: t('acc.' + v) }))

function submit() {
  const input: TransactionInput = {
    ...form,
    note: form.note && form.note.trim() ? form.note.trim() : null
  }
  emit('save', { input, id: props.model?.id })
}
</script>

<template>
  <form class="card grid" @submit.prevent="submit">
    <div>
      <h3>{{ model ? t('form.edit') : t('form.new') }}</h3>
      <span class="tag">{{ model ? t('form.subtitleEdit') : t('form.subtitleNew') }}</span>
    </div>

    <div class="field">
      <label>{{ t('form.description') }}</label>
      <input v-model="form.description" :placeholder="t('form.descriptionPh')" required />
    </div>

    <div class="row">
      <div class="field">
        <label>{{ t('form.amount') }}</label>
        <NumberField v-model="form.amount" :step="0.01" :min="0" placeholder="0.00" />
      </div>
      <div class="field">
        <label>{{ t('form.type') }}</label>
        <SelectBox :model-value="form.type" :options="typeOptions" @update:model-value="form.type = ($event as TxType)" />
      </div>
    </div>

    <div class="row">
      <div class="field">
        <label>{{ t('form.category') }}</label>
        <SelectBox :model-value="form.category" :options="categoryOptions" @update:model-value="form.category = ($event as Category)" />
      </div>
      <div class="field">
        <label>{{ t('form.account') }}</label>
        <SelectBox :model-value="form.account" :options="accountOptions" @update:model-value="form.account = ($event as Account)" />
      </div>
    </div>

    <div class="field">
      <label>{{ t('form.date') }}</label>
      <input v-model="form.date" type="date" required />
    </div>

    <div class="field">
      <label>{{ t('form.note') }}</label>
      <textarea v-model="form.note" :placeholder="t('form.notePh')" rows="2"></textarea>
    </div>

    <div class="row" style="margin-top:4px">
      <button type="submit">{{ t('common.save') }}</button>
      <button type="button" class="secondary" @click="emit('cancel')">{{ t('common.cancel') }}</button>
    </div>
  </form>
</template>
