import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // The browser calls /api on the Vite server, which forwards it to Spring Boot.
    // This avoids CORS errors in development.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
