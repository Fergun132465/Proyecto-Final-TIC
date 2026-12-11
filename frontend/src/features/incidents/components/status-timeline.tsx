import { cn } from '@/lib/utils'
import { formatDateTime, timeAgo } from '@/shared/lib/format'
import { STATUS } from '../constants'
import type { HistoryEntry } from '../types'

/** Historial de una incidencia: línea vertical con cada cambio de estado y su observación. */
export function StatusTimeline({ history }: { history: HistoryEntry[] }) {
  if (!history.length) return <p className="text-muted-foreground text-sm">Aún no hay movimientos.</p>
  return (
    <ol className="relative space-y-7 border-l-2 border-border pl-7">
      {history.map((entry, index) => {
        const meta = STATUS[entry.newStatus]
        return (
          <li key={`${entry.createdAt}-${index}`} className="slide-in relative" style={{ animationDelay: `${Math.min(index, 6) * 60}ms` }}>
            <span className={cn('absolute -left-[2.3rem] top-0.5 grid size-4 place-items-center rounded-full ring-4 ring-background', meta.dot)}>
              {index === 0 && <span className={cn('live-ring absolute inset-0 rounded-full', meta.dot)} />}
            </span>
            <div className="flex flex-wrap items-baseline justify-between gap-x-3">
              <p className="font-medium">
                {entry.previousStatus && entry.previousStatus !== entry.newStatus ? (
                  <>{STATUS[entry.previousStatus].short} <span className="text-muted-foreground">→</span> {meta.short}</>
                ) : meta.label}
              </p>
              <time className="text-muted-foreground text-sm" title={formatDateTime(entry.createdAt)}>{timeAgo(entry.createdAt)}</time>
            </div>
            {entry.observation && <p className="bg-muted/60 mt-2.5 rounded-lg px-3.5 py-2.5 leading-relaxed">{entry.observation}</p>}
            <p className="text-muted-foreground mt-2 text-sm break-words">{entry.actor ?? 'Sistema'} · {formatDateTime(entry.createdAt)}</p>
          </li>
        )
      })}
    </ol>
  )
}
