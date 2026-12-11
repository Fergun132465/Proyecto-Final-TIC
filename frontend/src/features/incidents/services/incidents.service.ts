import { api } from '@/shared/lib/api'
import type { Detail, Indicators, Page, Status } from '../types'

export const searchIncidents = (q: string, status: Status | '', page: number, signal?: AbortSignal) =>
  api.get<Page>('/incidents', { params: { q, page, status: status || undefined }, signal }).then((r) => r.data)

export const getIndicators = (signal?: AbortSignal) =>
  api.get<Indicators>('/incidents/indicators', { signal }).then((r) => r.data)

export const getIncident = (code: string, signal?: AbortSignal) =>
  api.get<Detail>(`/incidents/${encodeURIComponent(code)}`, { signal }).then((r) => r.data)

export const updateIncident = (code: string, status: Status | undefined, observation: string) =>
  api.patch(`/incidents/${encodeURIComponent(code)}`, { status, observation }).then(() => undefined)
