import Dashboard from './Dashboard'
import { Brand } from './Workspace'
import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { getCurrentUser, signIn, signOut, type AuthenticatedUser } from './services/auth'

export default function App() {
  const [user, setUser] = useState<AuthenticatedUser | null>(null)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const onExpired = useCallback(() => { setUser(null); setError('La sesión expiró. Vuelve a iniciar sesión.') }, [])

  useEffect(() => {
    getCurrentUser()
      .then(setUser)
      .catch(() => setError('No se pudo conectar con el servicio. Comprueba que el backend esté disponible.'))
      .finally(() => setLoading(false))
  }, [])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      setUser(await signIn(email, password))
      setPassword('')
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'No se pudo iniciar sesión.')
    } finally {
      setSubmitting(false)
    }
  }

  async function handleSignOut() {
    setError('')
    try {
      await signOut()
      setUser(null)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'No se pudo cerrar la sesión.')
    }
  }

  if (loading) {
    return <main className="login-page" role="status">Cargando…</main>
  }

  if (user) {
    return <Dashboard email={user.email} signOut={handleSignOut} expired={onExpired} authError={error} />
  }

  return (
    <main className="login-page">
      <section className="surface login-card" aria-labelledby="login-title">
        <Brand />
        <div className="login-heading">
          <h1 id="login-title">Iniciar sesión</h1>
          <p>Accede al panel de gestión de incidencias técnicas.</p>
        </div>
        <form onSubmit={handleSubmit} className="login-form">
          <label htmlFor="email">Correo electrónico
            <input id="email" name="email" type="email" autoComplete="username" required value={email}
              onChange={(event) => setEmail(event.target.value)} className="field" placeholder="nombre@empresa.com" />
          </label>
          <label htmlFor="password">Contraseña
            <input id="password" name="password" type="password" autoComplete="current-password" required value={password}
              onChange={(event) => setPassword(event.target.value)} className="field" />
          </label>
          {error && <p role="alert" className="alert">{error}</p>}
          <button type="submit" disabled={submitting} className="button button-primary">
            {submitting ? 'Ingresando…' : 'Ingresar'}
          </button>
        </form>
      </section>
    </main>
  )
}
