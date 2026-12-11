import { ArrowRightIcon, FilePlus2Icon, MessageSquareTextIcon, RefreshCwIcon } from 'lucide-react'
import { Empty, EmptyDescription, EmptyHeader, EmptyMedia, EmptyTitle } from '@/components/ui/empty'
import { Skeleton } from '@/components/ui/skeleton'
import { STATUS } from '@/features/incidents/constants'
import { StatusBadge } from '@/features/incidents/components/status-badge'
import { cn } from '@/lib/utils'
import { formatDateTime, timeAgo } from '@/shared/lib/format'
import type { Activity } from '../services/history.service'

type Props = {
  items: Activity[] | null
  fresh: ReadonlySet<number>
  onSelect: (code: string) => void
  compact?: boolean
}

function kind(entry: Activity) {
  if (entry.previousStatus === null) return { icon: FilePlus2Icon, tone: 'bg-sky-500/15 text-sky-600 dark:text-sky-300', title: 'Nueva solicitud' }
  if (entry.previousStatus === entry.newStatus) return { icon: MessageSquareTextIcon, tone: 'bg-blue-500/15 text-blue-600 dark:text-blue-300', title: 'Observación agregada' }
  return { icon: RefreshCwIcon, tone: 'bg-emerald-500/15 text-emerald-600 dark:text-emerald-300', title: 'Cambio de estado' }
}

export function ActivityFeed({ items, fresh, onSelect, compact = false }: Props) {
  if (items === null) return <div className="space-y-3">{Array.from({ length: compact ? 4 : 6 }, (_, i) => <Skeleton key={i} className="h-16 w-full" />)}</div>
  if (!items.length) {
    return (
      <Empty className="py-10">
        <EmptyHeader>
          <EmptyMedia variant="icon"><RefreshCwIcon /></EmptyMedia>
          <EmptyTitle>Sin movimientos todavía</EmptyTitle>
          <EmptyDescription>Cuando un cliente registre una solicitud aparecerá aquí al instante.</EmptyDescription>
        </EmptyHeader>
      </Empty>
    )
  }
  return (
    <ul className="space-y-3">
      {items.map((entry) => {
        const { icon: Icon, tone, title } = kind(entry)
        return (
          <li key={entry.id} className={cn(fresh.has(entry.id) && 'slide-in')}>
            <button type="button" onClick={() => onSelect(entry.trackingCode)}
              className={cn('hover:bg-accent/60 flex w-full items-start gap-4 rounded-xl p-4 text-left ring-1 ring-border transition', fresh.has(entry.id) && 'row-flash')}>
              <span className={cn('grid size-10 shrink-0 place-items-center rounded-lg', tone)}><Icon className="size-4" /></span>
              <span className="min-w-0 flex-1">
                <span className="flex flex-wrap items-center justify-between gap-x-3">
                  <span className="font-medium">{entry.customerFullName}<span className="text-muted-foreground font-normal"> · {entry.equipo}</span></span>
                  <time className="text-muted-foreground shrink-0 text-sm" title={formatDateTime(entry.createdAt)}>{timeAgo(entry.createdAt)}</time>
                </span>
                <span className="mt-2.5 flex flex-wrap items-center gap-2 text-sm">
                  <span className="text-muted-foreground">{title}</span>
                  {entry.previousStatus && entry.previousStatus !== entry.newStatus && (
                    <><StatusBadge status={entry.previousStatus} short className="opacity-70" /><ArrowRightIcon className="text-muted-foreground size-3" /></>
                  )}
                  <StatusBadge status={entry.newStatus} short />
                </span>
                {!compact && entry.observation && <span className="bg-muted/60 mt-3 block rounded-lg px-3.5 py-2.5 leading-relaxed">{entry.observation}</span>}
                {!compact && <span className="text-muted-foreground mt-3 block text-sm break-words">{entry.actor ?? 'Registro automático'} · <span className="font-mono">{entry.trackingCode.slice(0, 11)}…</span> · {STATUS[entry.newStatus].short}</span>}
              </span>
            </button>
          </li>
        )
      })}
    </ul>
  )
}
