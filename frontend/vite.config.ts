import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

const proxy = {
  '/api': 'http://localhost:47080',
  '/uploads': 'http://localhost:47080',
}

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: { port: 47173, strictPort: true, proxy },
  preview: { port: 47174, strictPort: true, proxy },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    css: false,
    restoreMocks: true,
    testTimeout: 15000,
  },
})
