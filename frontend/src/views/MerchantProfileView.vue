<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api, type MerchantProfile } from '../services/api'
const profile = ref<MerchantProfile | null>(null)
const loading = ref(true)
const error = ref('')
onMounted(async () => {
  try { profile.value = await api.merchantProfile() }
  catch (e) { error.value = e instanceof Error ? e.message : 'Merchant profile unavailable.' }
  finally { loading.value = false }
})
</script>
<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / MERCHANT PROFILE</div><h1>Merchant profile</h1></div><el-tag type="info" effect="plain">Core API data</el-tag></header>
    <div v-if="loading" class="profile-loading">Loading merchant profile…</div>
    <section v-else-if="error" class="status-card api-error">{{ error }}<p>Check CLOUDCHAINPAY_MERCHANT_ID and the upstream merchant:read scope.</p></section>
    <template v-else-if="profile">
      <div class="status-grid profile-status-grid">
        <article class="status-card"><div class="card-top">Merchant status</div><strong class="status-value">{{ profile.status }}</strong><p>Eligibility state returned by the core API.</p></article>
        <article class="status-card"><div class="card-top">Identity status</div><strong class="status-value identity-value">{{ profile.identity_status }}</strong><p>Identity verification is not inferred by this portal.</p></article>
        <article class="status-card"><div class="card-top">Signing key ID</div><strong class="status-value key-id">{{ profile.signing_key_id }}</strong><p>Key identifier used to bind Payment Intent signatures.</p></article>
      </div>
      <div class="section-heading lower"><div><h3>Merchant details</h3><p>Read-only merchant record.</p></div></div>
      <section class="status-card profile-details">
        <div class="detail-row"><span>Display name</span><strong>{{ profile.display_name }}</strong></div>
        <div class="detail-row"><span>Merchant ID</span><code>{{ profile.merchant_id }}</code></div>
        <div class="detail-row"><span>Created at</span><strong>{{ profile.created_at }}</strong></div>
      </section>
      <div class="profile-note">A domain-control challenge only establishes control of the domain. It does not independently establish a fully verified merchant identity.</div>
    </template>
    <footer>CloudChainPay Merchant <span>Merchant profile sourced from the core API</span></footer>
  </div>
</template>
