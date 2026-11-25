import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 导入全局自定义样式
import '@/assets/styles.scss'

// 导入时间格式化工具插件
import { timePlugin } from '@/utils/time'

// 配置 NProgress 进度条
NProgress.configure({ showSpinner: false })

// 创建 Vue 应用实例
const app = createApp(App)

// 注册所有 Element Plus 图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 使用插件
app.use(createPinia())   // 状态管理
app.use(router)          // 路由
app.use(ElementPlus)     // UI 组件库
app.use(timePlugin)      // 时间格式化工具

// 挂载应用到 #app
app.mount('#app')
