// Crea las credenciales de n8n desde las variables de entorno del contenedor (.env) e importa y publica los flujos.
// Uso: docker compose --env-file .env -f infra/docker/docker-compose.yml exec n8n node /automation/setup.mjs
import { execFileSync } from 'node:child_process'
import { mkdtempSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'

const need = (name) => {
  const value = process.env[name]
  if (!value) {
    console.error(`Falta ${name} en el .env`)
    process.exit(1)
  }
  return value
}

const credentials = [
  { id: 'ir-telegram', name: 'Telegram · InformaticRepair', type: 'telegramApi', data: { accessToken: need('TELEGRAM_BOT_TOKEN') } },
  { id: 'ir-backend', name: 'Backend · InformaticRepair', type: 'httpHeaderAuth', data: { name: 'X-Automation-Key', value: need('AUTOMATION_API_KEY') } },
  { id: 'ir-deepseek', name: 'DeepSeek', type: 'deepSeekApi', data: { apiKey: need('DEEPSEEK_API_KEY'), url: process.env.DEEPSEEK_BASE_URL || 'https://api.deepseek.com' } },
]

const n8n = (...args) => execFileSync('n8n', args, { stdio: ['ignore', 'pipe', 'inherit'] }).toString()
const file = join(mkdtempSync(join(tmpdir(), 'ir-')), 'credentials.json')
writeFileSync(file, JSON.stringify(credentials))
n8n('import:credentials', `--input=${file}`)
console.log('Credenciales listas: Telegram, Backend y DeepSeek')

for (const [id, name] of [['irbottelegram0001', 'bot de Telegram'], ['irdiagnostico0001', 'diagnóstico']]) {
  n8n('import:workflow', `--input=/workflows/${id === 'irbottelegram0001' ? 'informaticrepair-bot-telegram' : 'informaticrepair-diagnostico'}.json`)
  n8n('publish:workflow', `--id=${id}`)
  console.log(`Flujo publicado: ${name}`)
}
console.log('Reinicia n8n para registrar el webhook: docker compose ... restart n8n')
