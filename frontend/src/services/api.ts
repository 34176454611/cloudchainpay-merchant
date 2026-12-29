export interface HealthResponse { status: string; service: string }
export interface UpstreamStatus {
  configured: boolean
  status: 'NOT_CONFIGURED' | 'REACHABLE' | 'UNAVAILABLE'
  message?: string
  response?: Record<string, unknown>
}

async function get<T>(path: string): Promise<T> {
  const response = await fetch(path, { headers: { Accept: 'application/json' } })
  if (!response.ok) throw new Error(`Request failed (${response.status})`)
  return response.json() as Promise<T>
}

export const api = {
  health: () => get<HealthResponse>('/api/health'),
  upstreamStatus: () => get<UpstreamStatus>('/api/upstream/status'),
}
