<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, type MerchantProfile } from '../services/api'
import ethereumChain from '../data/eip155.ethereum-mainnet.json'
import ethereumAsset from '../data/asset.usdt.ethereum.json'
import tronChain from '../data/tron.mainnet.json'
import tronAsset from '../data/asset.usdt.tron.json'

type Network = 'ethereum' | 'tron'
const router = useRouter()
const profile = ref<MerchantProfile | null>(null)
const loadingProfile = ref(true)
const submitting = ref(false)
const error = ref('')
const result = ref<Record<string, unknown> | null>(null)
const network = ref<Network>('ethereum')
const orderReference = ref('')
const amount = ref('')
const recipient = ref('')
const privateKey = ref('')
const expiresMinutes = ref(15)
const selected = computed(() => network.value === 'ethereum'
  ? { chain: ethereumChain, asset: ethereumAsset, chainRef: 'eip155:1', optionId: 'usdt-ethereum', binding: 'evm-erc20-transfer-v0.1', finality: 'ethereum-mainnet-finalized-v0.1' }
  : { chain: tronChain, asset: tronAsset, chainRef: 'tron:728126428', optionId: 'usdt-tron', binding: 'tron-trc20-transfer-v0.1', finality: 'tron-mainnet-solidified-v0.1' })

onMounted(async () => {
  try { profile.value = await api.merchantProfile() }
  catch (e) { error.value = e instanceof Error ? e.message : 'Merchant profile could not be loaded.' }
  finally { loadingProfile.value = false }
})
onUnmounted(() => { privateKey.value = '' })

