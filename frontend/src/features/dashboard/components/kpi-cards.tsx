import { CheckCheckIcon, PackageOpenIcon, TicketIcon, WrenchIcon } from 'lucide-react'
import { Skeleton } from '@/components/ui/skeleton'
import { AnimatedNumber } from '@/shared/components/animated-number'
import { cn } from '@/lib/utils'
import type { Indicators } from '@/features/incidents/types'

const count = (indicators: Indicators, ...labels: string[]) =>
  indicators.byStatus.filter((item) => labels.includes(item.label)).reduce((sum, item) => sum + item.count, 0)

export function KpiCards({ indicators }: { indicators: Indicators | null }) {
  const cards = indicators && [
    { label: 'Total', value: indicators.total, icon: TicketIcon, tone: 'bg-emerald-500/12 text-emerald-700 dark:text-emerald-300' },
    { label: 'Esperando equipo', value: count(indicators, 'REGISTRADA'), icon: PackageOpenIcon, tone: 'bg-cyan-500/12 text-cyan-700 dark:text-cyan-300' },
    { label: 'En atención', value: count(indicators, 'RECIBIDA', 'PENDIENTE_EVALUACION_TECNICA', 'EN_DIAGNOSTICO', 'EN_REPARACION'), icon: WrenchIcon, tone: 'bg-amber-500/12 text-amber-700 dark:text-amber-300' },
    { label: 'Resueltas', value: count(indicators, 'LISTA_PARA_ENTREGA', 'ENTREGADA'), icon: CheckCheckIcon, tone: 'bg-teal-500/12 text-teal-700 dark:text-teal-300' },
  ]
  return (
    <section aria-label="Indicadores" className="grid grid-cols-2 gap-4 xl:grid-cols-4">
      {cards ? cards.map(({ label, value, icon: Icon, tone }) => (
        <article key={label} className="glass flex items-center gap-4 rounded-xl p-4">
          <span className={cn('grid size-11 shrink-0 place-items-center rounded-lg', tone)}><Icon className="size-5" /></span>
          <div>
            <p className="text-3xl leading-none font-semibold tabular-nums"><AnimatedNumber value={value} /></p>
            <p className="text-muted-foreground mt-1.5 text-sm">{label}</p>
          </div>
        </article>
      )) : Array.from({ length: 4 }, (_, i) => <Skeleton key={i} className="h-[4.75rem] rounded-xl" />)}
    </section>
  )
}
