<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api, type UpstreamStatus } from '../services/api'

const upstream = ref<UpstreamStatus | null>(null)
const loading = ref(true)
const error = ref('')
onMounted(async () => {
  try { upstream.value = await api.upstreamStatus() }
  catch { error.value = 'The merchant backend is not reachable.' }
  finally { loading.value = false }
})
</script>

<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / OVERVIEW</div><h1>Overview</h1></div><div class="topbar-right"><span class="environment"><i></i> MVP preview</span></div></header>
    <section class="welcome"><div><p class="eyebrow light">CLOUDCHAINPAY MERCHANT</p><h2>Payment operations, <em>one place.</em></h2><p class="welcome-copy">Monitor your merchant integration and manage payment activity from a single workspace.</p></div><div class="welcome-art"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="orbit-core">C</div></div></section>
    <div class="section-heading"><div><h3>System status</h3><p>Live connectivity checks from your merchant backend.</p></div><el-tag type="info" effect="plain">Updated on page load</el-tag></div>
    <div class="status-grid">
      <article class="status-card"><div class="card-top"><span>Merchant portal API</span><span class="status-dot good"></span></div><strong class="status-value">Operational</strong><p>Spring Boot service is responding.</p><div class="card-foot">LOCAL SERVICE <b>●</b></div></article>
      <article class="status-card"><div class="card-top"><span>CloudChainPay core API</span><span :class="['status-dot', upstream?.status === 'REACHABLE' ? 'good' : 'warn']"></span></div><strong class="status-value">{{ loading ? 'Checking…' : upstream?.status === 'REACHABLE' ? 'Connected' : upstream?.status === 'NOT_CONFIGURED' ? 'Not configured' : 'Unavailable' }}</strong><p>{{ error || upstream?.message || (upstream?.status === 'REACHABLE' ? 'Core API readiness endpoint responded.' : 'Configure the server-side API URL to connect.') }}</p><div class="card-foot">UPSTREAM CONNECTION <b>●</b></div></article>
      <article class="status-card"><div class="card-top"><span>Payment activity</span><span class="status-dot neutral"></span></div><strong class="status-value">Not connected</strong><p>Payment summaries will appear after authenticated API integration.</p><div class="card-foot">PAYMENT DATA <b>—</b></div></article>
    </div>
    <div class="section-heading lower"><div><h3>Next in your workspace</h3><p>Core merchant workflows are being added in stages.</p></div></div>
    <div class="feature-grid"><div class="feature"><span class="feature-icon">↗</span><div><strong>Payments</strong><p>Search intents, inspect payment status and transaction evidence.</p><span class="feature-state">IN DEVELOPMENT</span></div></div><div class="feature"><span class="feature-icon">⌘</span><div><strong>API credentials</strong><p>Create, rotate and revoke merchant API keys securely.</p><span class="feature-state">IN DEVELOPMENT</span></div></div><div class="feature"><span class="feature-icon">◈</span><div><strong>Merchant profile</strong><p>Review identity and domain-control verification status.</p><span class="feature-state">IN DEVELOPMENT</span></div></div></div>
    <footer>CloudChainPay Merchant <span>Independent merchant portal · MVP</span></footer>
  </div>
</template>
