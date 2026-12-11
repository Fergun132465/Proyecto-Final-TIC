import type { Status } from './types'

/** Orden del recorrido normal de una solicitud (Cancelada queda aparte). */
export const FLOW: Status[] = [
  'REGISTRADA', 'RECIBIDA', 'PENDIENTE_EVALUACION_TECNICA', 'EN_DIAGNOSTICO', 'EN_REPARACION', 'LISTA_PARA_ENTREGA', 'ENTREGADA',
]

type StatusMeta = { label: string; short: string; badge: string; dot: string; bar: string; soft: string }

export const STATUS: Record<Status, StatusMeta> = {
  REGISTRADA: {
    label: 'Registrada, falta entregar el equipo', short: 'Registrada',
    badge: 'bg-slate-500/10 text-slate-700 ring-slate-500/25 dark:text-slate-300', dot: 'bg-slate-400', bar: '#94a3b8', soft: 'from-slate-500/15',
  },
  RECIBIDA: {
    label: 'Recibida', short: 'Recibida',
    badge: 'bg-cyan-500/10 text-cyan-800 ring-cyan-500/30 dark:text-cyan-300', dot: 'bg-cyan-500', bar: '#06b6d4', soft: 'from-cyan-500/15',
  },
  PENDIENTE_EVALUACION_TECNICA: {
    label: 'Pendiente de evaluación técnica', short: 'Evaluación',
    badge: 'bg-amber-500/10 text-amber-700 ring-amber-500/30 dark:text-amber-300', dot: 'bg-amber-500', bar: '#f59e0b', soft: 'from-amber-500/15',
  },
  EN_DIAGNOSTICO: {
    label: 'En diagnóstico', short: 'Diagnóstico',
    badge: 'bg-blue-500/10 text-blue-700 ring-blue-500/30 dark:text-blue-300', dot: 'bg-blue-500', bar: '#3b82f6', soft: 'from-blue-500/15',
  },
  EN_REPARACION: {
    label: 'En reparación', short: 'Reparación',
    badge: 'bg-orange-500/10 text-orange-700 ring-orange-500/30 dark:text-orange-300', dot: 'bg-orange-500', bar: '#f97316', soft: 'from-orange-500/15',
  },
  LISTA_PARA_ENTREGA: {
    label: 'Lista para entrega', short: 'Lista',
    badge: 'bg-emerald-500/10 text-emerald-700 ring-emerald-500/30 dark:text-emerald-300', dot: 'bg-emerald-500', bar: '#10b981', soft: 'from-emerald-500/15',
  },
  ENTREGADA: {
    label: 'Entregada', short: 'Entregada',
    badge: 'bg-teal-500/10 text-teal-700 ring-teal-500/30 dark:text-teal-300', dot: 'bg-teal-500', bar: '#14b8a6', soft: 'from-teal-500/15',
  },
  CANCELADA: {
    label: 'Cancelada', short: 'Cancelada',
    badge: 'bg-rose-500/10 text-rose-700 ring-rose-500/30 dark:text-rose-300', dot: 'bg-rose-500', bar: '#f43f5e', soft: 'from-rose-500/15',
  },
}

export const PRIORITY: Record<string, { label: string; badge: string }> = {
  URGENTE: { label: 'Urgente', badge: 'bg-rose-500/10 text-rose-700 ring-rose-500/30 dark:text-rose-300' },
  ALTA: { label: 'Alta', badge: 'bg-orange-500/10 text-orange-700 ring-orange-500/30 dark:text-orange-300' },
  MEDIA: { label: 'Media', badge: 'bg-amber-500/10 text-amber-700 ring-amber-500/30 dark:text-amber-300' },
  BAJA: { label: 'Baja', badge: 'bg-emerald-500/10 text-emerald-700 ring-emerald-500/30 dark:text-emerald-300' },
}

export const AI_STATE: Record<string, string> = {
  NO_CONFIGURADA: 'IA sin configurar',
  PENDIENTE: 'En cola para análisis',
  PROCESANDO: 'Analizando con IA…',
  COMPLETADA: 'Análisis disponible',
  FALLIDA: 'Análisis no disponible',
}

export const DEVICE: Record<string, string> = { COMPUTADORA: 'Computadora', LAPTOP: 'Laptop', IMPRESORA: 'Impresora', OTRO: 'Otro equipo' }

export const deviceName = (incident: { deviceType: string; deviceBrand: string | null; deviceModel: string | null }) =>
  [DEVICE[incident.deviceType] ?? incident.deviceType, incident.deviceBrand, incident.deviceModel].filter(Boolean).join(' · ')
