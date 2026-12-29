<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '../services/api'
const route = useRoute()
const paymentId = ref(typeof route.query.paymentId === 'string' ? route.query.paymentId : '')
const payment = ref<Record<string, unknown> | null>(null)
const status = ref<Record<string, unknown> | null>(null)
const verifications = ref<Record<string, unknown>[]>([])
const loading = ref(false)
const error = ref('')
async function search() {
  const id = paymentId.value.trim()
  if (!id) return
  loading.value = true; error.value = ''; payment.value = null; status.value = null; verifications.value = []
  try {
    const [record, currentStatus, history] = await Promise.all([api.payment(id), api.paymentStatus(id), api.paymentVerifications(id)])
    payment.value = record; status.value = currentStatus; verifications.value = history
  } catch (e) { error.value = e instanceof Error ? e.message : 'Payment lookup failed.' }
  finally { loading.value = false }
}
watch(() => route.query.paymentId, value => { if (typeof value === 'string') { paymentId.value = value; void search() } }, { immediate: true })
</script>
<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / PAYMENTS</div><h1>Payments</h1></div><router-link class="primary-button" to="/payments/create">Create payment</router-link></header>
    <div class="section-heading"><div><h3>Find a payment</h3><p>Search using a known CloudChainPay Payment ID. No local transaction list is fabricated.</p></div></div>
    <section class="status-card lookup-card">
      <form class="lookup-form" @submit.prevent="search"><input v-model="paymentId" placeholder="ccp1_… Payment ID" aria-label="Payment ID" required /><button type="submit" :disabled="loading">{{ loading ? 'Searching…' : 'Search payment' }}</button></form>
      <p v-if="error" class="form-error">{{ error }}</p>
    </section>
    <template v-if="payment">
      <div class="section-heading lower"><div><h3>Payment status</h3><p>Current status returned by the core API.</p></div></div>
      <section class="status-card payment-result-card"><pre class="json-result">{{ JSON.stringify(status, null, 2) }}</pre></section>
      <div class="section-heading lower"><div><h3>Payment Intent</h3><p>Authenticated merchant-owned Payment Intent record.</p></div></div>
      <section class="status-card payment-result-card"><pre class="json-result">{{ JSON.stringify(payment, null, 2) }}</pre></section>
      <div class="section-heading lower"><div><h3>Verification history</h3><p>{{ verifications.length }} verification attempt(s) returned by the core API.</p></div></div>
      <section class="status-card payment-result-card">
        <div v-if="verifications.length === 0" class="empty-state">No transaction verification attempts have been recorded for this Payment Intent.</div>
        <pre v-else class="json-result">{{ JSON.stringify(verifications, null, 2) }}</pre>
      </section>
    </template>
    <footer>CloudChainPay Merchant <span>Payment data supplied by the core API</span></footer>
  </div>
</template>
