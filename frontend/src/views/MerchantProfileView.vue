<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api, type MerchantProfile } from '../services/api'
const profile = ref<MerchantProfile | null>(null)
const loading = ref(true)
const error = ref('')
const merchantStatusType = computed(() => profile.value?.status === 'ACTIVE' ? 'success' : profile.value?.status === 'SUSPENDED' ? 'danger' : 'warning')
const identityStatusType = computed(() => profile.value?.identity_status === 'VERIFIED' ? 'success' : profile.value?.identity_status === 'DOMAIN_CONTROL_VERIFIED' ? 'warning' : 'info')
function formatDate(value?: string) {
  if (!value) return '—'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString()
}
async function loadProfile() {
  loading.value = true
  error.value = ''
  try { profile.value = await api.merchantProfile() }
  catch (e) { error.value = e instanceof Error ? e.message : 'Could not load merchant profile.' }
  finally { loading.value = false }
}
onMounted(loadProfile)
</script>

<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / ACCOUNT</div><h1>Merchant profile</h1></div><button class="secondary-button" :disabled="loading" @click="loadProfile">Refresh</button></header>
    <section class="welcome"><div><p class="eyebrow light">MERCHANT ACCOUNT</p><h2>Identity and account <em>status.</em></h2><p class="welcome-copy">This page reads the merchant record directly from CloudChainPay Core API. The portal does not edit or infer verification status.</p></div><div class="welcome-art"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="orbit-core">M</div></div></section>
    <p v-if="error" class="form-error api-error">{{ error }}</p>
    <div v-if="loading" class="status-card profile-loading">Loading merchant profile…</div>
    <template v-else-if="profile">
      <div class="section-heading"><div><h3>Account status</h3><p>Authoritative values returned by the core API.</p></div></div>
      <div class="status-grid profile-status-grid">
        <section class="status-card"><div class="card-top"><span>Merchant status</span><el-tag :type="merchantStatusType">{{ profile.status }}</el-tag></div><strong class="status-value">{{ profile.status }}</strong><p>Operational eligibility is controlled by the core API.</p></section>
        <section class="status-card"><div class="card-top"><span>Identity status</span><el-tag :type="identityStatusType">{{ profile.identity_status }}</el-tag></div><strong class="status-value identity-value">{{ profile.identity_status }}</strong><p>Domain-control proof alone does not establish full protocol identity.</p></section>
        <section class="status-card"><div class="card-top"><span>Signing key</span><span class="status-dot neutral"></span></div><strong class="status-value key-id">{{ profile.signing_key_id }}</strong><p>Signing key identifier registered with this merchant record.</p></section>
      </div>
      <div class="section-heading lower"><div><h3>Merchant details</h3><p>Read-only information from the core API.</p></div></div>
      <section class="status-card profile-details">
        <div class="detail-row"><span>Display name</span><strong>{{ profile.display_name }}</strong></div>
        <div class="detail-row"><span>Merchant ID</span><code>{{ profile.merchant_id }}</code></div>
        <div class="detail-row"><span>Created at</span><strong>{{ formatDate(profile.created_at) }}</strong></div>
      </section>
      <p v-if="profile.identity_status === 'DOMAIN_CONTROL_VERIFIED'" class="profile-note">Domain control has been verified, but this is not full identity verification. Registry trust anchoring and finality evidence remain separate requirements.</p>
      <p v-else-if="profile.identity_status !== 'VERIFIED'" class="profile-note">Identity is not marked VERIFIED by the core API. This portal cannot promote or override that state.</p>
    </template>
    <footer>CloudChainPay Merchant <span>Merchant record · Read-only core API data</span></footer>
  </div>
</template>
