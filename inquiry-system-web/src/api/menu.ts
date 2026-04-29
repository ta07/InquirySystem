import request from '@/utils/request'

export function getMenuList() {
  return request.get('/v1/system/menu/list')
}

export function getMenuDetail(id: number) {
  return request.get(`/v1/system/menu/detail/${id}`)
}
