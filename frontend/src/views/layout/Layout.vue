<!-- 主布局页面 - 系统整体框架结构（侧边栏 + 顶部导航 + 内容区） -->
<template>
  <el-container class="layout-container">
    <!-- ========== 左侧边栏 ========== -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <!-- 系统Logo及标题 -->
      <div class="aside-logo" @click="$router.push('/')">
        <el-icon :size="28" class="logo-icon"><Crop /></el-icon>
        <span v-show="!isCollapse" class="logo-text">农产品管理系统</span>
      </div>

      <!-- 导航菜单 - 根据用户角色动态渲染 -->
      <el-scrollbar class="aside-menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#1a2e1a"
          text-color="rgba(255, 255, 255, 0.75)"
          active-text-color="#4CAF50"
          unique-opened
          @select="handleMenuSelect"
          class="aside-menu"
        >
          <template v-for="menu in visibleMenus" :key="menu.id">
            <!-- 有子菜单的目录项 -->
            <el-sub-menu
              v-if="menu.children && menu.children.length > 0"
              :index="menu.path || String(menu.id)"
            >
              <template #title>
                <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
                <span>{{ menu.menuName }}</span>
              </template>
              <!-- 子菜单项 -->
              <el-menu-item
                v-for="child in menu.children"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="getIcon(child.icon)" /></el-icon>
                <span>{{ child.menuName }}</span>
              </el-menu-item>
            </el-sub-menu>

            <!-- 无子菜单的页面项 -->
            <el-menu-item
              v-else
              :index="menu.path"
            >
              <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- ========== 右侧主区域 ========== -->
    <el-container class="layout-main-container">
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <!-- 侧边栏折叠切换按钮 -->
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>

          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/" class="header-breadcrumb">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item
              v-for="item in breadcrumbList"
              :key="item.path"
            >
              {{ item.meta?.title || item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 用户头像及下拉菜单 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar
                :size="32"
                :src="userAvatar"
                class="user-avatar"
              >
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userInfo.nickname || userInfo.username || '用户' }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-main class="layout-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Fold, Expand, Crop, ArrowDown, User, UserFilled, SwitchButton,
  HomeFilled, Goods, GoodsFilled, Menu as MenuIcon, Setting, List, DataAnalysis,
  Document, Grid, Box, ShoppingCart, Tickets, Tools, Files,
  PriceTag, TrendCharts, Warning, Bell, Search, Operation,
  Odometer, Avatar
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import { getUserMenus } from '@/api/system'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapse = ref(false)
// 动态菜单数据
const menuList = ref([])

// 当前用户信息（响应式）
const userInfo = computed(() => userStore.userInfo || {})

// 用户头像（动态更新）
const userAvatar = computed(() => {
  const avatar = userStore.userInfo?.avatar
  if (!avatar) return ''
  // 拼接后端服务地址前缀，让图片能正确显示
  return avatar.startsWith('http') ? avatar : 'http://localhost:8085' + avatar
})

// 过滤不可见菜单（visible=0的菜单不在侧边栏显示，如个人中心）
const visibleMenus = computed(() => {
  return menuList.value.filter(menu => menu.visible !== 0)
})

// 当前激活的菜单路径
const activeMenu = computed(() => route.path)

// 面包屑数据 - 根据当前路由匹配结果生成
const breadcrumbList = computed(() => {
  const matched = route.matched.filter(
    item => item.meta && item.meta.title && item.path !== '/'
  )
  return matched
})

/**
 * 图标名称映射 - 将后端存储的图标字符串映射到 Element Plus 图标组件
 * 如后端 icon 字段存储的是 "HomeFilled"，则映射到对应的组件
 */
const iconMap = {
  HomeFilled, Goods, GoodsFilled, Menu: MenuIcon, Setting, List, DataAnalysis,
  Document, Grid, Box, ShoppingCart, Tickets, Tools, Files,
  PriceTag, TrendCharts, Warning, Bell, Search, User, UserFilled, Operation,
  Odometer, Avatar, Crop
}

/**
 * 根据图标名称获取对应的 Element Plus 图标组件
 * 默认返回 Menu 图标
 */
const getIcon = (iconName) => {
  if (!iconName) return MenuIcon
  return iconMap[iconName] || MenuIcon
}

/**
 * 切换侧边栏折叠状态
 */
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleMenuSelect = (index) => {
  if (index && index !== route.path) {
    router.push(index)
  }
}

/**
 * 加载当前用户的菜单数据
 * 调用后端接口获取角色对应的菜单树
 */
const loadMenus = async () => {
  try {
    const res = await getUserMenus()
    if (res.code === 200) {
      menuList.value = res.data || []
    }
  } catch (err) {
    console.error('获取菜单失败:', err)
  }
}

/**
 * 下拉菜单命令处理
 */
const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    handleLogout()
  }
}

/**
 * 退出登录
 * 弹出确认对话框，确认后清除用户状态并跳转到登录页
 */
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }).catch(() => {})
}

// 页面初始化时加载菜单
onMounted(() => {
  loadMenus()
})
</script>

<style lang="scss" scoped>
/* 布局容器 - 撑满全屏 */
.layout-container {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

/* ========== 侧边栏样式 ========== */
.layout-aside {
  background: #1a2e1a;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
}

/* 侧边栏顶部Logo */
.aside-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 0 16px;
  cursor: pointer;
  background: #142414;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.logo-icon {
  color: #4CAF50;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  white-space: nowrap;
  letter-spacing: 1px;
}

/* 菜单滚动区域 */
.aside-menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

/* 导航菜单 */
.aside-menu {
  border-right: none;

  :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;

    &.is-active {
      background: rgba(76, 175, 80, 0.15) !important;
      border-right: 3px solid #4CAF50;
    }

    &:hover {
      background: rgba(255, 255, 255, 0.06) !important;
    }
  }

  :deep(.el-sub-menu__title) {
    height: 48px;
    line-height: 48px;

    &:hover {
      background: rgba(255, 255, 255, 0.06) !important;
    }
  }
}

/* ========== 顶部导航栏样式 ========== */
.layout-header {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 侧边栏折叠按钮 */
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #666;
  transition: color 0.2s;

  &:hover {
    color: #2E7D32;
  }
}

/* 面包屑 */
.header-breadcrumb {
  :deep(.el-breadcrumb__inner) {
    font-weight: 400;
  }
}

.header-right {
  display: flex;
  align-items: center;
}

/* 用户信息区域 */
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background-color 0.2s;

  &:hover {
    background: #f5f5f5;
  }
}

.user-avatar {
  background: #e8f5e9;
  color: #2E7D32;
}

.user-name {
  font-size: 14px;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  font-size: 12px;
  color: #999;
}

/* ========== 主内容区域 ========== */
.layout-content {
  background: #f0f2f5;
  padding: 16px;
  overflow-y: auto;
}

</style>
