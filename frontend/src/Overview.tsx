import { Icon } from './Workspace'
import { statuses, type Indicators } from './services/incidents'

export function Overview({ indicators, error, onOpenIncidents }: {
  indicators: Indicators | null
  error: string
  onOpenIncidents: () => void
}) {
  if (error) return <p className="alert" role="alert">{error}</p>
  if (!indicators) return <p className="surface empty-state" role="status">Cargando indicadores…</p>

  const counts = new Map(indicators.byStatus.map(({ label, count }) => [label, count]))
  const delivered = counts.get('ENTREGADA') ?? 0
  const inProgress = Math.max(0, indicators.total - delivered - (counts.get('CANCELADA') ?? 0))
  const maxStatus = Math.max(1, ...counts.values())
  const maxCategory = Math.max(1, ...indicators.topCategories.map(({ count }) => count))

  const metrics = [
    { label: 'Total registradas', value: indicators.total, icon: 'ticket', tone: 'teal' },
    { label: 'En atención', value: inProgress, icon: 'activity', tone: 'blue' },
    { label: 'Entregadas', value: delivered, icon: 'check', tone: 'green' },
  ] as const

  return (
    <>
      <section aria-label="Indicadores" className="metric-grid">
        {metrics.map((metric) => (
          <div className="surface metric" key={metric.label}>
            <span className={`metric-icon ${metric.tone}`}><Icon name={metric.icon} /></span>
            <h2>{metric.label}</h2>
            <p>{metric.value.toLocaleString('es-PE')}</p>
          </div>
        ))}
      </section>
      <div className="chart-grid">
        <section className="surface chart-card" aria-labelledby="by-status">
          <div className="chart-title">
            <h2 id="by-status">Incidencias por estado</h2>
            <button type="button" className="text-button" onClick={onOpenIncidents}>Ver incidencias <Icon name="arrow" /></button>
          </div>
          <ul className="chart-list">
            {Object.entries(statuses).map(([key, name]) => (
              <Bar key={key} label={name} count={counts.get(key) ?? 0} max={maxStatus} />
            ))}
          </ul>
        </section>
        <section className="surface chart-card categories" aria-labelledby="by-category">
          <div className="chart-title"><h2 id="by-category">Categorías frecuentes</h2></div>
          {indicators.topCategories.length ? (
            <ul className="chart-list">
              {indicators.topCategories.map(({ label, count }) => (
                <Bar key={label} label={label.replaceAll('_', ' ').toLocaleLowerCase('es')} count={count} max={maxCategory} />
              ))}
            </ul>
          ) : (
            <div className="category-empty">
              <span className="metric-icon teal"><Icon name="summary" /></span>
              <p>Sin incidencias clasificadas</p>
            </div>
          )}
        </section>
      </div>
    </>
  )
}

function Bar({ label, count, max }: { label: string; count: number; max: number }) {
  return (
    <li>
      <div className="bar-label"><span>{label}</span><strong>{count.toLocaleString('es-PE')}</strong></div>
      <div className="bar-track" aria-hidden="true"><span style={{ width: `${(count / max) * 100}%` }} /></div>
    </li>
  )
}
