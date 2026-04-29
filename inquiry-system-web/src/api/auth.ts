import request from '@/utils/request'
import type { LoginVO, UserInfo, MenuVO } from '@/types'

export interface LoginParams {
  username: string
  password: string
}

export function login(data: LoginParams) {
  return request.post<LoginVO>('/v1/auth/login', data)
}

export function logout() {
  return request.post('/v1/auth/logout')
}

export function getUserInfo() {
  return request.get<UserInfo>('/v1/auth/info')
}

export function getMenus() {
  return request.get<MenuVO[]>('/v1/auth/menus')
}
