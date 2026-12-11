import { api, ApiError } from '@/shared/lib/api'

export type AuthenticatedUser = { email: string; name?: string }

export async function getCurrentUser(): Promise<AuthenticatedUser | null> {
  try {
    return (await api.get<AuthenticatedUser>('/auth/me')).data
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export async function signIn(email: string, password: string): Promise<AuthenticatedUser> {
  try {
    return (await api.post<AuthenticatedUser>('/auth/login', { email, password })).data
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) throw new ApiError('Correo o contraseña incorrectos.', 401)
    throw error
  }
}

export async function signOut(): Promise<void> {
  try {
    await api.post('/auth/logout')
  } catch (error) {
    if (!(error instanceof ApiError && error.status === 401)) throw error
  }
}