function canonicalize(value: unknown): string {
  if (value === null || typeof value === 'boolean' || typeof value === 'string') {
    const serialized = JSON.stringify(value)
    if (serialized === undefined) throw new Error('Unsupported JSON value.')
    return serialized
  }
  if (typeof value === 'number') {
    if (!Number.isFinite(value) || (Number.isInteger(value) && !Number.isSafeInteger(value))) throw new Error('Unsafe JSON number in signed data.')
    return JSON.stringify(value) as string
  }
  if (Array.isArray(value)) return '[' + value.map(canonicalize).join(',') + ']'
  if (typeof value === 'object') {
    const record = value as Record<string, unknown>
    return '{' + Object.keys(record).sort().map(key => (JSON.stringify(key) as string) + ':' + canonicalize(record[key])).join(',') + '}'
  }
  throw new Error('Unsupported value in canonical JSON.')
}
function concat(...parts: Uint8Array[]): Uint8Array {
  const out = new Uint8Array(parts.reduce((sum, part) => sum + part.length, 0))
  let offset = 0
  for (const part of parts) { out.set(part, offset); offset += part.length }
  return out
}
function utf8(value: string) { return new TextEncoder().encode(value) }
function hex(bytes: Uint8Array) { return Array.from(bytes, b => b.toString(16).padStart(2, '0')).join('') }
function randomHex(bytes: number) { return hex(crypto.getRandomValues(new Uint8Array(bytes))) }
function field(tag: number, value: Uint8Array) {
  const length = new Uint8Array(4)
  new DataView(length.buffer).setUint32(0, value.length, false)
  return concat(new Uint8Array([tag]), length, value)
}
function arrayBuffer(bytes: Uint8Array): ArrayBuffer {
  return bytes.buffer.slice(bytes.byteOffset, bytes.byteOffset + bytes.byteLength) as ArrayBuffer
}
async function sha256(data: Uint8Array) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', arrayBuffer(data)))
}
async function profileHash(document: unknown, kind: 'chain' | 'asset') {
  const domain = kind === 'chain' ? 'CCP-CHAIN-PROFILE-CONTENT-HASH-V1\0' : 'CCP-ASSET-PROFILE-CONTENT-HASH-V1\0'
  return hex(await sha256(concat(utf8(domain), utf8(canonicalize(document)))))
}
function amountBaseUnits(value: string, decimals: number) {
  const match = /^(0|[1-9][0-9]*)(?:\.([0-9]+))?$/.exec(value.trim())
  if (!match || (match[2]?.length ?? 0) > decimals) throw new Error(`Amount must be a positive decimal with at most ${decimals} decimal places.`)
  const fraction = (match[2] ?? '').padEnd(decimals, '0')
  const units = BigInt(match[1]) * (10n ** BigInt(decimals)) + BigInt(fraction || '0')
  if (units <= 0n) throw new Error('Amount must be greater than zero.')
  return units.toString()
}
function base64Bytes(value: string) {
  const normalized = value.replace(/-----BEGIN [^-]+-----|-----END [^-]+-----|\s/g, '')
  const binary = atob(normalized)
  return Uint8Array.from(binary, char => char.charCodeAt(0))
}
async function importSigningKey(value: string): Promise<CryptoKey> {
  let der = base64Bytes(value)
  if (der.length === 32) {
    der = concat(Uint8Array.from([0x30,0x2e,0x02,0x01,0x00,0x30,0x05,0x06,0x03,0x2b,0x65,0x70,0x04,0x22,0x04,0x20]), der)
  }
  if (der.length < 48) throw new Error('Private key must be a Base64 32-byte Ed25519 seed or PKCS#8 DER.')
  return crypto.subtle.importKey('pkcs8', arrayBuffer(der), { name: 'Ed25519' } as AlgorithmIdentifier, false, ['sign'])
}
async function createIntent() {
  error.value = ''
  result.value = null
  submitting.value = true
  try {
    if (!profile.value) throw new Error('Merchant profile is unavailable.')
    if (profile.value.status !== 'ACTIVE') throw new Error(`Merchant status is ${profile.value.status}; the core API requires an eligible ACTIVE merchant for payment creation.`)
    if (!orderReference.value.trim()) throw new Error('Order reference is required.')
    if (!recipient.value.trim()) throw new Error('Recipient address is required.')
    if (!privateKey.value.trim()) throw new Error('Merchant Ed25519 private key is required.')
    const order = orderReference.value.trim().normalize('NFC')
    if (order.length < 1 || order.length > 256 || utf8(order).length > 256) {
      throw new Error('Order reference must contain 1–256 characters and at most 256 UTF-8 bytes.')
    }
    const choice = selected.value
    const nonce = randomHex(16)
    const now = new Date()
    const issuedAt = new Date(Math.floor(now.getTime() / 1000) * 1000)
    const expiresAt = new Date(issuedAt.getTime() + expiresMinutes.value * 60_000)
    const timestamp = (date: Date) => date.toISOString().replace(/\.000Z$/, 'Z')
    const merchantId = profile.value.merchant_id
    const nonceBytes = Uint8Array.from(nonce.match(/../g)!.map(byte => parseInt(byte, 16)))
    const paymentId = 'ccp1_' + hex(await sha256(concat(
      field(1, utf8('CLOUDCHAINPAY-PAYMENT-ID-V1')),
      field(2, utf8(merchantId)),
      field(3, utf8(order)),
      field(4, nonceBytes),
    )))
    const rawAmount = amountBaseUnits(amount.value, choice.asset.decimals)
    const recipientAddress = recipient.value.trim()
    const commitment = hex(await sha256(concat(
      field(1, utf8('CLOUDCHAINPAY-RECIPIENT-COMMITMENT-V1')),
      field(2, utf8(choice.chainRef)),
      field(3, utf8(recipientAddress)),
    )))
    const [chainHash, assetHash] = await Promise.all([profileHash(choice.chain, 'chain'), profileHash(choice.asset, 'asset')])
    const intent: Record<string, unknown> = {
      protocol_version: '0.1',
      merchant_id: merchantId,
      payment_id: paymentId,
      order_reference: order,
      order_nonce: nonce,
      payment_nonce: randomHex(16),
      payment_options: [{
        option_id: choice.optionId,
        chain_ref: choice.chainRef,
        chain_profile_ref: { profile_id: choice.chain.profile_id, profile_version: choice.chain.profile_version, profile_hash: chainHash },
        asset_ref: {
          profile_id: choice.asset.profile_id,
          profile_version: choice.asset.profile_version,
          profile_hash: assetHash,
          standard: choice.asset.asset_standard,
          identifier: choice.asset.asset_identifier,
          decimals: choice.asset.decimals,
        },
        recipient: recipientAddress,
        amount_base_units: rawAmount,
        binding_profile: choice.binding,
        finality_profile: choice.finality,
        recipient_commitment: commitment,
      }],
      issued_at: timestamp(issuedAt),
      expires_at: timestamp(expiresAt),
    }
    const digest = await sha256(concat(utf8('CCP-INTENT-HASH-V1\0'), utf8(canonicalize(intent))))
    const keyId = profile.value.signing_key_id
    const keyIdBytes = utf8(keyId)
    if (!/^[A-Za-z0-9._:-]{1,128}$/.test(keyId) || keyIdBytes.length > 128) {
      throw new Error('Signing key ID must contain 1–128 ASCII letters, digits, dots, underscores, colons or hyphens.')
    }
    const message = concat(utf8('CCP-INTENT-SIGN-V1\0'), digest, new Uint8Array([keyIdBytes.length >> 8, keyIdBytes.length & 255]), keyIdBytes)
    const key = await importSigningKey(privateKey.value)
    const signature = new Uint8Array(await crypto.subtle.sign({ name: 'Ed25519' } as AlgorithmIdentifier, key, arrayBuffer(message)))
    const envelope = {
      intent,
      signature: {
        signature_version: '0.1',
        signature_algorithm: 'Ed25519',
        key_id: keyId,
        intent_hash: hex(digest),
        signature: btoa(String.fromCharCode(...signature)),
      },
    }
    result.value = await api.createPaymentIntent(envelope)
    privateKey.value = ''
    await router.replace({ path: '/payments', query: { paymentId } })
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Payment Intent creation failed.'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page">
    <header class="topbar"><div><div class="eyebrow">WORKSPACE / PAYMENTS / CREATE</div><h1>Create payment</h1></div><router-link class="secondary-button" to="/payments">Back to payments</router-link></header>
    <section class="welcome"><div><p class="eyebrow light">SIGNED PAYMENT INTENT · PROTOCOL 0.1</p><h2>Create a payment <em>request.</em></h2><p class="welcome-copy">The Intent is constructed and signed in this browser. Your private key is not sent to the portal backend or stored in browser storage.</p></div><div class="welcome-art"><div class="orbit orbit-one"></div><div class="orbit orbit-two"></div><div class="orbit-core">+</div></div></section>
    <p v-if="error" class="form-error api-error">{{ error }}</p>
    <div v-if="loadingProfile" class="profile-loading">Loading merchant signing profile…</div>
    <template v-else-if="profile">
      <div class="section-heading"><div><h3>Merchant signing identity</h3><p>Merchant ID and signing key ID are read from the authenticated core API.</p></div></div>
      <section class="status-card payment-form-card">
        <div class="detail-row"><span>Merchant ID</span><code>{{ profile.merchant_id }}</code></div>
        <div class="detail-row"><span>Signing key ID</span><strong>{{ profile.signing_key_id }}</strong></div>
        <div class="detail-row"><span>Merchant status</span><strong>{{ profile.status }}</strong></div>
      </section>
      <div class="section-heading lower"><div><h3>Payment details</h3><p>USDT chain and asset profile documents are bundled from the core API repository.</p></div></div>
      <section class="status-card payment-form-card">
        <form class="intent-form" @submit.prevent="createIntent">
          <label>Order reference<input v-model="orderReference" maxlength="256" placeholder="e.g. order-2026-0001" required /></label>
          <label>Network<select v-model="network"><option value="ethereum">Ethereum Mainnet · USDT (ERC-20)</option><option value="tron">TRON Mainnet · USDT (TRC-20)</option></select></label>
          <label>Amount (USDT)<input v-model="amount" inputmode="decimal" placeholder="25.00" required /></label>
          <label>Recipient address<input v-model="recipient" :placeholder="network === 'ethereum' ? '0x…' : 'T…'" required /></label>
          <label>Intent expiry<select v-model.number="expiresMinutes"><option :value="5">5 minutes</option><option :value="15">15 minutes</option><option :value="30">30 minutes</option><option :value="60">60 minutes</option></select></label>
          <div class="profile-note">Both selected chain and asset profiles are currently marked <strong>candidate</strong>, not frozen. The core API may accept the Intent, but payment verification can remain INDETERMINATE. This is not production-verified settlement support.</div>
          <label class="private-key-label">Merchant Ed25519 private key (Base64 seed or PKCS#8 DER)<textarea v-model="privateKey" rows="3" autocomplete="off" spellcheck="false" placeholder="Paste Base64 private key material. It remains in this page's memory only." required /></label>
          <p class="private-key-warning">Never paste an API key here. The private signing key is used locally by Web Crypto and is cleared after successful creation or when leaving this page. It must match the public key registered for this merchant.</p>
          <button class="primary-button" type="submit" :disabled="submitting || !profile || profile.status !== 'ACTIVE'">{{ submitting ? 'Signing and creating…' : 'Sign and create payment' }}</button>
        </form>
      </section>
    </template>
    <footer>CloudChainPay Merchant <span>Payment Intent v0.1 · local Ed25519 signing</span></footer>
  </div>
</template>
