import { BotIcon, TriangleAlertIcon } from 'lucide-react'
import { Spinner } from '@/components/ui/spinner'
import { humanize } from '@/shared/lib/format'
import { AI_STATE } from '../constants'
import type { Incident } from '../types'
import { PriorityBadge } from './status-badge'

/** Resultado del análisis preliminar con IA (lo genera el flujo de n8n). */
export function DiagnosisCard({ incident }: { incident: Incident }) {
  const waiting = incident.aiState === 'PENDIENTE' || incident.aiState === 'PROCESANDO'
  return (
    <section className="rounded-xl p-5 ring-1 ring-border">
      <header className="flex flex-wrap items-center justify-between gap-2">
        <h3 className="flex items-center gap-2 font-semibold"><BotIcon className="text-primary size-[18px]" /> Diagnóstico preliminar</h3>
        <span className="text-muted-foreground flex items-center gap-2 text-sm">{waiting && <Spinner className="size-3.5" />}{AI_STATE[incident.aiState]}</span>
      </header>

      {incident.aiState === 'COMPLETADA' && (
        <div className="mt-5 space-y-6">
          <div className="flex flex-wrap items-center gap-3">
            {incident.category && <span className="bg-muted rounded-full px-3 py-1 text-sm font-medium capitalize">{humanize(incident.category)}</span>}
            <PriorityBadge priority={incident.priority} />
            {incident.aiProcessingMs != null && <span className="text-muted-foreground text-sm">{(incident.aiProcessingMs / 1000).toFixed(1)} s</span>}
          </div>
          <List title="Causas posibles" items={incident.possibleCauses} />
          <List title="Qué verificar primero" items={incident.recommendations} />
          <p className="text-muted-foreground text-sm">Es una orientación: el técnico confirma el diagnóstico real.</p>
        </div>
      )}
      {incident.aiState === 'FALLIDA' && (
        <p className="mt-4 flex items-start gap-2 text-sm text-amber-700 dark:text-amber-300"><TriangleAlertIcon className="mt-0.5 size-4 shrink-0" /> No se pudo generar el análisis. Revisa el caso manualmente.</p>
      )}
      {waiting && <p className="text-muted-foreground mt-4 text-sm leading-relaxed">El asistente está analizando los síntomas. El resultado aparecerá aquí en unos segundos.</p>}
    </section>
  )
}

function List({ title, items }: { title: string; items: string[] }) {
  if (!items.length) return null
  return (
    <div>
      <p className="mb-3 text-sm font-medium">{title}</p>
      <ul className="space-y-3">
        {items.map((item) => (
          <li key={item} className="flex gap-3 leading-relaxed"><span className="bg-primary mt-2.5 size-1.5 shrink-0 rounded-full" />{item}</li>
        ))}
      </ul>
    </div>
  )
}
