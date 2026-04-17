import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
  plugins: [react(), tailwindcss()],
  // 生产环境 base 对应 Spring Boot context-path /fs/
  base: '/fs/',
  resolve: {
    tsconfigPaths: true,
  },
  server: {
    port: 5173,
    host: true,
    open: true,
    proxy: {
      // 代理所有 /api 请求到 Spring Boot（含 context-path /fs）
      '/api': {
        target: 'http://localhost:8089/fs',
        changeOrigin: true,
      },
    },
  },
})
