import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Vite 配置文件
export default defineConfig({
  // 插件配置
  plugins: [vue()],

  // 开发服务器配置
  server: {
    port: 5179, // 开发服务器端口
    open: true, // 启动时自动打开浏览器
    proxy: {
      // 代理 /api 请求到后端服务
      '/api': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      // 代理 /upload 请求到后端服务（文件上传）
      '/upload': {
        target: 'http://localhost:8085',
        changeOrigin: true
      }
    }
  },

  // 路径别名配置
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  }
})
