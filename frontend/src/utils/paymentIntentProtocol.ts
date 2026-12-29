export function canonicalize(value: unknown): string {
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
export function concat(...parts: Uint8Array[]): Uint8Array {
  const out = new Uint8Array(parts.reduce((sum, part) => sum + part.length, 0))
  let offset = 0
  for (const part of parts) { out.set(part, offset); offset += part.length }
  return out
}
export function utf8(value: string) { return new TextEncoder().encode(value) }
export function hex(bytes: Uint8Array) { return Array.from(bytes, b => b.toString(16).padStart(2, '0')).join('') }
export function randomHex(bytes: number) { return hex(crypto.getRandomValues(new Uint8Array(bytes))) }
function field(tag: number, value: Uint8Array) {
  const length = new Uint8Array(4)
  new DataView(length.buffer).setUint32(0, value.length, false)
  return concat(new Uint8Array([tag]), length, value)
}
export function arrayBuffer(bytes: Uint8Array): ArrayBuffer {
  return bytes.buffer.slice(bytes.byteOffset, bytes.byteOffset + bytes.byteLength) as ArrayBuffer
}
export async function sha256(data: Uint8Array) {
  return new Uint8Array(await crypto.subtle.digest('SHA-256', arrayBuffer(data)))
}
export async function profileHash(document: unknown, kind: 'chain' | 'asset') {
  const domain = kind === 'chain' ? 'CCP-CHAIN-PROFILE-CONTENT-HASH-V1\0' : 'CCP-ASSET-PROFILE-CONTENT-HASH-V1\0'
  return hex(await sha256(concat(utf8(domain), utf8(canonicalize(document)))))
}
export async function derivePaymentId(merchantId: string, orderReference: string, nonceBytes: Uint8Array) {
  return 'ccp1_' + hex(await sha256(concat(
    field(1, utf8('CLOUDCHAINPAY-PAYMENT-ID-V1')),
    field(2, utf8(merchantId)),
    field(3, utf8(orderReference)),
    field(4, nonceBytes),
  )))
}
export async function deriveRecipientCommitment(chainRef: string, recipient: string) {
  return hex(await sha256(concat(
    field(1, utf8('CLOUDCHAINPAY-RECIPIENT-COMMITMENT-V1')),
    field(2, utf8(chainRef)),
    field(3, utf8(recipient)),
  )))
}
export function amountBaseUnits(value: string, decimals: number) {
  const match = /^(0|[1-9][0-9]*)(?:\.([0-9]+))?$/.exec(value.trim())
  if (!match || (match[2]?.length ?? 0) > decimals) throw new Error(`Amount must be a positive decimal with at most ${decimals} decimal places.`)
  const fraction = (match[2] ?? '').padEnd(decimals, '0')
  const units = BigInt(match[1]) * (10n ** BigInt(decimals)) + BigInt(fraction || '0')
  if (units <= 0n) throw new Error('Amount must be greater than zero.')
  return units.toString()
}
