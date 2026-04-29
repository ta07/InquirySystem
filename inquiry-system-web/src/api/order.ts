import request from '@/utils/request'

export function getOrderList(params: any) {
  return request.get('/v1/order/manage/list', { params })
}

export function getOrderDetail(id: number) {
  return request.get(`/v1/order/manage/detail/${id}`)
}

export function createOrder(data: any) {
  return request.post('/v1/order/manage/create', data)
}

export function updateOrder(data: any) {
  return request.post('/v1/order/manage/update', data)
}

export function deleteOrder(id: number) {
  return request.post(`/v1/order/manage/delete/${id}`)
}
