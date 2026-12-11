import { CalendarClockIcon, CpuIcon, PhoneIcon, UserRoundIcon } from 'lucide-react'
import type { ReactNode } from 'react'
import { Sheet, SheetContent, SheetDescription, SheetHeader, SheetTitle } from '@/components/ui/sheet'
import { Skeleton } from '@/components/ui/skeleton'
import { CopyButton } from '@/shared/components/copy-button'
import { formatDateTime, timeAgo } from '@/shared/lib/format'
import { deviceName } from '../constants'
import { useIncidentDetail } from '../hooks/use-incident-detail'
import { DiagnosisCard } from './diagnosis-card'
import { StatusBadge } from './status-badge'
import { StatusStepper } from './status-stepper'
import { StatusTimeline } from './status-timeline'
import { UpdateForm } from './update-form'

type Props = { code: string | null; onClose: () => void }

/** Ficha completa de una incidencia: avance, cliente, equipo, diagnóstico, edición e historial. */
export function IncidentSheet({ code, onClose }: Props) {
  const { detail, error, reload } = useIncidentDetail(code)
  const incident = detail?.incident

  return (
    <Sheet open={code !== null} onOpenChange={(open) => { if (!open) onClose() }}>
      <SheetContent side="right" className="w-full max-w-full gap-0 overflow-hidden p-0 data-[side=right]:sm:max-w-[34rem]">
        <SheetHeader className="space-y-3 border-b p-6 pr-14">
          <SheetDescription>Solicitud de reparación</SheetDescription>
          <SheetTitle className="flex items-center gap-1 font-mono text-[15px] font-semibold break-all">
            {code}
            {code && <CopyButton value={code} label="Copiar código" />}
          </SheetTitle>
          {incident && (
            <div className="flex flex-wrap items-center gap-x-3 gap-y-2">
              <StatusBadge status={incident.status} />
              <span className="text-muted-foreground text-sm">Actualizada {timeAgo(incident.updatedAt)}</span>
            </div>
          )}
        </SheetHeader>

        <div className="scroll-thin min-h-0 flex-1 overflow-y-auto overflow-x-hidden">
          <div className="space-y-9 p-6">
            {error && !detail && <p role="alert" className="text-destructive text-sm">{error}</p>}
            {!incident && !error && <Loading />}
            {incident && (
              <>
                <StatusStepper status={incident.status} />

                <section aria-label="Datos de la solicitud" className="grid gap-x-8 gap-y-6 sm:grid-cols-2">
                  <Info icon={<UserRoundIcon />} label="Cliente" value={incident.customerFullName} />
                  <Info icon={<PhoneIcon />} label="Teléfono" value={<a className="hover:underline" href={`tel:${incident.phone}`}>{incident.phone}</a>} />
                  <Info icon={<CpuIcon />} label="Equipo" value={deviceName(incident)} />
                  <Info icon={<CalendarClockIcon />} label="Registrada" value={formatDateTime(incident.createdAt)} />
                </section>

                <section>
                  <h3 className="mb-3 font-semibold">Problema que describe el cliente</h3>
                  <p className="bg-muted/60 rounded-xl p-4 leading-relaxed whitespace-pre-wrap">{incident.description}</p>
                </section>

                <DiagnosisCard incident={incident} />
                <UpdateForm key={`${incident.trackingCode}-${incident.status}`} incident={incident} onSaved={reload} />

                <section>
                  <h3 className="mb-5 font-semibold">Historial</h3>
                  <StatusTimeline history={detail.history} />
                </section>
              </>
            )}
          </div>
        </div>
      </SheetContent>
    </Sheet>
  )
}

function Info({ icon, label, value }: { icon: ReactNode; label: string; value: ReactNode }) {
  return (
    <div className="flex min-w-0 items-start gap-3">
      <span className="bg-accent text-accent-foreground mt-0.5 grid size-9 shrink-0 place-items-center rounded-lg [&_svg]:size-[18px]">{icon}</span>
      <div className="min-w-0">
        <p className="text-muted-foreground text-sm">{label}</p>
        <p className="mt-0.5 font-medium leading-snug break-words">{value}</p>
      </div>
    </div>
  )
}

function Loading() {
  return <div className="space-y-6"><Skeleton className="h-20 w-full" /><Skeleton className="h-32 w-full" /><Skeleton className="h-40 w-full" /></div>
}
