import { useEffect, useRef, useState } from 'react'
import { useLive } from '@/features/realtime/live-provider'
import { isAbort } from '@/shared/lib/api'
import { getActivity, type Activity } from './services/history.service'

/** Últimos movimientos; marca como "nuevos" los que llegan después de la primera carga. */
export function useActivity(limit: number) {
  const { revision } = useLive()
  const [items, setItems] = useState<Activity[] | null>(null)
  const [fresh, setFresh] = useState<ReadonlySet<number>>(new Set())
  const [error, setError] = useState('')
  const known = useRef<Set<number> | null>(null)

  useEffect(() => {
    const controller = new AbortController()
    getActivity(limit, controller.signal)
      .then((value) => {
        const before = known.current
        setFresh(before ? new Set(value.filter((entry) => !before.has(entry.id)).map((entry) => entry.id)) : new Set())
        known.current = new Set(value.map((entry) => entry.id))
        setItems(value)
        setError('')
      })
      .catch((cause: unknown) => {
        if (!isAbort(cause)) setError(cause instanceof Error ? cause.message : 'No se pudo cargar el historial.')
      })
    return () => controller.abort()
  }, [limit, revision])

  return { items, fresh, error }
}
