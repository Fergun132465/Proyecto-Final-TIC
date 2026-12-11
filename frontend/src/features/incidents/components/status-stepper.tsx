import { CheckIcon, XIcon } from 'lucide-react'
import { cn } from '@/lib/utils'
import { FLOW, STATUS } from '../constants'
import type { Status } from '../types'

/** Fases de la solicitud: cuáles pasaron, en cuál está y cuál sigue. */
export function StatusStepper({ status }: { status: Status }) {
  if (status === 'CANCELADA') {
    return (
      <div className="flex items-center gap-3 rounded-xl bg-rose-500/10 p-4 text-sm text-rose-700 ring-1 ring-rose-500/25 dark:text-rose-300">
        <XIcon className="size-4 shrink-0" /> Esta solicitud fue cancelada.
      </div>
    )
  }
  const current = FLOW.indexOf(status)
  const next = FLOW[current + 1]
  return (
    <div>
      <ol className="grid grid-cols-7" aria-label="Fases de la solicitud">
        {FLOW.map((step, index) => {
          const done = index < current
          const active = index === current
          return (
            <li key={step} aria-current={active ? 'step' : undefined} className="flex flex-col items-center gap-2.5 text-center">
              <div className="flex w-full items-center">
                <span className={cn('h-0.5 flex-1', index === 0 ? 'opacity-0' : index <= current ? 'bg-primary' : 'bg-border')} />
                <span className={cn('grid size-8 shrink-0 place-items-center rounded-full text-sm font-semibold ring-2',
                  done && 'bg-primary text-primary-foreground ring-primary',
                  active && 'bg-card text-primary ring-primary',
                  !done && !active && 'bg-card text-muted-foreground ring-border')}>
                  {done ? <CheckIcon className="size-4" /> : index + 1}
                </span>
                <span className={cn('h-0.5 flex-1', index === FLOW.length - 1 ? 'opacity-0' : index < current ? 'bg-primary' : 'bg-border')} />
              </div>
              <span className={cn('px-0.5 text-xs leading-tight break-words', active ? 'text-foreground font-semibold' : 'text-muted-foreground')}>{STATUS[step].short}</span>
            </li>
          )
        })}
      </ol>
      <p className="bg-muted/60 mt-5 rounded-lg px-4 py-3 text-sm">
        {next ? <>Ahora: <strong>{STATUS[status].label}</strong>. Siguiente fase: <strong>{STATUS[next].label}</strong>.</> : <>Proceso completado: <strong>{STATUS[status].label}</strong>.</>}
      </p>
    </div>
  )
}
