import { HistoryIcon, LayoutDashboardIcon, LogOutIcon, MenuIcon, TicketIcon } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Button } from '@/components/ui/button'
import { Sheet, SheetContent, SheetTitle } from '@/components/ui/sheet'
import { cn } from '@/lib/utils'
import { Brand } from '@/shared/components/brand'
import { ThemeToggle } from './theme'

export type View = 'dashboard' | 'incidencias' | 'historial'

export const VIEWS: { view: View; label: string; icon: typeof TicketIcon }[] = [
  { view: 'dashboard', label: 'Dashboard', icon: LayoutDashboardIcon },
  { view: 'incidencias', label: 'Incidencias', icon: TicketIcon },
  { view: 'historial', label: 'Historial', icon: HistoryIcon },
]

type Props = { view: View; email: string; onNavigate: (view: View) => void; onSignOut: () => void; children: ReactNode }

function Nav({ view, onNavigate }: Pick<Props, 'view' | 'onNavigate'>) {
  return (
    <nav aria-label="Módulos del panel" className="space-y-1.5">
      {VIEWS.map(({ view: item, label, icon: Icon }) => {
        const active = item === view
        return (
          <button key={item} type="button" aria-current={active ? 'page' : undefined} onClick={() => onNavigate(item)}
            className={cn('flex w-full items-center gap-3 rounded-lg px-3.5 py-3 text-[15px] font-medium transition',
              active ? 'bg-accent text-accent-foreground' : 'text-muted-foreground hover:bg-muted hover:text-foreground')}>
            <Icon className={cn('size-5', active && 'text-primary')} />{label}
          </button>
        )
      })}
    </nav>
  )
}

function Account({ email, onSignOut }: Pick<Props, 'email' | 'onSignOut'>) {
  return (
    <div className="space-y-3 border-t pt-4">
      <div className="flex items-center justify-between gap-2 px-1">
        <p className="text-muted-foreground min-w-0 truncate text-sm" title={email}>{email}</p>
        <ThemeToggle />
      </div>
      <Button type="button" variant="outline" className="h-10 w-full justify-start gap-3 px-3.5 text-[15px]" onClick={onSignOut}>
        <LogOutIcon /> Cerrar sesión
      </Button>
    </div>
  )
}

export function AppShell({ view, email, onNavigate, onSignOut, children }: Props) {
  const [menu, setMenu] = useState(false)
  const current = VIEWS.find((item) => item.view === view)
  const go = (next: View) => { onNavigate(next); setMenu(false) }

  return (
    <div className="bg-background min-h-dvh lg:grid lg:grid-cols-[16.5rem_minmax(0,1fr)]">
      <aside className="bg-sidebar sticky top-0 hidden h-dvh flex-col gap-9 border-r p-6 lg:flex">
        <Brand />
        <Nav view={view} onNavigate={onNavigate} />
        <div className="mt-auto"><Account email={email} onSignOut={onSignOut} /></div>
      </aside>

      <div className="min-w-0">
        <header className="bg-background sticky top-0 z-30 flex items-center gap-3 border-b px-4 py-3 lg:hidden">
          <Button variant="ghost" size="icon" aria-label="Abrir menú" onClick={() => setMenu(true)}><MenuIcon /></Button>
          <p className="font-medium">{current?.label}</p>
        </header>
        <main className="mx-auto max-w-[90rem] space-y-6 p-4 sm:p-8">{children}</main>
      </div>

      <Sheet open={menu} onOpenChange={setMenu}>
        <SheetContent side="left" className="w-72 gap-8 p-6">
          <SheetTitle className="sr-only">Menú</SheetTitle>
          <Brand />
          <Nav view={view} onNavigate={go} />
          <div className="mt-auto"><Account email={email} onSignOut={onSignOut} /></div>
        </SheetContent>
      </Sheet>
    </div>
  )
}
