export interface HealthResponse { status: string; service: string }
export interface UpstreamStatus {
  configured: boolean
  status: 'NOT_CONFIGURED' | 'REACHABLE' | 'UNAVAILABLE'
  message?: string
  response?: Record<string, unknown>
}

let authorization = ''

export function setPortalCredentials(username: string, password: string) {
  authorization = `Basic ${btoa(`${username}:${password}`)}`
}

export function clearPortalCredentials() {
  authorization = ''
}

async function get<T>(path: string): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (authorization) headers.Authorization = authorization
  const response = await fetch(path, { headers })
  if (response.status === 401) throw new Error('AUTH_REQUIRED')
  if (!response.ok) {
    const body = await response.json().catch(() => ({}))
    throw new Error(body.detail || body.message || `Request failed (${response.status})`)
  }
  return response.json() as Promise<T>
}

export const api = {
  health: () => get<HealthResponse>('/api/health'),
  upstreamStatus: () => get<UpstreamStatus>('/api/upstream/status'),
  payment: (paymentId: string) => get<Record<string, unknown>>(`/api/portal/payments/${encodeURIComponent(paymentId)}`),
  paymentStatus: (paymentId: string) => get<Record<string, unknown>>(`/api/portal/payments/${encodeURIComponent(paymentId)}/status`),
}
