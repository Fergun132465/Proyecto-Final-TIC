import { STATUS, FLOW } from '@/features/incidents/constants'
import type { Indicators } from '@/features/incidents/types'

/** Una fila con las 7 etapas y cuántas solicitudes hay en cada una. */
export function StatusPipeline({ indicators }: { indicators: Indicators }) {
  const counts = new Map(indicators.byStatus.map((item) => [item.label, item.count]))
  return (
    <ul className="grid grid-cols-2 gap-3 sm:grid-cols-4 xl:grid-cols-7">
      {FLOW.map((stage) => {
        const value = counts.get(stage) ?? 0
        return (
          <li key={stage} className="bg-muted/50 relative overflow-hidden rounded-lg px-3.5 py-3">
            <span className="absolute inset-x-0 top-0 h-1" style={{ background: STATUS[stage].bar, opacity: value ? 1 : 0.3 }} />
            <p className="text-2xl font-semibold tabular-nums">{value}</p>
            <p className="text-muted-foreground mt-0.5 text-sm leading-tight">{STATUS[stage].short}</p>
          </li>
        )
      })}
    </ul>
  )
}
