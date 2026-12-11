import { useCallback, useEffect, useState } from 'react'
import { setUnauthorizedHandler } from '@/shared/lib/api'
import { getCurrentUser, signIn, signOut, type AuthenticatedUser } from './services/auth.service'

/** Estado de la sesión: se verifica al abrir, y se cierra sola si el servidor responde 401. */
export function useSession() {
  const [user, setUser] = useState<AuthenticatedUser | null>(null)
  const [checking, setChecking] = useState(true)
  const [notice, setNotice] = useState('')

  useEffect(() => {
    getCurrentUser()
      .then(setUser)
      .catch(() => setNotice('No se pudo conectar con el servicio. Comprueba que el backend esté disponible.'))
      .finally(() => setChecking(false))
  }, [])

  useEffect(() => {
    setUnauthorizedHandler(() => { setUser(null); setNotice('La sesión expiró. Vuelve a iniciar sesión.') })
    return () => setUnauthorizedHandler(null)
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    setNotice('')
    setUser(await signIn(email, password))
  }, [])

  const logout = useCallback(async () => {
    await signOut()
    setNotice('')
    setUser(null)
  }, [])

  return { user, checking, notice, login, logout }
}
