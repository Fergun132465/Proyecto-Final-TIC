import { WrenchIcon } from 'lucide-react'
import { cn } from '@/lib/utils'

export function BrandMark({ className }: { className?: string }) {
  return (
    <span className={cn('bg-primary text-primary-foreground grid size-10 shrink-0 place-items-center rounded-xl', className)}>
      <WrenchIcon className="size-5" />
    </span>
  )
}

export function Brand({ className }: { className?: string }) {
  return (
    <div className={cn('flex items-center gap-3', className)}>
      <BrandMark />
      <div className="leading-tight">
        <p className="text-base font-semibold tracking-tight">InformaticRepair</p>
        <p className="text-muted-foreground text-xs">Panel técnico</p>
      </div>
    </div>
  )
}
