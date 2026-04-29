import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi, getMenus as getMenusApi } from '@/api/auth'
import type { LoginVO, UserInfo, MenuVO } from '@/types'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)
  const menus = ref<MenuVO[]>([])
  const permissions = ref<string[]>([])

  // Getters
  const isLoggedIn = computed(() => !!token.value)

  // Actions
  async function login(params: { username: string; password: string }) {
    const res = await loginApi(params)
    const data = res as unknown as LoginVO
    token.value = data.token
    localStorage.setItem('token', data.token)
    permissions.value = data.permissions || []
    return data
  }

  async function loadUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res as unknown as UserInfo
    permissions.value = userInfo.value.permissions || []
    return userInfo.value
  }

  async function loadMenus() {
    const res = await getMenusApi()
    menus.value = res as unknown as MenuVO[]
    return menus.value
  }

  function logout() {
    try {
      logoutApi()
    } catch (e) {
      // ignore
    }
    token.value = ''
    userInfo.value = null
    menus.value = []
    permissions.value = []
    localStorage.removeItem('token')
  }

  function hasPermission(permission: string) {
    if (!permissions.value) return false
    return permissions.value.includes(permission) || permissions.value.includes('*')
  }

  return {
    token,
    userInfo,
    menus,
    permissions,
    isLoggedIn,
    login,
    loadUserInfo,
    loadMenus,
    logout,
    hasPermission,
  }
})
