import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => ({
  plugins: [react(), tailwindcss()],
  server: {
    proxy: {
      '/api': loadEnv(mode, '.').VITE_DEV_API_TARGET ?? 'http://localhost:8080',
    },
  },
}))
