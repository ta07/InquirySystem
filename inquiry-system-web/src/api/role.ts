import request from '@/utils/request'

export function getRoleList(params?: any) {
  return request.get('/v1/system/role/list', { params })
}

export function getRoleDetail(id: number) {
  return request.get(`/v1/system/role/detail/${id}`)
}

export function createRole(data: any) {
  return request.post('/v1/system/role/create', data)
}

export function updateRole(data: any) {
  return request.post('/v1/system/role/update', data)
}

export function deleteRole(id: number) {
  return request.post(`/v1/system/role/delete/${id}`)
}

export function getRoleMenus(roleId: number) {
  return request.get(`/v1/system/role/menus/${roleId}`)
}

export function assignRoleMenus(data: { roleId: number; menuIds: number[] }) {
  return request.post('/v1/system/role/assign-menus', data)
}
