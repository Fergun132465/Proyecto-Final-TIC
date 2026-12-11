export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? ''

type CsrfResponse = { headerName: string; token: string }
export type AuthenticatedUser = { email: string }

export async function getCsrfToken(): Promise<CsrfResponse> {
  const response = await fetch(`${API_BASE_URL}/api/v1/auth/csrf`, {
    credentials: 'include',
  })
  if (!response.ok) throw new Error('No se pudo iniciar una sesión segura. Inténtalo de nuevo.')
  return response.json() as Promise<CsrfResponse>
}

export async function getCurrentUser(): Promise<AuthenticatedUser | null> {
  const response = await fetch(`${API_BASE_URL}/api/v1/auth/me`, {
    credentials: 'include',
  })
  if (response.status === 401) return null
  if (!response.ok) throw new Error('No se pudo verificar la sesión.')
  return response.json() as Promise<AuthenticatedUser>
}

export async function signIn(email: string, password: string): Promise<AuthenticatedUser> {
  const csrf = await getCsrfToken()
  const response = await fetch(`${API_BASE_URL}/api/v1/auth/login`, {
    method: 'POST',
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      [csrf.headerName]: csrf.token,
    },
    body: JSON.stringify({ email, password }),
  })
  if (response.status === 401) throw new Error('Correo o contraseña incorrectos.')
  if (!response.ok) throw new Error('No se pudo iniciar sesión. Inténtalo de nuevo.')
  return response.json() as Promise<AuthenticatedUser>
}

export async function signOut(): Promise<void> {
  const csrf = await getCsrfToken()
  const response = await fetch(`${API_BASE_URL}/api/v1/auth/logout`, {
    method: 'POST',
    credentials: 'include',
    headers: { [csrf.headerName]: csrf.token },
  })
  if (!response.ok && response.status !== 401) throw new Error('No se pudo cerrar la sesión.')
}
