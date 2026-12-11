import { api } from '@/shared/lib/api'
import type { Status } from '@/features/incidents/types'

export type Activity = {
  id: number
  trackingCode: string
  customerFullName: string
  equipo: string
  previousStatus: Status | null
  newStatus: Status
  observation: string | null
  actor: string | null
  createdAt: string
}

export const getActivity = (limit: number, signal?: AbortSignal) =>
  api.get<Activity[]>('/incidents/activity', { params: { limit }, signal }).then((r) => r.data)
