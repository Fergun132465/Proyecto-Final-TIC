import { API_BASE_URL, getCsrfToken } from './auth'

export const statuses = {
  RECIBIDA: 'Recibida',
  PENDIENTE_EVALUACION_TECNICA: 'Pendiente de evaluación técnica',
  EN_DIAGNOSTICO: 'En diagnóstico',
  EN_REPARACION: 'En reparación',
  LISTA_PARA_ENTREGA: 'Lista para entrega',
  ENTREGADA: 'Entregada',
  CANCELADA: 'Cancelada',
}

export type Status = keyof typeof statuses

export type Incident = {
  trackingCode: string
  customerFullName: string
  phone: string
  deviceType: string
  deviceBrand: string | null
  deviceModel: string | null
  description: string
  category: string | null
  priority: string | null
  status: Status
  createdAt: string
  updatedAt: string
  aiState: 'NO_CONFIGURADA' | 'PENDIENTE' | 'COMPLETADA' | 'FALLIDA'
  aiProcessingMs: number | null
  possibleCauses: string[]
  recommendations: string[]
}

type Count = { label: string; count: number }
type History = {
  previousStatus: Status | null
  newStatus: Status
  observation: string | null
  actor: string | null
  createdAt: string
}

export type Indicators = { total: number; byStatus: Count[]; topCategories: Count[] }
export type Detail = { incident: Incident; history: History[] }
export type Page = { items: Incident[]; page: number; hasNext: boolean }

export class SessionExpired extends Error {}

async function request(path: string, init?: RequestInit) {
  const response = await fetch(`${API_BASE_URL}/api/v1/incidents${path}`, {
    ...init,
    credentials: 'include',
  })
  if (response.status === 401) throw new SessionExpired('La sesión expiró.')
  if (!response.ok) {
    const message = response.status === 400 ? 'Revisa los datos ingresados.' : 'No se pudo completar la operación.'
    throw new Error(message)
  }
  return response
}

export async function searchIncidents(q: string, status: Status | '', page: number, signal: AbortSignal) {
  const params = new URLSearchParams({ q, page: String(page) })
  if (status) params.set('status', status)
  return (await request(`?${params}`, { signal })).json() as Promise<Page>
}

export async function getIndicators(signal: AbortSignal) {
  return (await request('/indicators', { signal })).json() as Promise<Indicators>
}

export async function getIncident(code: string, signal: AbortSignal) {
  return (await request(`/${encodeURIComponent(code)}`, { signal })).json() as Promise<Detail>
}

export async function updateIncident(code: string, status: Status | undefined, observation: string) {
  const csrf = await getCsrfToken()
  await request(`/${encodeURIComponent(code)}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
    body: JSON.stringify({ status, observation }),
  })
}

/**
 * Escucha los cambios de incidencias por SSE. El canal es solo de bajada: cada evento avisa que algo
 * cambió y el panel vuelve a consultar. `EventSource` se reconecta solo; al reconectar también se
 * avisa, por si hubo eventos mientras la conexión estaba caída.
 */
export function subscribeToIncidentChanges(onChange: () => void) {
  const source = new EventSource(`${API_BASE_URL}/api/v1/incidents/stream`, { withCredentials: true })
  let reconnected = false
  source.addEventListener('incident', onChange)
  source.addEventListener('error', () => { reconnected = true })
  source.addEventListener('open', () => {
    if (reconnected) onChange()
    reconnected = false
  })
  return () => source.close()
}
