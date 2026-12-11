import { BotIcon, InboxIcon, LoaderCircleIcon } from 'lucide-react'
import { Empty, EmptyDescription, EmptyHeader, EmptyMedia, EmptyTitle } from '@/components/ui/empty'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { cn } from '@/lib/utils'
import { formatDateTime, timeAgo } from '@/shared/lib/format'
import { AI_STATE, deviceName } from '../constants'
import type { Incident } from '../types'
import { PriorityBadge, StatusBadge } from './status-badge'

type Props = {
  items: Incident[] | null
  loading: boolean
  changed: ReadonlySet<string>
  selected: string | null
  onSelect: (code: string) => void
}

export function IncidentTable({ items, loading, changed, selected, onSelect }: Props) {
  if (items === null) return <div className="space-y-3 p-6">{Array.from({ length: 6 }, (_, i) => <Skeleton key={i} className="h-12 w-full" />)}</div>
  if (!items.length) {
    return (
      <Empty className="py-16">
        <EmptyHeader>
          <EmptyMedia variant="icon"><InboxIcon /></EmptyMedia>
          <EmptyTitle>No hay incidencias</EmptyTitle>
          <EmptyDescription>Cambia los filtros o espera nuevas solicitudes del bot de Telegram.</EmptyDescription>
        </EmptyHeader>
      </Empty>
    )
  }
  return (
    <Table className={cn('transition-opacity', loading && 'opacity-60')}>
      <TableHeader>
        <TableRow className="hover:bg-transparent">
          <TableHead className="h-12 pl-6">Solicitud</TableHead>
          <TableHead>Estado</TableHead>
          <TableHead className="hidden md:table-cell">Equipo</TableHead>
          <TableHead className="hidden lg:table-cell">Prioridad</TableHead>
          <TableHead className="hidden xl:table-cell">IA</TableHead>
          <TableHead className="pr-6 text-right">Actualizada</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {items.map((item) => (
          <TableRow key={item.trackingCode} tabIndex={0} aria-selected={selected === item.trackingCode} onClick={() => onSelect(item.trackingCode)}
            onKeyDown={(event) => { if (event.key === 'Enter' || event.key === ' ') { event.preventDefault(); onSelect(item.trackingCode) } }}
            className={cn('cursor-pointer', selected === item.trackingCode && 'bg-accent/60', changed.has(item.trackingCode) && 'row-flash')}>
            <TableCell className="py-4 pl-6">
              <p className="font-medium">{item.customerFullName}</p>
              <p className="text-muted-foreground mt-0.5 font-mono text-xs">{item.trackingCode.slice(0, 11)}…{item.trackingCode.slice(-4)}</p>
            </TableCell>
            <TableCell className="py-4"><StatusBadge status={item.status} short /></TableCell>
            <TableCell className="text-muted-foreground hidden max-w-64 py-4 md:table-cell">{deviceName(item)}</TableCell>
            <TableCell className="hidden py-4 lg:table-cell"><PriorityBadge priority={item.priority} /></TableCell>
            <TableCell className="hidden py-4 xl:table-cell">
              <span className="text-muted-foreground inline-flex items-center gap-1.5 text-xs" title={AI_STATE[item.aiState]}>
                {item.aiState === 'PENDIENTE' || item.aiState === 'PROCESANDO' ? <LoaderCircleIcon className="size-3.5 animate-spin" /> : <BotIcon className={cn('size-3.5', item.aiState === 'COMPLETADA' && 'text-emerald-500')} />}
                {item.aiState === 'COMPLETADA' ? 'Listo' : item.aiState === 'FALLIDA' ? 'Falló' : 'En cola'}
              </span>
            </TableCell>
            <TableCell className="text-muted-foreground py-4 pr-6 text-right text-sm" title={formatDateTime(item.updatedAt)}>{timeAgo(item.updatedAt)}</TableCell>
          </TableRow>
        ))}
      </TableBody>
    </Table>
  )
}
