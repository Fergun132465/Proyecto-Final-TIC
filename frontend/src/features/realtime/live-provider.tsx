import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react'
import { useIncidentStream, type StreamEvent, type StreamState } from './use-incident-stream'

type Live = {
  state: StreamState
  /** Últimos eventos recibidos en esta sesión (el más reciente primero). */
  events: StreamEvent[]
  /** Sube con cada ráfaga de cambios: las vistas lo usan para volver a consultar. */
  revision: number
  /** Códigos que cambiaron en la última ráfaga, para resaltarlos un instante. */
  changed: ReadonlySet<string>
}

const LiveContext = createContext<Live | null>(null)

/** Una sola conexión SSE para todo el panel. */
export function LiveProvider({ children }: { children: ReactNode }) {
  const [revision, setRevision] = useState(0)
  const [changed, setChanged] = useState<ReadonlySet<string>>(new Set())
  const onChange = useCallback((batch: StreamEvent[]) => {
    setChanged(new Set(batch.map((event) => event.trackingCode)))
    setRevision((value) => value + 1)
  }, [])
  const { state, events } = useIncidentStream(onChange)
  const value = useMemo(() => ({ state, events, revision, changed }), [state, events, revision, changed])
  return <LiveContext.Provider value={value}>{children}</LiveContext.Provider>
}

export function useLive() {
  const value = useContext(LiveContext)
  if (!value) throw new Error('useLive debe usarse dentro de LiveProvider')
  return value
}
