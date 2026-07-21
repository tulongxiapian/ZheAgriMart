import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },
    server: {
      port: 5173,
      proxy: {
        '/dev-api': {
          target: env.VITE_PROXY_TARGET || 'http://localhost:8080',
          changeOrigin: true,
          rewrite: (url) => url.replace(/^\/dev-api/, '')
        },
        '/agri': {
          target: env.VITE_PROXY_TARGET || 'http://localhost:8080',
          changeOrigin: true
        },
        '/admin-bff-direct': {
          target: env.VITE_ADMIN_BFF_DIRECT || 'http://localhost:9310',
          changeOrigin: true,
          rewrite: (url) => url.replace(/^\/admin-bff-direct/, '')
        }
      }
    }
  }
})
