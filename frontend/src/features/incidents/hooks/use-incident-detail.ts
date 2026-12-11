import { useCallback, useEffect, useState } from 'react'
import { useLive } from '@/features/realtime/live-provider'
import { isAbort } from '@/shared/lib/api'
import { getIncident } from '../services/incidents.service'
import type { Detail } from '../types'

/** Detalle de una incidencia; se refresca solo cuando llega un evento en vivo. */
export function useIncidentDetail(code: string | null) {
  const { revision } = useLive()
  const [detail, setDetail] = useState<Detail | null>(null)
  const [error, setError] = useState('')
  const [tick, setTick] = useState(0)

  useEffect(() => { setDetail(null); setError('') }, [code])

  useEffect(() => {
    if (!code) return
    const controller = new AbortController()
    getIncident(code, controller.signal)
      .then((value) => { setDetail(value); setError('') })
      .catch((cause: unknown) => {
        if (!isAbort(cause)) setError(cause instanceof Error ? cause.message : 'No se pudo cargar el detalle.')
      })
    return () => controller.abort()
  }, [code, revision, tick])

  const reload = useCallback(() => setTick((value) => value + 1), [])
  return { detail, error, reload }
}
