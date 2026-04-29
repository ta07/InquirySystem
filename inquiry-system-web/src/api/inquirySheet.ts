import request from '@/utils/request'

export function getSheetList(params: any) {
  return request.get('/v1/inquiry/sheet/list', { params })
}

export function getSheetDetail(id: number) {
  return request.get(`/v1/inquiry/sheet/detail/${id}`)
}

export function createSheet(data: any) {
  return request.post('/v1/inquiry/sheet/create', data)
}

export function updateSheet(data: any) {
  return request.post('/v1/inquiry/sheet/update', data)
}

export function deleteSheet(id: number) {
  return request.post(`/v1/inquiry/sheet/delete/${id}`)
}

export function submitSheet(id: number) {
  return request.post(`/v1/inquiry/sheet/submit/${id}`)
}

export function approveSheet(data: any) {
  return request.post('/v1/inquiry/sheet/approve', data)
}

export function publishSheet(id: number) {
  return request.post(`/v1/inquiry/sheet/publish/${id}`)
}

export function closeSheet(id: number) {
  return request.post(`/v1/inquiry/sheet/close/${id}`)
}

export function abortSheet(id: number, reason?: string) {
  return request.post(`/v1/inquiry/sheet/abort/${id}`, { reason })
}
