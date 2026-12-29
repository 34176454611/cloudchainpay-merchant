<script setup lang="ts">
import { ref } from 'vue'
import { api } from '../services/api'

const receiptId = ref('')
const receiptJson = ref('')
const lookupLoading = ref(false)
const verifyLoading = ref(false)
const error = ref('')
const receipt = ref<Record<string, unknown> | null>(null)
const verification = ref<Record<string, unknown> | null>(null)

async function lookupReceipt() {
  lookupLoading.value = true
  error.value = ''
  receipt.value = null
  verification.value = null
  try {
    receipt.value = await api.receipt(receiptId.value.trim())
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Receipt lookup failed.'
  } finally {
    lookupLoading.value = false
  }
}

async function verifyReceipt() {
  verifyLoading.value = true
  error.value = ''
  verification.value = null
  try {
    const parsed: unknown = JSON.parse(receiptJson.value)
    if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
      throw new Error('Receipt JSON must be an object.')
    }
    verification.value = await api.verifyReceipt(parsed as Record<string, unknown>)
  } catch (e) {
    error.value = e instanceof SyntaxError ? 'Invalid JSON. Check the receipt document.' :
      e instanceof Error ? e.message : 'Receipt verification failed.'
  } finally {
    verifyLoading.value = false
  }
}
</script>

<template>
  <div class="page">
    <header class="topbar">
      <div><div class="eyebrow">WORKSPACE / PAYMENTS</div><h1>Receipts</h1></div>
      <el-tag type="info" effect="plain">Core API verification</el-tag>
    </header>

    <section class="welcome">
      <div>
        <p class="eyebrow light">PORTABLE PAYMENT RECEIPTS</p>
        <h2>Inspect receipt <em>evidence.</em></h2>
        <p class="welcome-copy">Retrieve an issued receipt by ID or submit a receipt document for integrity and verification checks.</p>
      </div>
      <div class="welcome-art"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="orbit-core">R</div></div>
    </section>

    <p v-if="error" class="form-error api-error">{{ error }}</p>

    <div class="section-heading"><div><h3>Receipt lookup</h3><p>Retrieve a receipt belonging to the authenticated merchant. Enter its UUID.</p></div></div>
    <section class="status-card lookup-card">
      <form class="lookup-form" @submit.prevent="lookupReceipt">
        <input v-model="receiptId" placeholder="Receipt ID (UUID)" aria-label="Receipt ID" required />
        <button type="submit" :disabled="lookupLoading">{{ lookupLoading ? 'Loading…' : 'Find receipt' }}</button>
      </form>
      <pre v-if="receipt" class="json-result">{{ JSON.stringify(receipt, null, 2) }}</pre>
    </section>

    <div class="section-heading lower"><div><h3>Verify portable receipt</h3><p>Paste the complete receipt JSON document. Verification results are returned by the core API.</p></div></div>
    <section class="status-card receipt-verify-card">
      <textarea v-model="receiptJson" rows="12" spellcheck="false" placeholder='{"receipt_version":"0.1", ...}' aria-label="Receipt JSON document"></textarea>
      <button class="primary-button" :disabled="verifyLoading || !receiptJson.trim()" @click="verifyReceipt">{{ verifyLoading ? 'Verifying…' : 'Verify receipt' }}</button>
      <div v-if="verification" class="verification-result">
        <div class="verification-heading"><strong>Verification result</strong><el-tag :type="verification.status === 'REJECTED' ? 'danger' : verification.status === 'INDETERMINATE' ? 'warning' : 'success'">{{ String(verification.status ?? 'UNKNOWN') }}</el-tag></div>
        <p v-if="verification.verifier_capability" class="result-note">Capability: {{ verification.verifier_capability }}</p>
        <pre class="json-result">{{ JSON.stringify(verification, null, 2) }}</pre>
      </div>
    </section>
    <footer>CloudChainPay Merchant <span>Receipt data and verification results are sourced from the core API</span></footer>
  </div>
</template>
