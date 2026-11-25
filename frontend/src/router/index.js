import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import { useUserStore } from '@/store'
import { getUserMenus } from '@/api/system'

/**
 * 静态路由配置
 * 不需要权限即可访问的路由
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 动态路由模块映射
 * 后端返回的菜单 component 字段与前端组件路径的映射关系
 */
const moduleMap = import.meta.glob('/src/views/**/*.vue')

/**
 * 将后端返回的菜单数据转换为 Vue Router 路由配置
 * @param {Array} menus - 后端菜单数据
 * @returns {Array} 路由配置数组
 */
function generateRoutes(menus) {
  const routeList = []
  menus.forEach((menu) => {
    if (menu.component && menu.path) {
      const componentPath = `/src/views/${menu.component}.vue`
      const route = {
        path: menu.path.startsWith('/') ? menu.path.substring(1) : menu.path,
        name: menu.menuName || menu.path,
        component: moduleMap[componentPath],
        meta: { title: menu.menuName, icon: menu.icon }
      }
      routeList.push(route)
    }
    // 递归处理子菜单
    if (menu.children && menu.children.length > 0) {
      routeList.push(...generateRoutes(menu.children))
    }
  })
  return routeList
}

// 标记是否已加载动态路由（避免重复加载）
let dynamicRoutesLoaded = false

/**
 * 全局路由守卫
 * 1. 控制页面访问权限
 * 2. 首次登录后加载用户信息和动态路由
 * 3. 设置页面标题
 */
router.beforeEach(async (to, from, next) => {
  NProgress.start()

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 农产品管理系统` : '农产品管理系统'

  const token = localStorage.getItem('token')

  // 访问登录/注册页时，已登录则跳转首页
  if (to.path === '/login' || to.path === '/register') {
    if (token) {
      next({ path: '/' })
    } else {
      next()
    }
    return
  }

  // 未登录时跳转到登录页
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  // 已登录且未加载动态路由时，加载用户菜单并生成路由
  if (!dynamicRoutesLoaded) {
    try {
      const userStore = useUserStore()
      // 获取用户信息
      await userStore.getUserInfo()
      // 获取用户菜单权限
      const menuRes = await getUserMenus()
      const menus = menuRes.data || []
      // 生成动态路由并添加到路由实例
      const dynamicRoutes = generateRoutes(menus)
      dynamicRoutes.forEach((route) => {
        router.addRoute('Layout', route)
      })
      dynamicRoutesLoaded = true
      // 重新导航到目标页面（确保动态路由已注册）
      next({ ...to, replace: true })
    } catch (error) {
      console.error('加载动态路由失败：', error)
      // Token 可能已过期，清除登录状态
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      dynamicRoutesLoaded = false
      next({ path: '/login' })
    }
    return
  }

  next()
})

// 路由跳转完成后关闭进度条
router.afterEach(() => {
  NProgress.done()
})

/**
 * 重置动态路由加载状态
 * 在用户登出时调用，确保下次登录重新加载菜单
 */
export function resetRouter() {
  dynamicRoutesLoaded = false
}

export default router
