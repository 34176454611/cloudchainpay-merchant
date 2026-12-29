<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, setPortalCredentials, clearPortalCredentials, type UpstreamStatus } from '../services/api'

const route = useRoute()
const router = useRouter()
const upstream = ref<UpstreamStatus | null>(null)
const loading = ref(true)
const error = ref('')
const needsAuth = ref(false)
const username = ref('merchant')
const password = ref('')
const paymentId = ref('')
const payment = ref<Record<string, unknown> | null>(null)
const paymentLoading = ref(false)
const paymentError = ref('')

async function loadStatus() {
  loading.value = true
  error.value = ''
  try {
    upstream.value = await api.upstreamStatus()
    needsAuth.value = false
  } catch (e) {
    if (e instanceof Error && e.message === 'AUTH_REQUIRED') needsAuth.value = true
    else error.value = e instanceof Error ? e.message : 'The merchant backend is not reachable.'
  } finally { loading.value = false }
}

async function signIn() {
  setPortalCredentials(username.value, password.value)
  await loadStatus()
  if (needsAuth.value || error.value) {
    clearPortalCredentials()
    password.value = ''
    if (needsAuth.value) error.value = 'Incorrect portal username or password.'
    return
  }
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  if (redirect.startsWith('/')) await router.replace(redirect)
}

async function findPayment() {
  if (!paymentId.value.trim()) return
  paymentLoading.value = true
  paymentError.value = ''
  payment.value = null
  try { payment.value = await api.payment(paymentId.value.trim()) }
  catch (e) { paymentError.value = e instanceof Error ? e.message : 'Payment lookup failed.' }
  finally { paymentLoading.value = false }
}

onMounted(loadStatus)
</script>

<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / OVERVIEW</div><h1>Overview</h1></div><div class="topbar-right"><span class="environment"><i></i> MVP preview</span></div></header>
    <section v-if="needsAuth" class="welcome" style="display:block">
      <p class="eyebrow light">MERCHANT ACCESS</p><h2>Sign in to your <em>workspace.</em></h2>
      <form class="login-form" @submit.prevent="signIn">
        <label>Username<input v-model="username" autocomplete="username" required /></label>
        <label>Password<input v-model="password" type="password" autocomplete="current-password" required /></label>
        <button type="submit" :disabled="loading">Sign in</button>
        <p v-if="error" class="form-error">{{ error }}</p>
      </form>
    </section>
    <template v-else>
      <section class="welcome"><div><p class="eyebrow light">CLOUDCHAINPAY MERCHANT</p><h2>Payment operations, <em>one place.</em></h2><p class="welcome-copy">Monitor your merchant integration and manage payment activity from a single workspace.</p></div><div class="welcome-art"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="orbit-core">C</div></div></section>
      <div class="section-heading"><div><h3>System status</h3><p>Live connectivity checks from your merchant backend.</p></div><el-tag type="info" effect="plain">Updated on page load</el-tag></div>
      <div class="status-grid">
        <article class="status-card"><div class="card-top"><span>Merchant portal API</span><span class="status-dot good"></span></div><strong class="status-value">Operational</strong><p>Spring Boot service is responding.</p><div class="card-foot">LOCAL SERVICE <b>●</b></div></article>
        <article class="status-card"><div class="card-top"><span>CloudChainPay core API</span><span :class="['status-dot', upstream?.status === 'REACHABLE' ? 'good' : 'warn']"></span></div><strong class="status-value">{{ loading ? 'Checking…' : upstream?.status === 'REACHABLE' ? 'Connected' : upstream?.status === 'NOT_CONFIGURED' ? 'Not configured' : 'Unavailable' }}</strong><p>{{ error || upstream?.message || (upstream?.status === 'REACHABLE' ? 'Core API readiness endpoint responded.' : 'Configure the server-side API URL to connect.') }}</p><div class="card-foot">UPSTREAM CONNECTION <b>●</b></div></article>
        <article class="status-card"><div class="card-top"><span>Payment activity</span><span class="status-dot neutral"></span></div><strong class="status-value">Lookup enabled</strong><p>Search a payment by its payment ID below.</p><div class="card-foot">PAYMENT DATA <b>LIVE LOOKUP</b></div></article>
      </div>
      <div class="section-heading lower"><div><h3>Payment lookup</h3><p>Retrieve a payment record directly from the core API. No local payment data is fabricated.</p></div></div>
      <section class="status-card lookup-card">
        <form class="lookup-form" @submit.prevent="findPayment"><input v-model="paymentId" placeholder="Enter payment ID" aria-label="Payment ID" required /><button type="submit" :disabled="paymentLoading">{{ paymentLoading ? 'Searching…' : 'Search payment' }}</button></form>
        <p v-if="paymentError" class="form-error">{{ paymentError }}</p>
        <pre v-if="payment" class="json-result">{{ JSON.stringify(payment, null, 2) }}</pre>
      </section>
      <div class="section-heading lower"><div><h3>Next in your workspace</h3><p>Core merchant workflows are being added in stages.</p></div></div>
      <div class="feature-grid"><div class="feature"><span class="feature-icon">↗</span><div><strong>Payments</strong><p>Search intents and inspect payment status by payment ID.</p><span class="feature-state">PARTIAL · ID LOOKUP</span></div></div><div class="feature"><span class="feature-icon">▤</span><div><strong>Receipts</strong><p>Retrieve issued receipts and run portable receipt checks.</p><router-link class="feature-state" to="/receipts">AVAILABLE · OPEN RECEIPTS</router-link></div></div><div class="feature"><span class="feature-icon">⌘</span><div><strong>API credentials</strong><p>Create, review and revoke merchant API keys.</p><span class="feature-state">AVAILABLE</span></div></div><div class="feature"><span class="feature-icon">◈</span><div><strong>Merchant profile</strong><p>Review identity and domain-control verification status.</p><span class="feature-state">IN DEVELOPMENT</span></div></div></div>
    </template>
    <footer>CloudChainPay Merchant <span>Independent merchant portal · MVP</span></footer>
  </div>
</template>
