import { ArrowRightIcon } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { ActivityFeed } from '@/features/history/components/activity-feed'
import { useActivity } from '@/features/history/use-activity'
import { IncidentSheet } from '@/features/incidents/components/incident-sheet'
import { useIndicators } from '@/features/incidents/hooks/use-indicators'
import { PageHeader } from '@/shared/components/page-header'
import { CategoryChart } from './components/category-chart'
import { KpiCards } from './components/kpi-cards'
import { StatusDonut } from './components/status-donut'
import { StatusPipeline } from './components/status-pipeline'

function Panel({ title, action, className, children }: { title: string; action?: ReactNode; className?: string; children: ReactNode }) {
  return (
    <section className={`glass flex min-h-0 flex-col rounded-xl p-5 ${className ?? ''}`}>
      <header className="mb-4 flex items-center justify-between gap-3">
        <h2 className="font-semibold">{title}</h2>
        {action}
      </header>
      {children}
    </section>
  )
}

/** Pensado para verse completo en una pantalla de laptop: lo que crece (actividad) hace scroll por dentro. */
export function DashboardPage({ onOpenIncidents }: { onOpenIncidents: () => void }) {
  const { data: indicators, error } = useIndicators()
  const { items, fresh } = useActivity(15)
  const [selected, setSelected] = useState<string | null>(null)

  return (
    <>
      <PageHeader title="Dashboard" description="Estado de la atención técnica, en vivo." actions={
        <Button variant="outline" onClick={onOpenIncidents} className="h-10 gap-2 px-4 text-[15px]">Ver incidencias <ArrowRightIcon /></Button>
      } />
      {error && !indicators && <p role="alert" className="text-destructive text-sm">{error}</p>}

      <div className="grid gap-5 lg:grid-cols-[minmax(0,1fr)_23rem]">
        <div className="space-y-5">
          <KpiCards indicators={indicators} />
          <Panel title="Solicitudes por fase">
            {indicators ? <StatusPipeline indicators={indicators} /> : <Skeleton className="h-20 w-full" />}
          </Panel>
          <div className="grid gap-5 md:grid-cols-[15rem_minmax(0,1fr)]">
            <Panel title="Por estado">
              {indicators ? <StatusDonut indicators={indicators} /> : <Skeleton className="mx-auto size-40 rounded-full" />}
            </Panel>
            <Panel title="Categorías frecuentes">
              {indicators ? <CategoryChart indicators={indicators} /> : <Skeleton className="h-40 w-full" />}
            </Panel>
          </div>
        </div>

        <div className="relative min-h-[26rem] lg:min-h-0">
          <Panel title="Actividad reciente" className="inset-0 max-h-[34rem] lg:absolute lg:max-h-none">
            <div className="scroll-thin -mr-2 min-h-0 flex-1 overflow-y-auto pr-2">
              <ActivityFeed items={items} fresh={fresh} onSelect={setSelected} compact />
            </div>
          </Panel>
        </div>
      </div>

      <IncidentSheet code={selected} onClose={() => setSelected(null)} />
    </>
  )
}
