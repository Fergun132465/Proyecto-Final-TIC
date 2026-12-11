import { ChevronLeftIcon, ChevronRightIcon, SearchIcon } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { cn } from '@/lib/utils'
import { useLive } from '@/features/realtime/live-provider'
import { PageHeader } from '@/shared/components/page-header'
import { IncidentSheet } from './components/incident-sheet'
import { IncidentTable } from './components/incident-table'
import { STATUS } from './constants'
import { useIncidents } from './hooks/use-incidents'
import { useIndicators } from './hooks/use-indicators'
import type { Status } from './types'

const TABS: { value: Status | ''; label: string }[] = [
  { value: '', label: 'Todas' },
  ...(Object.keys(STATUS) as Status[]).map((value) => ({ value, label: STATUS[value].short })),
]

export function IncidentsPage() {
  const { changed } = useLive()
  const { data: indicators } = useIndicators()
  const [search, setSearch] = useState('')
  const [q, setQ] = useState('')
  const [status, setStatus] = useState<Status | ''>('')
  const [page, setPage] = useState(0)
  const [selected, setSelected] = useState<string | null>(null)
  const { data, error, loading } = useIncidents({ q, status, page })

  useEffect(() => {
    const timer = window.setTimeout(() => { setQ(search.trim()); setPage(0) }, 300)
    return () => window.clearTimeout(timer)
  }, [search])

  const counts = new Map(indicators?.byStatus.map((item) => [item.label, item.count]))

  return (
    <>
      <PageHeader title="Incidencias" description="Busca solicitudes, revisa el diagnóstico de la IA y actualiza su estado." />

      <div className="glass overflow-hidden rounded-2xl">
        <div className="space-y-4 border-b p-5 sm:p-6">
          <div className="relative max-w-lg">
            <SearchIcon className="text-muted-foreground pointer-events-none absolute top-1/2 left-3 size-4 -translate-y-1/2" />
            <Input value={search} onChange={(event) => setSearch(event.target.value)} className="h-11 pl-10 text-[15px]" type="search"
              placeholder="Buscar por código, cliente o descripción" aria-label="Buscar incidencias" />
          </div>
          <div className="flex flex-wrap gap-2" role="tablist" aria-label="Filtrar por estado">
            {TABS.map((tab) => {
              const count = tab.value ? counts.get(tab.value) ?? 0 : indicators?.total
              const active = status === tab.value
              return (
                <button key={tab.value || 'all'} type="button" role="tab" aria-selected={active} onClick={() => { setStatus(tab.value); setPage(0) }}
                  className={cn('flex items-center gap-2 rounded-full px-4 py-2 text-sm font-medium ring-1 transition',
                    active ? 'bg-primary text-primary-foreground ring-transparent' : 'bg-card/60 text-muted-foreground ring-border hover:text-foreground')}>
                  {tab.label}
                  {count !== undefined && <span className={cn('rounded-full px-1.5 text-xs tabular-nums', active ? 'bg-white/25' : 'bg-muted')}>{count}</span>}
                </button>
              )
            })}
          </div>
        </div>

        {error && !data ? <p role="alert" className="text-destructive p-6 text-sm">{error}</p>
          : <IncidentTable items={data?.items ?? null} loading={loading} changed={changed} selected={selected} onSelect={setSelected} />}

        <div className="flex items-center justify-between border-t px-5 py-4 sm:px-6">
          <p className="text-muted-foreground text-sm">Página {page + 1}</p>
          <div className="flex gap-2">
            <Button variant="outline" size="sm" disabled={page === 0 || loading} onClick={() => setPage((value) => value - 1)}><ChevronLeftIcon /> Anterior</Button>
            <Button variant="outline" size="sm" disabled={!data?.hasNext || loading} onClick={() => setPage((value) => value + 1)}>Siguiente <ChevronRightIcon /></Button>
          </div>
        </div>
      </div>

      <IncidentSheet code={selected} onClose={() => setSelected(null)} />
    </>
  )
}
