import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
    },
  },
  server: {
    port: 33471,
    proxy: {
      '/api': {
        target: 'http://backend:13471',
        changeOrigin: true,
      },
    }
  }
})
