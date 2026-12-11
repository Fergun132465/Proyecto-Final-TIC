/** Formatos de fecha y texto compartidos por todas las features (hora de Lima). */
const dateTime = new Intl.DateTimeFormat('es-PE', { dateStyle: 'medium', timeStyle: 'short', timeZone: 'America/Lima' })
export const formatDateTime = (value: string | number) => dateTime.format(new Date(value))

const relative = new Intl.RelativeTimeFormat('es', { numeric: 'auto' })
export function timeAgo(value: string | number, now = Date.now()) {
  const seconds = Math.round((new Date(value).getTime() - now) / 1000)
  const abs = Math.abs(seconds)
  if (abs < 45) return 'hace un momento'
  if (abs < 3600) return relative.format(Math.round(seconds / 60), 'minute')
  if (abs < 86_400) return relative.format(Math.round(seconds / 3600), 'hour')
  return relative.format(Math.round(seconds / 86_400), 'day')
}

export const humanize = (value: string) => value.replaceAll('_', ' ').toLocaleLowerCase('es')
