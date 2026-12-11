import { SaveIcon } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { Button } from '@/components/ui/button'
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select'
import { Spinner } from '@/components/ui/spinner'
import { Textarea } from '@/components/ui/textarea'
import { toast } from '@/components/ui/toast'
import { STATUS } from '../constants'
import { updateIncident } from '../services/incidents.service'
import type { Incident, Status } from '../types'

const ITEMS = Object.entries(STATUS).map(([value, meta]) => ({ value, label: meta.label }))

/** Cambia el estado y/o agrega una observación interna. El cliente recibe el aviso por Telegram. */
export function UpdateForm({ incident, onSaved }: { incident: Incident; onSaved: () => void }) {
  const [status, setStatus] = useState<Status>(incident.status)
  const [note, setNote] = useState('')
  const [saving, setSaving] = useState(false)
  const [edited, setEdited] = useState(false)
  const current = edited ? status : incident.status
  const changed = current !== incident.status

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setSaving(true)
    try {
      await updateIncident(incident.trackingCode, changed ? current : undefined, note.trim())
      toast.add({ title: 'Cambios guardados', description: changed ? 'Se avisó al cliente por Telegram.' : 'Observación registrada.', type: 'success' })
      setNote('')
      setEdited(false)
      onSaved()
    } catch (cause) {
      toast.add({ title: 'No se pudo guardar', description: cause instanceof Error ? cause.message : undefined, type: 'error' })
    } finally {
      setSaving(false)
    }
  }

  return (
    <form onSubmit={submit} className="space-y-4 rounded-xl p-5 ring-1 ring-border">
      <div><h3 className="font-semibold">Actualizar atención</h3><p className="text-muted-foreground mt-1 text-sm">Si cambias el estado, el cliente recibe un aviso en Telegram.</p></div>
      <Select items={ITEMS} value={current} onValueChange={(value) => { setStatus(value as Status); setEdited(true) }}>
        <SelectTrigger className="h-11 w-full text-[15px]" aria-label="Estado de atención"><SelectValue /></SelectTrigger>
        <SelectContent>{ITEMS.map((item) => <SelectItem key={item.value} value={item.value}>{item.label}</SelectItem>)}</SelectContent>
      </Select>
      <Textarea value={note} onChange={(event) => setNote(event.target.value)} maxLength={4000} rows={4} className="text-[15px]"
        placeholder="Observación interna (el cliente no la ve)" aria-label="Observación interna" />
      <Button type="submit" disabled={saving || (!changed && !note.trim())} className="h-11 w-full text-[15px]">
        {saving ? <><Spinner /> Guardando…</> : <><SaveIcon /> {changed ? 'Guardar y avisar al cliente' : 'Guardar observación'}</>}
      </Button>
    </form>
  )
}
