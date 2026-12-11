import type { ReactNode } from 'react'

export type View = 'resumen' | 'incidencias'

const paths = {
  tools: <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.8-3.8a6 6 0 0 1-7.9 7.9l-7 7a2.1 2.1 0 0 1-3-3l7-7a6 6 0 0 1 7.9-7.9z" />,
  summary: <><rect x="3" y="3" width="7" height="7" rx="1.5" /><rect x="14" y="3" width="7" height="7" rx="1.5" /><rect x="3" y="14" width="7" height="7" rx="1.5" /><rect x="14" y="14" width="7" height="7" rx="1.5" /></>,
  ticket: <><rect x="4" y="5" width="16" height="15" rx="2" /><path d="M8 5V3m8 2V3M8 10h8m-8 5h5" /></>,
  activity: <path d="M3 12h5l3-7 3 14 3-7h4" />,
  check: <><circle cx="12" cy="12" r="9" /><path d="m8 12 2.5 2.5L16 9" /></>,
  refresh: <><path d="M20 7v5h-5M4 17v-5h5" /><path d="M6 8a7 7 0 0 1 12-2l2 6M4 12l2 6a7 7 0 0 0 12-2" /></>,
  exit: <><path d="M10 4H5a1 1 0 0 0-1 1v14a1 1 0 0 0 1 1h5m-1-8h12m-4-4 4 4-4 4" /></>,
  arrow: <path d="M4 12h15m-6-6 6 6-6 6" />,
} satisfies Record<string, ReactNode>

export function Icon({ name }: { name: keyof typeof paths }) {
  return <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round">{paths[name]}</svg>
}

export function Brand() {
  return <div className="brand"><span className="brand-mark"><Icon name="tools" /></span><span>InformaticRepair</span></div>
}

const modules = [
  { view: 'resumen', label: 'Resumen', icon: 'summary' },
  { view: 'incidencias', label: 'Incidencias', icon: 'ticket' },
] as const

export function Sidebar({ view, email, onNavigate, onSignOut }: {
  view: View
  email: string
  onNavigate: (next: View) => void
  onSignOut: () => void
}) {
  return (
    <aside className="sidebar">
      <Brand />
      <nav aria-label="Módulos del panel" className="module-nav">
        {modules.map((item) => (
          <button key={item.view} type="button" aria-current={item.view === view ? 'page' : undefined}
            onClick={() => onNavigate(item.view)}>
            <Icon name={item.icon} />{item.label}
          </button>
        ))}
      </nav>
      <div className="sidebar-account">
        <div className="account-identity">
          <span className="avatar" aria-hidden="true">{email.slice(0, 1).toUpperCase()}</span>
          <span className="account-email" title={email}>{email}</span>
        </div>
        <button type="button" className="sign-out" onClick={onSignOut}><Icon name="exit" />Cerrar sesión</button>
      </div>
    </aside>
  )
}
