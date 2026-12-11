import { useMemo, useState } from 'react'
import { IncidentSheet } from '@/features/incidents/components/incident-sheet'
import { cn } from '@/lib/utils'
import { PageHeader } from '@/shared/components/page-header'
import { ActivityFeed } from './components/activity-feed'
import type { Activity } from './services/history.service'
import { useActivity } from './use-activity'

const FILTERS = [
  { id: 'all', label: 'Todo' },
  { id: 'new', label: 'Nuevas solicitudes' },
  { id: 'status', label: 'Cambios de estado' },
  { id: 'note', label: 'Observaciones' },
] as const
type FilterId = (typeof FILTERS)[number]['id']

const matches = (entry: Activity, filter: FilterId) =>
  filter === 'all' || (filter === 'new' ? entry.previousStatus === null
    : filter === 'note' ? entry.previousStatus === entry.newStatus
      : entry.previousStatus !== null && entry.previousStatus !== entry.newStatus)

const dayFormat = new Intl.DateTimeFormat('es-PE', { dateStyle: 'full', timeZone: 'America/Lima' })
const dayKey = (value: string) => new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Lima' }).format(new Date(value))

function dayLabel(value: string) {
  const today = dayKey(new Date().toISOString())
  const yesterday = dayKey(new Date(Date.now() - 86_400_000).toISOString())
  const key = dayKey(value)
  return key === today ? 'Hoy' : key === yesterday ? 'Ayer' : dayFormat.format(new Date(value))
}

export function HistoryPage() {
  const { items, fresh, error } = useActivity(80)
  const [filter, setFilter] = useState<FilterId>('all')
  const [selected, setSelected] = useState<string | null>(null)

  const groups = useMemo(() => {
    const result = new Map<string, Activity[]>()
    for (const entry of items?.filter((item) => matches(item, filter)) ?? []) {
      const label = dayLabel(entry.createdAt)
      result.set(label, [...(result.get(label) ?? []), entry])
    }
    return result
  }, [items, filter])

  return (
    <>
      <PageHeader title="Historial" description="Todos los movimientos de las solicitudes, del más reciente al más antiguo. Se actualiza en vivo." />

      <div className="flex flex-wrap gap-2.5" role="tablist" aria-label="Filtrar movimientos">
        {FILTERS.map((item) => (
          <button key={item.id} type="button" role="tab" aria-selected={filter === item.id} onClick={() => setFilter(item.id)}
            className={cn('rounded-full px-4 py-2 text-sm font-medium ring-1 transition',
              filter === item.id ? 'bg-primary text-primary-foreground ring-transparent' : 'bg-card/60 text-muted-foreground ring-border hover:text-foreground')}>
            {item.label}
          </button>
        ))}
      </div>

      {error && !items ? <p role="alert" className="text-destructive text-sm">{error}</p> : (
        <div className="space-y-9">
          {items === null && <ActivityFeed items={null} fresh={fresh} onSelect={setSelected} />}
          {[...groups].map(([label, entries]) => (
            <section key={label}>
              <h2 className="text-muted-foreground mb-4 text-sm font-semibold first-letter:uppercase">{label}</h2>
              <div className="glass rounded-2xl p-4 sm:p-5"><ActivityFeed items={entries} fresh={fresh} onSelect={setSelected} /></div>
            </section>
          ))}
          {items !== null && groups.size === 0 && <ActivityFeed items={[]} fresh={fresh} onSelect={setSelected} />}
        </div>
      )}

      <IncidentSheet code={selected} onClose={() => setSelected(null)} />
    </>
  )
}
