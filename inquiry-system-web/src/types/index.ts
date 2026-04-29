/**
 * 统一响应类型
 */
export interface R<T> {
  code: number
  message: string
  data: T
  success: boolean
}

/**
 * 登录响应
 */
export interface LoginVO {
  token: string
  username: string
  realName: string
  avatar: string
  roles: string[]
  permissions: string[]
}

/**
 * 用户信息
 */
export interface UserInfo {
  id: number
  username: string
  realName: string
  phone: string
  email: string
  avatar: string
  deptId: number
  roles: string[]
  permissions: string[]
}

/**
 * 菜单
 */
export interface MenuVO {
  id: number
  parentId: number
  menuName: string
  menuCode: string
  menuType: number
  icon: string
  path: string
  component: string
  sort: number
  hidden: number
  keepAlive: number
  children?: MenuVO[]
}
