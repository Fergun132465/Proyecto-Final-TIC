import { Badge } from '@/components/ui/badge'
import { cn } from '@/lib/utils'
import { PRIORITY, STATUS } from '../constants'
import type { Status } from '../types'

export function StatusBadge({ status, short = false, className }: { status: Status; short?: boolean; className?: string }) {
  const meta = STATUS[status]
  return (
    <Badge variant="outline" className={cn('gap-1.5 border-0 font-medium ring-1', meta.badge, className)}>
      <span className={cn('size-1.5 rounded-full', meta.dot)} />
      {short ? meta.short : meta.label}
    </Badge>
  )
}

export function PriorityBadge({ priority }: { priority: string | null }) {
  if (!priority) return <span className="text-muted-foreground text-xs">Sin clasificar</span>
  const meta = PRIORITY[priority]
  return <Badge variant="outline" className={cn('border-0 font-medium ring-1', meta?.badge)}>{meta?.label ?? priority}</Badge>
}
