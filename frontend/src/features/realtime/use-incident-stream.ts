import { useEffect, useRef, useState } from 'react'
import { API_ORIGIN } from '@/shared/lib/api'

export type StreamEvent = {
  id: number
  type: 'CREATED' | 'UPDATED' | 'DIAGNOSED'
  trackingCode: string
  at: number
}

export type StreamState = 'connecting' | 'live' | 'offline'

/**
 * Canal SSE del panel (solo de bajada). Cada evento avisa de un cambio; `onChange` recibe un
 * aviso ya agrupado (300 ms) para que la vista vuelva a consultar. `EventSource` reconecta solo y
 * al volver la conexión se refresca por si hubo cambios mientras estuvo caída.
 */
export function useIncidentStream(onChange: (events: StreamEvent[]) => void) {
  const [state, setState] = useState<StreamState>('connecting')
  const [events, setEvents] = useState<StreamEvent[]>([])
  const callback = useRef(onChange)
  callback.current = onChange

  useEffect(() => {
    let sequence = 0
    let pending: StreamEvent[] = []
    let timer: number | undefined
    let wasOffline = false
    const source = new EventSource(`${API_ORIGIN}/api/v1/incidents/stream`, { withCredentials: true })

    const flush = () => {
      const batch = pending
      pending = []
      callback.current(batch)
    }
    const schedule = () => {
      window.clearTimeout(timer)
      timer = window.setTimeout(flush, 300)
    }

    source.addEventListener('open', () => {
      setState('live')
      if (wasOffline) schedule()
      wasOffline = false
    })
    source.addEventListener('error', () => {
      wasOffline = true
      setState(source.readyState === EventSource.CLOSED ? 'offline' : 'connecting')
    })
    source.addEventListener('incident', (message) => {
      try {
        const data = JSON.parse((message as MessageEvent<string>).data) as Omit<StreamEvent, 'id' | 'at'>
        const event: StreamEvent = { ...data, id: ++sequence, at: Date.now() }
        pending.push(event)
        setEvents((current) => [event, ...current].slice(0, 25))
        schedule()
      } catch {
        schedule()
      }
    })

    return () => {
      window.clearTimeout(timer)
      source.close()
    }
  }, [])

  return { state, events }
}
