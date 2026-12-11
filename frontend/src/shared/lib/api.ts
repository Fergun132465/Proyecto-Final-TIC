import axios, { AxiosError, type InternalAxiosRequestConfig } from 'axios'

/** Dirección base del backend. Vacía = mismo origen (nginx o el proxy de Vite hacen de puente). */
export const API_ORIGIN: string = import.meta.env.VITE_API_BASE_URL ?? ''

/** Error con un mensaje listo para mostrar al usuario. */
export class ApiError extends Error {
  readonly status: number | null
  constructor(message: string, status: number | null) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

type CsrfToken = { headerName: string; token: string }

/** Cliente único de la aplicación: cookie de sesión, CSRF automático y errores normalizados. */
export const api = axios.create({
  baseURL: `${API_ORIGIN}/api/v1`,
  withCredentials: true,
  timeout: 20_000,
})

let csrf: Promise<CsrfToken> | null = null
const fetchCsrf = () => api.get<CsrfToken>('/auth/csrf').then((response) => response.data)

/** El token CSRF se pide una vez y se reutiliza; se descarta si el servidor lo rechaza. */
export function resetCsrf() {
  csrf = null
}

const isMutation = (config: InternalAxiosRequestConfig) => !['get', 'head', 'options'].includes((config.method ?? 'get').toLowerCase())

api.interceptors.request.use(async (config) => {
  if (isMutation(config)) {
    csrf ??= fetchCsrf()
    try {
      const { headerName, token } = await csrf
      config.headers.set(headerName, token)
    } catch (error) {
      resetCsrf()
      throw error
    }
  }
  return config
})

/** Se llama cuando el servidor responde 401 en una sesión ya iniciada. */
let onUnauthorized: (() => void) | null = null
export function setUnauthorizedHandler(handler: (() => void) | null) {
  onUnauthorized = handler
}

const PUBLIC_PATHS = ['/auth/login', '/auth/me', '/auth/csrf']

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<{ error?: string; detail?: string }>) => {
    const status = error.response?.status ?? null
    const path = error.config?.url ?? ''

    if (status === 403 && error.config && isMutation(error.config) && !(error.config as { _retried?: boolean })._retried) {
      resetCsrf()
      ;(error.config as { _retried?: boolean })._retried = true
      return api.request(error.config)
    }
    if (status === 401 && !PUBLIC_PATHS.some((publicPath) => path.startsWith(publicPath))) onUnauthorized?.()

    if (axios.isCancel(error)) throw error
    const message =
      status === null ? 'No se pudo conectar con el servidor.'
        : status === 400 ? error.response?.data?.error ?? 'Revisa los datos ingresados.'
          : status === 401 ? 'Tu sesión expiró. Inicia sesión de nuevo.'
            : status === 404 ? 'No se encontró el recurso solicitado.'
              : 'No se pudo completar la operación.'
    throw new ApiError(message, status)
  },
)

export const isAbort = (error: unknown) => axios.isCancel(error)
