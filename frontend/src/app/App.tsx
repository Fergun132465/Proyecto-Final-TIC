import { useEffect, useState } from 'react'
import { LoginPage } from '@/features/auth/components/login-page'
import { useSession } from '@/features/auth/use-session'
import { DashboardPage } from '@/features/dashboard/dashboard-page'
import { HistoryPage } from '@/features/history/history-page'
import { IncidentsPage } from '@/features/incidents/incidents-page'
import { LiveProvider } from '@/features/realtime/live-provider'
import { Spinner } from '@/components/ui/spinner'
import { AppShell, VIEWS, type View } from './layout/app-shell'

const fromHash = (): View => {
  const hash = location.hash.replace('#/', '')
  return VIEWS.some((item) => item.view === hash) ? (hash as View) : 'dashboard'
}

export default function App() {
  const { user, checking, notice, login, logout } = useSession()
  const [view, setView] = useState<View>(fromHash)

  useEffect(() => {
    const onHash = () => setView(fromHash())
    window.addEventListener('hashchange', onHash)
    return () => window.removeEventListener('hashchange', onHash)
  }, [])
  const navigate = (next: View) => { location.hash = `#/${next}` }

  if (checking) {
    return <main className="bg-aurora grid min-h-dvh place-items-center" role="status"><Spinner className="text-primary size-8" /></main>
  }
  if (!user) return <LoginPage notice={notice} onLogin={login} />

  return (
    <LiveProvider>
      <AppShell view={view} email={user.email} onNavigate={navigate} onSignOut={() => void logout()}>
        {view === 'dashboard' && <DashboardPage onOpenIncidents={() => navigate('incidencias')} />}
        {view === 'incidencias' && <IncidentsPage />}
        {view === 'historial' && <HistoryPage />}
      </AppShell>
    </LiveProvider>
  )
}
