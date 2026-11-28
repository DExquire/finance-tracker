import { ref } from 'vue'

export type Locale = 'en' | 'de'

const stored = localStorage.getItem('locale') as Locale | null
export const locale = ref<Locale>(stored ?? 'en')

type Dict = Record<string, string>

const messages: Record<Locale, Dict> = {
  en: {
    'common.loading': 'Loading…',
    'common.save': 'Save',
    'common.cancel': 'Cancel',
    'common.delete': 'Delete',
    'common.close': 'Close',

    'app.title': 'Finance',
    'app.titleAccent': 'Pulse',
    'app.tagline': 'Vue 3 · TypeScript · Pinia · Spring Boot · JWT',
    'header.add': '+ New transaction',
    'header.logout': 'Log out',

    'hero.balance': 'Total balance',
    'hero.income': 'Income',
    'hero.expenses': 'Expenses',
    'hero.period': 'this period',
    'hero.savings': 'Savings rate',
    'hero.net': 'Net',

    'chart.spending': 'Spending by category',
    'chart.spendingSub': 'Share of expenses',
    'chart.cashflow': 'Cash flow',
    'chart.cashflowSub': 'Last 6 months',
    'chart.total': 'Total',
    'chart.income': 'Income',
    'chart.expense': 'Expense',
    'chart.noSpending': 'No spending data yet',
    'chart.noFlow': 'No cash-flow data yet',

    'filter.search': 'Search description or note…',
    'filter.allTypes': 'All types',
    'filter.allCategories': 'All categories',
    'filter.allAccounts': 'All accounts',
    'filter.from': 'From',
    'filter.to': 'To',
    'filter.clear': 'Clear',

    'list.title': 'Transactions',
    'list.count': '{n} transactions',
    'list.empty': 'No transactions match your filters',
    'list.readOnly': 'read-only',
    'pager.prev': 'Previous',
    'pager.next': 'Next',
    'pager.page': 'Page {page} of {total}',

    'form.new': 'New transaction',
    'form.edit': 'Edit transaction',
    'form.subtitleNew': 'Record money in or out',
    'form.subtitleEdit': 'Update transaction record',
    'form.description': 'Description',
    'form.descriptionPh': 'e.g. Grocery run',
    'form.amount': 'Amount (€)',
    'form.type': 'Type',
    'form.category': 'Category',
    'form.account': 'Account',
    'form.date': 'Date',
    'form.note': 'Note',
    'form.notePh': 'Optional note…',

    'login.subtitle': 'Sign in to your dashboard',
    'login.username': 'Username',
    'login.password': 'Password',
    'login.signIn': 'Sign in',
    'login.signingIn': 'Signing in…',
    'login.showPwd': 'Show password',
    'login.hidePwd': 'Hide password',
    'login.demo': 'Demo: admin / admin123 (full access) · user / user123 (no delete)',

    'type.INCOME': 'Income',
    'type.EXPENSE': 'Expense',

    'cat.SALARY': 'Salary',
    'cat.FOOD': 'Food',
    'cat.TRANSPORT': 'Transport',
    'cat.HOUSING': 'Housing',
    'cat.ENTERTAINMENT': 'Entertainment',
    'cat.HEALTH': 'Health',
    'cat.SHOPPING': 'Shopping',
    'cat.UTILITIES': 'Utilities',
    'cat.OTHER': 'Other',

    'acc.CHECKING': 'Checking',
    'acc.SAVINGS': 'Savings',
    'acc.CARD': 'Card',
    'acc.CASH': 'Cash'
  },
  de: {
    'common.loading': 'Lädt…',
    'common.save': 'Speichern',
    'common.cancel': 'Abbrechen',
    'common.delete': 'Löschen',
    'common.close': 'Schließen',

    'app.title': 'Finance',
    'app.titleAccent': 'Pulse',
    'app.tagline': 'Vue 3 · TypeScript · Pinia · Spring Boot · JWT',
    'header.add': '+ Neue Buchung',
    'header.logout': 'Abmelden',

    'hero.balance': 'Gesamtsaldo',
    'hero.income': 'Einnahmen',
    'hero.expenses': 'Ausgaben',
    'hero.period': 'dieser Zeitraum',
    'hero.savings': 'Sparquote',
    'hero.net': 'Netto',

    'chart.spending': 'Ausgaben nach Kategorie',
    'chart.spendingSub': 'Anteil der Ausgaben',
    'chart.cashflow': 'Geldfluss',
    'chart.cashflowSub': 'Letzte 6 Monate',
    'chart.total': 'Gesamt',
    'chart.income': 'Einnahmen',
    'chart.expense': 'Ausgaben',
    'chart.noSpending': 'Noch keine Ausgabendaten',
    'chart.noFlow': 'Noch keine Geldflussdaten',

    'filter.search': 'Beschreibung oder Notiz suchen…',
    'filter.allTypes': 'Alle Arten',
    'filter.allCategories': 'Alle Kategorien',
    'filter.allAccounts': 'Alle Konten',
    'filter.from': 'Von',
    'filter.to': 'Bis',
    'filter.clear': 'Zurücksetzen',

    'list.title': 'Buchungen',
    'list.count': '{n} Buchungen',
    'list.empty': 'Keine Buchungen entsprechen den Filtern',
    'list.readOnly': 'nur Lesen',
    'pager.prev': 'Zurück',
    'pager.next': 'Weiter',
    'pager.page': 'Seite {page} von {total}',

    'form.new': 'Neue Buchung',
    'form.edit': 'Buchung bearbeiten',
    'form.subtitleNew': 'Geldein- oder -ausgang erfassen',
    'form.subtitleEdit': 'Buchung aktualisieren',
    'form.description': 'Beschreibung',
    'form.descriptionPh': 'z. B. Lebensmitteleinkauf',
    'form.amount': 'Betrag (€)',
    'form.type': 'Art',
    'form.category': 'Kategorie',
    'form.account': 'Konto',
    'form.date': 'Datum',
    'form.note': 'Notiz',
    'form.notePh': 'Optionale Notiz…',

    'login.subtitle': 'Bei deinem Dashboard anmelden',
    'login.username': 'Benutzername',
    'login.password': 'Passwort',
    'login.signIn': 'Anmelden',
    'login.signingIn': 'Anmeldung…',
    'login.showPwd': 'Passwort anzeigen',
    'login.hidePwd': 'Passwort verbergen',
    'login.demo': 'Demo: admin / admin123 (Vollzugriff) · user / user123 (kein Löschen)',

    'type.INCOME': 'Einnahme',
    'type.EXPENSE': 'Ausgabe',

    'cat.SALARY': 'Gehalt',
    'cat.FOOD': 'Lebensmittel',
    'cat.TRANSPORT': 'Transport',
    'cat.HOUSING': 'Wohnen',
    'cat.ENTERTAINMENT': 'Unterhaltung',
    'cat.HEALTH': 'Gesundheit',
    'cat.SHOPPING': 'Einkaufen',
    'cat.UTILITIES': 'Nebenkosten',
    'cat.OTHER': 'Sonstiges',

    'acc.CHECKING': 'Girokonto',
    'acc.SAVINGS': 'Sparkonto',
    'acc.CARD': 'Karte',
    'acc.CASH': 'Bargeld'
  }
}

export function setLocale(l: Locale) {
  locale.value = l
  localStorage.setItem('locale', l)
}

// Reading locale.value here makes any template calling t() reactive to language changes.
export function t(key: string, vars?: Record<string, string | number>): string {
  let s = messages[locale.value][key] ?? messages.en[key] ?? key
  if (vars) for (const k in vars) s = s.replace(`{${k}}`, String(vars[k]))
  return s
}

export function useI18n() {
  return { t, locale, setLocale }
}
