<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="sidebar-header">
        <img src="/vite.svg" alt="logo" class="logo" />
        <span v-show="!isCollapse" class="title">询价系统</span>
      </div>

      <el-scrollbar class="sidebar-menu">
        <el-menu
          :default-active="activeMenu"
          router
          :collapse="isCollapse"
          :collapse-transition="false"
          background-color="#ffffff"
          text-color="#5c6b82"
          active-text-color="#2563eb"
        >
          <sidebar-item
            v-for="menu in menuTree"
            :key="menu.id"
            :menu="menu"
            :is-top-level="true"
          />
        </el-menu>
      </el-scrollbar>

      <div class="sidebar-collapse" @click="toggleCollapse">
        <el-icon :size="18">
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
      </div>
    </el-aside>

    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <breadcrumb />
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                {{ userStore.userInfo?.realName?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, provide } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Fold, Expand } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import type { MenuVO } from '@/types'
import SidebarItem from './components/SidebarItem.vue'
import Breadcrumb from './components/Breadcrumb.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 递归在菜单树中查找指定路径的菜单
function findMenuInTree(menus: MenuVO[], targetPath: string): MenuVO | null {
  for (const menu of menus) {
    if (menu.path === targetPath) {
      return menu
    }
    if (menu.children && menu.children.length > 0) {
      const found = findMenuInTree(menu.children, targetPath)
      if (found) return found
    }
  }
  return null
}

// 计算当前应该高亮的菜单路径
const activeMenu = computed(() => {
  const path = route.path

  // 1. 先在整棵菜单树中精确匹配当前路径
  const exactMatch = findMenuInTree(menuTree.value, path)
  if (exactMatch) {
    return exactMatch.path || String(exactMatch.id)
  }

  // 2. 精确匹配不到，向上逐级查找父级路径
  // 例如：/inquiry/sheet/detail/1 -> /inquiry/sheet
  const parts = path.split('/').filter(Boolean)
  for (let i = parts.length - 1; i >= 1; i--) {
    const parentPath = '/' + parts.slice(0, i).join('/')
    const parentMatch = findMenuInTree(menuTree.value, parentPath)
    if (parentMatch) {
      return parentMatch.path || String(parentMatch.id)
    }
  }

  return path
})

// 从 Pinia store 获取菜单树
const menuTree = computed(() => userStore.menus)

// 侧边栏折叠状态
const isCollapse = ref(localStorage.getItem('sidebarCollapse') === 'true')

// 提供给子组件使用
provide('isCollapse', isCollapse)

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
  localStorage.setItem('sidebarCollapse', String(isCollapse.value))
}

function handleCommand(command: string) {
  if (command === 'logout') {
    ElMessageBox.confirm('确认退出登录？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(() => {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    })
  } else if (command === 'profile') {
    ElMessage.info('个人中心功能开发中')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #ffffff;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e4e7ed;
  transition: width 0.3s ease;

  .sidebar-header {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 16px;
    border-bottom: 1px solid #f0f0f0;

    .logo {
      width: 32px;
      height: 32px;
      margin-right: 12px;
      flex-shrink: 0;
    }

    .title {
      color: #1f2937;
      font-size: 18px;
      font-weight: 600;
      white-space: nowrap;
      overflow: hidden;
    }
  }

  .sidebar-menu {
    flex: 1;
    border-right: none;

    :deep(.el-menu) {
      border-right: none;
    }

    :deep(.el-menu-item:hover),
    :deep(.el-sub-menu__title:hover) {
      background-color: #f3f4f6 !important;
    }

    :deep(.el-menu-item.is-active) {
      background-color: #eff6ff !important;
    }
  }

  .sidebar-collapse {
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: #5c6b82;
    border-top: 1px solid #f0f0f0;
    transition: all 0.2s;

    &:hover {
      background-color: #f3f4f6;
      color: #2563eb;
    }
  }
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  z-index: 10;

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;
      padding: 0 8px;

      .username {
        margin: 0 8px;
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

.main-content {
  background-color: #f8fafc;
  padding: 20px;
  overflow-y: auto;
}
</style>
