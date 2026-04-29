import request from '@/utils/request'

export function getUserList(params: { current?: number; size?: number; keyword?: string }) {
  return request.get('/v1/system/user/list', { params })
}

export function getUserDetail(id: number) {
  return request.get(`/v1/system/user/detail/${id}`)
}

export function createUser(data: any) {
  return request.post('/v1/system/user/create', data)
}

export function updateUser(data: any) {
  return request.post('/v1/system/user/update', data)
}

export function deleteUser(id: number) {
  return request.post(`/v1/system/user/delete/${id}`)
}

export function toggleUserStatus(id: number) {
  return request.post(`/v1/system/user/toggle-status/${id}`)
}

export function recoverUser(id: number) {
  return request.post(`/v1/system/user/recover/${id}`)
}
