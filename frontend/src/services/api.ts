export interface HealthResponse { status: string; service: string }
export interface UpstreamStatus {
  configured: boolean
  status: 'NOT_CONFIGURED' | 'REACHABLE' | 'UNAVAILABLE'
  message?: string
  response?: Record<string, unknown>
}
export interface MerchantProfile {
  merchant_id: string
  display_name: string
  status: string
  identity_status: string
  signing_key_id: string
  created_at: string
}
export interface ApiKeyRecord {
  api_key_id: string
  api_key_prefix: string
  scopes: string[]
  status: string
  created_at: string
  expires_at?: string | null
  revoked_at?: string | null
  last_used_at?: string | null
}
export interface CreatedApiKey {
  api_key_id: string
  api_key: string
  api_key_prefix: string
  scopes: string[]
  created_at: string
  expires_at?: string | null
}

let authorization = ''
export function setPortalCredentials(username: string, password: string) {
  authorization = `Basic ${btoa(`${username}:${password}`)}`
}
export function clearPortalCredentials() { authorization = '' }
export function hasPortalCredentials() { return authorization.length > 0 }

async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (authorization) headers.Authorization = authorization
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const response = await fetch(path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) })
  if (response.status === 401) throw new Error('AUTH_REQUIRED')
  if (!response.ok) {
    const result = await response.json().catch(() => ({}))
    const detail = typeof result.detail === 'string' ? result.detail : result.message
    throw new Error(detail || `Request failed (${response.status})`)
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export const api = {
  health: () => request<HealthResponse>('/api/health'),
  upstreamStatus: () => request<UpstreamStatus>('/api/upstream/status'),
  merchantProfile: () => request<MerchantProfile>('/api/portal/merchant'),
  createPaymentIntent: (envelope: { intent: Record<string, unknown>; signature: Record<string, unknown> }) =>
    request<Record<string, unknown>>('/api/portal/payments/intents', 'POST', envelope),
  payment: (paymentId: string) => request<Record<string, unknown>>(`/api/portal/payments/${encodeURIComponent(paymentId)}`),
  paymentStatus: (paymentId: string) => request<Record<string, unknown>>(`/api/portal/payments/${encodeURIComponent(paymentId)}/status`),
  paymentVerifications: (paymentId: string) => request<Record<string, unknown>[]>(`/api/portal/payments/${encodeURIComponent(paymentId)}/verifications`),
  listApiKeys: () => request<ApiKeyRecord[]>('/api/portal/api-keys'),
  createApiKey: (payload: { scopes: string[]; expires_in_seconds?: number }) =>
    request<CreatedApiKey>('/api/portal/api-keys', 'POST', payload),
  revokeApiKey: (id: string) => request<void>(`/api/portal/api-keys/${encodeURIComponent(id)}`, 'DELETE'),
  receipt: (receiptId: string) => request<Record<string, unknown>>(`/api/portal/receipts/${encodeURIComponent(receiptId)}`),
  verifyReceipt: (receipt: Record<string, unknown>) =>
    request<Record<string, unknown>>('/api/portal/receipts/verify', 'POST', { receipt }),
}
