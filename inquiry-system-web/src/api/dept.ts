import request from '@/utils/request'

export function getDeptList() {
  return request.get('/v1/system/dept/list')
}

export function getDeptDetail(id: number) {
  return request.get(`/v1/system/dept/detail/${id}`)
}

export function createDept(data: any) {
  return request.post('/v1/system/dept/create', data)
}

export function updateDept(data: any) {
  return request.post('/v1/system/dept/update', data)
}

export function deleteDept(id: number) {
  return request.post(`/v1/system/dept/delete/${id}`)
}
