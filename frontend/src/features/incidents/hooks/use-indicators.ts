import { useEffect, useState } from 'react'
import { useLive } from '@/features/realtime/live-provider'
import { isAbort } from '@/shared/lib/api'
import { getIndicators } from '../services/incidents.service'
import type { Indicators } from '../types'

/** Totales por estado y categoría; se actualizan solos con cada evento en vivo. */
export function useIndicators() {
  const { revision } = useLive()
  const [data, setData] = useState<Indicators | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    getIndicators(controller.signal)
      .then((value) => { setData(value); setError('') })
      .catch((cause: unknown) => {
        if (!isAbort(cause)) setError(cause instanceof Error ? cause.message : 'No se pudieron cargar los indicadores.')
      })
    return () => controller.abort()
  }, [revision])

  return { data, error }
}
