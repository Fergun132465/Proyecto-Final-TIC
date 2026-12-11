import { useEffect, useState } from 'react'
import { useLive } from '@/features/realtime/live-provider'
import { isAbort } from '@/shared/lib/api'
import { searchIncidents } from '../services/incidents.service'
import type { Page, Status } from '../types'

export type Filter = { q: string; status: Status | ''; page: number }

/** Listado paginado: se vuelve a consultar solo cuando cambian los filtros o llega un evento en vivo. */
export function useIncidents(filter: Filter) {
  const { revision } = useLive()
  const [data, setData] = useState<Page | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const controller = new AbortController()
    setLoading(true)
    searchIncidents(filter.q, filter.status, filter.page, controller.signal)
      .then((page) => { setData(page); setError('') })
      .catch((cause: unknown) => {
        if (isAbort(cause)) return
        setError(cause instanceof Error ? cause.message : 'No se pudieron cargar las incidencias.')
      })
      .finally(() => { if (!controller.signal.aborted) setLoading(false) })
    return () => controller.abort()
  }, [filter.q, filter.status, filter.page, revision])

  return { data, error, loading }
}
