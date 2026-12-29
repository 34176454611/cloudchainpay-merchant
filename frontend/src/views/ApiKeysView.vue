<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api, type ApiKeyRecord, type CreatedApiKey } from '../services/api'

const keys = ref<ApiKeyRecord[]>([])
const loading = ref(true)
const submitting = ref(false)
const error = ref('')
const created = ref<CreatedApiKey | null>(null)
const selectedScopes = ref(['merchant:read', 'payment_intent:create', 'payment_intent:read'])
const expiry = ref('2592000')

const scopeOptions = [
  { label: 'Merchant read', value: 'merchant:read' },
  { label: 'Merchant manage', value: 'merchant:manage' },
  { label: 'Payment intent create', value: 'payment_intent:create' },
  { label: 'Payment intent read', value: 'payment_intent:read' },
  { label: 'Payment intent verify', value: 'payment_intent:verify' },
  { label: 'Receipt create', value: 'receipt:create' },
  { label: 'Receipt read', value: 'receipt:read' },
  { label: 'API key manage', value: 'api_key:manage' },
]

async function loadKeys() {
  loading.value = true
  error.value = ''
  try { keys.value = await api.listApiKeys() }
  catch (e) { error.value = e instanceof Error ? e.message : 'Could not load API keys.' }
  finally { loading.value = false }
}

async function createKey() {
  submitting.value = true
  error.value = ''
  created.value = null
  try {
    const payload: { scopes: string[]; expires_in_seconds?: number } = { scopes: selectedScopes.value }
    if (expiry.value !== 'never') payload.expires_in_seconds = Number(expiry.value)
    created.value = await api.createApiKey(payload)
    await loadKeys()
  } catch (e) { error.value = e instanceof Error ? e.message : 'Could not create API key.' }
  finally { submitting.value = false }
}

async function revokeKey(key: ApiKeyRecord) {
  if (!window.confirm(`Revoke API key ${key.api_key_prefix}…? This cannot be undone.`)) return
  error.value = ''
  try {
    await api.revokeApiKey(key.api_key_id)
    await loadKeys()
  } catch (e) { error.value = e instanceof Error ? e.message : 'Could not revoke API key.' }
}

function formatDate(value?: string | null) {
  if (!value) return '—'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString()
}

onMounted(loadKeys)
</script>

<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / DEVELOPER</div><h1>API keys</h1></div><el-tag type="info" effect="plain">Server-side management</el-tag></header>
    <section class="welcome"><div><p class="eyebrow light">CREDENTIAL SECURITY</p><h2>Control your API <em>access.</em></h2><p class="welcome-copy">Create scoped credentials, review usage metadata and revoke keys. The raw key is shown only once and is never stored by this portal.</p></div><div class="welcome-art"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="orbit-core">⌘</div></div></section>

    <p v-if="error" class="form-error api-error">{{ error }}</p>

    <section v-if="created" class="status-card created-key">
      <div class="created-heading"><strong>New API key created</strong><el-tag type="warning">Shown once</el-tag></div>
      <p>Copy this key now and store it in your server-side secret manager. It cannot be retrieved again.</p>
      <code>{{ created.api_key }}</code>
      <div class="created-meta">Prefix: {{ created.api_key_prefix }} · Created: {{ formatDate(created.created_at) }}</div>
      <button class="secondary-button" @click="created = null">I have saved the key</button>
    </section>

    <div class="section-heading"><div><h3>Create API key</h3><p>Grant only the scopes required by the integration.</p></div></div>
    <section class="status-card key-form">
      <div class="scope-grid">
        <el-checkbox-group v-model="selectedScopes">
          <el-checkbox v-for="scope in scopeOptions" :key="scope.value" :label="scope.value">{{ scope.label }}</el-checkbox>
        </el-checkbox-group>
      </div>
      <div class="expiry-row"><label for="key-expiry">Expiration</label><el-select id="key-expiry" v-model="expiry" style="width:220px"><el-option label="30 days" value="2592000" /><el-option label="90 days" value="7776000" /><el-option label="1 year" value="31536000" /><el-option label="Never expires" value="never" /></el-select></div>
      <button class="primary-button" :disabled="submitting || selectedScopes.length === 0" @click="createKey">{{ submitting ? 'Creating…' : 'Create API key' }}</button>
    </section>

    <div class="section-heading lower"><div><h3>Existing API keys</h3><p>Only key prefixes and metadata are returned by the core API.</p></div><button class="secondary-button" :disabled="loading" @click="loadKeys">Refresh</button></div>
    <section class="status-card key-list">
      <div v-if="loading" class="empty-state">Loading API keys…</div>
      <div v-else-if="keys.length === 0" class="empty-state">No API keys returned by the core API.</div>
      <div v-else class="key-row" v-for="key in keys" :key="key.api_key_id">
        <div class="key-main"><strong>{{ key.api_key_prefix }}…</strong><span>{{ key.scopes.join(', ') }}</span><small>Created {{ formatDate(key.created_at) }} · Last used {{ formatDate(key.last_used_at) }}</small></div>
        <div class="key-actions"><el-tag :type="key.status === 'ACTIVE' ? 'success' : 'info'">{{ key.status }}</el-tag><button v-if="key.status === 'ACTIVE' && !key.revoked_at" class="danger-button" @click="revokeKey(key)">Revoke</button></div>
      </div>
    </section>
    <footer>CloudChainPay Merchant <span>API credentials · Core API is the source of truth</span></footer>
  </div>
</template>
