<template>
  <div v-if="!menu.hidden">
    <!-- 有子菜单且是目录 -->
    <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
      <template #title>
        <el-icon v-if="menu.icon">
          <component :is="getIconComponent(menu.icon)" />
        </el-icon>
        <!-- 一级目录：折叠时隐藏文本，展开时显示；子级目录：始终显示文本 -->
        <span v-if="!isTopLevel || !isCollapse">{{ menu.menuName }}</span>
      </template>
      <sidebar-item
        v-for="child in menu.children"
        :key="child.id"
        :menu="child"
        :is-top-level="false"
      />
    </el-sub-menu>

    <!-- 无子菜单 -->
    <el-menu-item v-else :index="menu.path || String(menu.id)">
      <el-icon v-if="menu.icon">
        <component :is="getIconComponent(menu.icon)" />
      </el-icon>
      <template #title>{{ menu.menuName }}</template>
    </el-menu-item>
  </div>
</template>

<script setup lang="ts">
import { inject } from 'vue'
import type { MenuVO } from '@/types'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const props = defineProps<{
  menu: MenuVO
  isTopLevel?: boolean
}>()

const isCollapse = inject('isCollapse', false)

function getIconComponent(iconName: string | undefined) {
  if (!iconName) return null
  return (ElementPlusIconsVue as Record<string, any>)[iconName] || null
}
</script>
