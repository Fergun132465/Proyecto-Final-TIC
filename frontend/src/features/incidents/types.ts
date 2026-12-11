export type Status =
  | 'REGISTRADA' | 'RECIBIDA' | 'PENDIENTE_EVALUACION_TECNICA' | 'EN_DIAGNOSTICO'
  | 'EN_REPARACION' | 'LISTA_PARA_ENTREGA' | 'ENTREGADA' | 'CANCELADA'

export type AiState = 'NO_CONFIGURADA' | 'PENDIENTE' | 'PROCESANDO' | 'COMPLETADA' | 'FALLIDA'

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
  aiState: AiState
  aiProcessingMs: number | null
  possibleCauses: string[]
  recommendations: string[]
}

export type HistoryEntry = {
  previousStatus: Status | null
  newStatus: Status
  observation: string | null
  actor: string | null
  createdAt: string
}

export type Count = { label: string; count: number }
export type Indicators = { total: number; byStatus: Count[]; topCategories: Count[] }
export type Detail = { incident: Incident; history: HistoryEntry[] }
export type Page = { items: Incident[]; page: number; hasNext: boolean }
