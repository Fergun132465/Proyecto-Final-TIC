import { BellRingIcon, BotIcon, CheckIcon, EyeIcon, EyeOffIcon, LayoutDashboardIcon } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { Alert, AlertDescription } from '@/components/ui/alert'
import { Button } from '@/components/ui/button'
import { Field, FieldLabel } from '@/components/ui/field'
import { Input } from '@/components/ui/input'
import { Spinner } from '@/components/ui/spinner'
import { Brand } from '@/shared/components/brand'

const POINTS = [
  { icon: BotIcon, text: 'Los clientes registran sus equipos conversando con el bot de Telegram.' },
  { icon: LayoutDashboardIcon, text: 'Cada solicitud aparece en este panel al instante, ya clasificada por la IA.' },
  { icon: BellRingIcon, text: 'Al cambiar el estado, el cliente recibe el aviso en su chat.' },
]

type Props = { notice: string; onLogin: (email: string, password: string) => Promise<void> }

export function LoginPage({ notice, onLogin }: Props) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [visible, setVisible] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setBusy(true)
    try {
      await onLogin(email.trim(), password)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'No se pudo iniciar sesión.')
      setBusy(false)
    }
  }

  const message = error || notice
  return (
    <main className="bg-background grid min-h-dvh lg:grid-cols-[minmax(0,1fr)_minmax(0,1.1fr)]">
      <section className="bg-[oklch(0.3_0.045_165)] hidden flex-col justify-between p-14 text-white lg:flex xl:p-20">
        <div className="flex items-center gap-3 text-lg font-semibold tracking-tight">
          <span className="grid size-10 place-items-center rounded-xl bg-white/12"><CheckIcon className="size-5" /></span>
          InformaticRepair
        </div>
        <div className="max-w-md">
          <h2 className="text-4xl leading-[1.15] font-semibold tracking-tight">Atención técnica ordenada, de principio a fin.</h2>
          <ul className="mt-12 space-y-7">
            {POINTS.map(({ icon: Icon, text }) => (
              <li key={text} className="flex items-start gap-4">
                <span className="grid size-10 shrink-0 place-items-center rounded-lg bg-white/10"><Icon className="size-5" /></span>
                <p className="pt-1.5 leading-relaxed text-white/80">{text}</p>
              </li>
            ))}
          </ul>
        </div>
        <p className="text-sm text-white/55">Acceso exclusivo para el personal autorizado.</p>
      </section>

      <section className="flex items-center justify-center px-6 py-14 sm:px-12">
        <div className="w-full max-w-md">
          <Brand className="mb-12 lg:hidden" />
          <h1 className="text-3xl font-semibold tracking-tight">Iniciar sesión</h1>
          <p className="text-muted-foreground mt-3 text-[15px] leading-relaxed">Ingresa con tu cuenta del personal para gestionar las solicitudes.</p>

          <form onSubmit={submit} className="mt-10 space-y-6">
            <Field className="gap-2.5">
              <FieldLabel htmlFor="email" className="text-sm">Correo electrónico</FieldLabel>
              <Input id="email" type="email" autoComplete="username" required value={email} placeholder="nombre@empresa.com"
                onChange={(event) => setEmail(event.target.value)} className="h-12 px-4 text-base" />
            </Field>
            <Field className="gap-2.5">
              <FieldLabel htmlFor="password" className="text-sm">Contraseña</FieldLabel>
              <div className="relative">
                <Input id="password" type={visible ? 'text' : 'password'} autoComplete="current-password" required value={password}
                  onChange={(event) => setPassword(event.target.value)} className="h-12 pr-12 pl-4 text-base" />
                <button type="button" onClick={() => setVisible((value) => !value)} aria-label={visible ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                  className="text-muted-foreground hover:text-foreground absolute top-1/2 right-2 grid size-9 -translate-y-1/2 place-items-center rounded-md">
                  {visible ? <EyeOffIcon className="size-[18px]" /> : <EyeIcon className="size-[18px]" />}
                </button>
              </div>
            </Field>

            {message && <Alert variant="destructive" role="alert" className="py-3"><AlertDescription>{message}</AlertDescription></Alert>}

            <Button type="submit" disabled={busy} className="h-12 w-full text-base font-medium">
              {busy ? <><Spinner /> Ingresando…</> : 'Ingresar'}
            </Button>
          </form>
        </div>
      </section>
    </main>
  )
}
