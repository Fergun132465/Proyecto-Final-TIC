import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Overview } from './Overview'
import { Icon, Sidebar, type View } from './Workspace'
import {
  getIncident, getIndicators, searchIncidents, SessionExpired, statuses, subscribeToIncidentChanges, updateIncident,
  type Detail, type Indicators, type Page, type Status,
} from './services/incidents'

const field = 'field'
const button = 'button'
const primary = 'button button-primary'
const date = new Intl.DateTimeFormat('es-PE', { dateStyle: 'short', timeStyle: 'short', timeZone: 'America/Lima' })
const label = (value: string) => value.replaceAll('_', ' ').toLocaleLowerCase('es')
const aiLabels = { NO_CONFIGURADA: 'IA sin configurar', PENDIENTE: 'Análisis pendiente', COMPLETADA: 'Análisis disponible', FALLIDA: 'Análisis no disponible' }

type Props = {
  email: string
  signOut: () => void
  expired: () => void
  authError: string
}

export default function Dashboard({ email, signOut, expired, authError }: Props) {
  const [view, setView] = useState<View>('resumen')
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState<{ q: string; status: Status | ''; page: number }>({ q: '', status: '', page: 0 })
  const [results, setResults] = useState<Page | null>(null)
  const [indicators, setIndicators] = useState<Indicators | null>(null)
  const [selected, setSelected] = useState('')
  const [detail, setDetail] = useState<Detail | null>(null)
  const [newStatus, setNewStatus] = useState<Status>('RECIBIDA')
  const [note, setNote] = useState('')
  const [revision, setRevision] = useState(0)
  const [saving, setSaving] = useState(false)
  const [listError, setListError] = useState('')
  const [metricsError, setMetricsError] = useState('')
  const [detailError, setDetailError] = useState('')
  const statusEdited = useRef(false)

  useEffect(() => {
    if (view !== 'incidencias') return
    const controller = new AbortController()
    searchIncidents(filter.q, filter.status, filter.page, controller.signal)
      .then((value) => { setResults(value); setListError('') })
      .catch((cause: unknown) => {
        if (controller.signal.aborted) return
        if (cause instanceof SessionExpired) expired()
        else setListError('No se pudieron cargar las incidencias.')
      })
    return () => controller.abort()
  }, [view, filter, revision, expired])

  useEffect(() => {
    const controller = new AbortController()
    getIndicators(controller.signal)
      .then((value) => { setIndicators(value); setMetricsError('') })
      .catch((cause: unknown) => {
        if (controller.signal.aborted) return
        if (cause instanceof SessionExpired) expired()
        else setMetricsError('No se pudieron cargar los indicadores.')
      })
    return () => controller.abort()
  }, [revision, expired])

  useEffect(() => {
    if (!selected || view !== 'incidencias') return
    const controller = new AbortController()
    getIncident(selected, controller.signal)
      .then((value) => {
        setDetail(value)
        if (!statusEdited.current) setNewStatus(value.incident.status)
        setDetailError('')
      })
      .catch((cause: unknown) => {
        if (controller.signal.aborted) return
        if (cause instanceof SessionExpired) expired()
        else setDetailError('No se pudo cargar el detalle.')
      })
    return () => controller.abort()
  }, [view, selected, revision, expired])

  // Tiempo real: cada cambio de una incidencia (Telegram, diagnóstico o estado) refresca listado, indicadores y detalle.
  useEffect(() => {
    let timer: number | undefined
    const unsubscribe = subscribeToIncidentChanges(() => {
      window.clearTimeout(timer)
      timer = window.setTimeout(() => setRevision((value) => value + 1), 300)
    })
    return () => { window.clearTimeout(timer); unsubscribe() }
  }, [])

  function show(code: string) {
    if (code === selected) return
    setSelected(code)
    statusEdited.current = false
    setDetail(null)
    setNote('')
    setDetailError('')
  }

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSaving(true)
    setDetailError('')
    try {
      await updateIncident(selected, newStatus === detail?.incident.status ? undefined : newStatus, note.trim())
      setNote('')
      statusEdited.current = false
      setRevision((value) => value + 1)
    } catch (cause) {
      if (cause instanceof SessionExpired) expired()
      else setDetailError(cause instanceof Error ? cause.message : 'No se pudo guardar.')
    } finally {
      setSaving(false)
    }
  }

  const incident = detail?.incident
  return (
    <div className="workspace">
      <Sidebar view={view} email={email} onNavigate={setView} onSignOut={signOut} />
      <main className="workspace-main">
        <div className="workspace-content">
          <header className="page-heading">
            <div>
              <h1>{view === 'resumen' ? 'Resumen de atención' : 'Incidencias'}</h1>
              <p>{view === 'resumen'
                ? 'Consulta el estado de las solicitudes de servicio técnico.'
                : 'Busca solicitudes y actualiza su estado de atención.'}</p>
            </div>
            <button className={button} disabled={saving} onClick={() => setRevision((value) => value + 1)}>
              <Icon name="refresh" />Actualizar datos
            </button>
          </header>
          {authError && <p role="alert" className="alert">{authError}</p>}
          {view === 'resumen' && <Overview indicators={indicators} error={metricsError}
            onOpenIncidents={() => setView('incidencias')} />}
          {view === 'incidencias' && (
            <div className="incident-layout">
              <section aria-label="Listado de incidencias" className="surface incident-list" hidden={!!selected}>
                <form className="incident-filters" onSubmit={(event) => {
                  event.preventDefault()
                  setFilter({ ...filter, q: search.trim(), page: 0 })
                }}>
                  <label className="filter-search">
                    Buscar por código, cliente o falla
                    <input value={search} maxLength={150} placeholder="Escribe para buscar" onChange={(event) => setSearch(event.target.value)} className={field} />
                  </label>
                  <label className="filter-status">Estado
                    <select className={field} value={filter.status} onChange={(event) => setFilter({ ...filter, status: event.target.value as Status | '', page: 0 })}>
                      <option value="">Todos</option>
                      {Object.entries(statuses).map(([key, name]) => <option value={key} key={key}>{name}</option>)}
                    </select>
                  </label>
                  <button className={primary}>Buscar</button>
                </form>
                {listError && <p role="alert" className="alert">{listError}</p>}
                {!results && !listError && <p role="status" className="empty-state">Cargando incidencias…</p>}
                {results?.items.length === 0 && <div className="empty-state"><span className="metric-icon teal"><Icon name="ticket" /></span><p>No hay incidencias para estos filtros.</p></div>}
                {!!results?.items.length && (
                  <div className="table-scroll">
                    <table className="incident-table">
                      <thead>
                        <tr>{['Código', 'Cliente y equipo', 'Estado', 'Registro'].map((value) => <th key={value}>{value}</th>)}</tr>
                      </thead>
                      <tbody>
                        {results.items.map((item) => (
                          <tr key={item.trackingCode}>
                            <td><button disabled={saving} className="tracking-link" onClick={() => show(item.trackingCode)}>{item.trackingCode}</button></td>
                            <td>{item.customerFullName}<span className="table-secondary capitalize">{label(item.deviceType)}</span></td>
                            <td><span className={`status-pill status-${item.status.toLowerCase()}`}>{statuses[item.status]}</span></td>
                            <td>{date.format(new Date(item.createdAt))}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
                {results && (results.page > 0 || results.hasNext) && (
                  <div className="pagination">
                    <button className={button} disabled={filter.page === 0} onClick={() => setFilter({ ...filter, page: filter.page - 1 })}>Anterior</button>
                    <span>Página {results.page + 1}</span>
                    <button className={button} disabled={!results.hasNext || filter.page !== results.page} onClick={() => setFilter({ ...filter, page: filter.page + 1 })}>Siguiente</button>
                  </div>
                )}
              </section>
              {selected && (
                <section aria-label="Detalle de incidencia" className="surface incident-detail">
                  <div className="flex items-start justify-between gap-3">
                    <h2 className="detail-code">{selected}</h2>
                    <button className={button} disabled={saving} onClick={() => show('')}>Volver al listado</button>
                  </div>
                  {detailError && <p role="alert" className="alert mt-3">{detailError}</p>}
                  {!incident && !detailError && <p role="status" className="mt-3">Cargando detalle…</p>}
                  {incident && detail && (
                    <div className="mt-4 space-y-5 text-sm">
                      <div>
                        <h3 className="text-lg font-semibold">{incident.customerFullName}</h3>
                        <p className="text-slate-600">{incident.phone} · {label(incident.deviceType)} {incident.deviceBrand} {incident.deviceModel}</p>
                        <p className="mt-3 whitespace-pre-wrap break-words">{incident.description}</p>
                      </div>
                      <div className="rounded-lg bg-slate-50 p-4">
                        <h3 className="font-semibold">Diagnóstico preliminar</h3>
                        <p className="mt-1 text-slate-600">{aiLabels[incident.aiState]}</p>
                        {incident.aiState === 'COMPLETADA' && <>
                          <p className="mt-2 capitalize">{label(incident.category ?? '')} · Prioridad {label(incident.priority ?? '')}</p>
                          <p className="mt-1 text-slate-600">Requiere validación técnica{incident.aiProcessingMs !== null && ` · ${(incident.aiProcessingMs / 1000).toFixed(2)} s`}</p>
                          {[['Posibles causas', incident.possibleCauses], ['Verificaciones sugeridas', incident.recommendations]].map(([title, entries]) => (
                            <div key={String(title)} className="mt-3"><h4 className="font-medium">{title}</h4>
                              <ul className="list-disc pl-5">{(entries as string[]).map((entry, index) => <li key={index}>{entry}</li>)}</ul>
                            </div>
                          ))}
                        </>}
                      </div>
                      <form onSubmit={save} className="grid gap-3 border-t border-slate-200 pt-4">
                        <label className="grid gap-1">Estado de atención
                          <select className={field} value={newStatus} disabled={saving} onChange={(event) => { statusEdited.current = true; setNewStatus(event.target.value as Status) }}>
                            {Object.entries(statuses).map(([key, name]) => <option value={key} key={key}>{name}</option>)}
                          </select>
                        </label>
                        <label className="grid gap-1">Observación técnica
                          <textarea className={field} rows={3} maxLength={4000} disabled={saving} value={note} onChange={(event) => setNote(event.target.value)} />
                        </label>
                        <button className={primary} disabled={saving || (incident.status === newStatus && !note.trim())}>{saving ? 'Guardando…' : 'Guardar cambios'}</button>
                      </form>
                      <div>
                        <h3 className="mb-2 font-semibold">Historial</h3>
                        <ul className="space-y-2">{detail.history.map((entry, index) => (
                          <li key={index} className="rounded-lg bg-slate-50 p-3">
                            <p>{statuses[entry.newStatus]} <span className="text-slate-600">· {date.format(new Date(entry.createdAt))}</span></p>
                            {entry.observation && <p className="mt-1 whitespace-pre-wrap break-words">{entry.observation}</p>}
                            {entry.actor && <p className="mt-1 text-slate-600">{entry.actor}</p>}
                          </li>
                        ))}</ul>
                      </div>
                    </div>
                  )}
                </section>
              )}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
