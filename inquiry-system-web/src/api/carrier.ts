import request from '@/utils/request'

export function getCarrierList(params: any) {
  return request.get('/v1/base/carrier/list', { params })
}

export function getCarrierDetail(id: number) {
  return request.get(`/v1/base/carrier/detail/${id}`)
}

export function createCarrier(data: any) {
  return request.post('/v1/base/carrier/create', data)
}

export function updateCarrier(data: any) {
  return request.post('/v1/base/carrier/update', data)
}

export function deleteCarrier(id: number) {
  return request.post(`/v1/base/carrier/delete/${id}`)
}

export function getCarrierVehicleList(carrierId: number) {
  return request.get('/v1/base/carrier-vehicles/list', { params: { carrierId } })
}

export function createCarrierVehicle(data: any) {
  return request.post('/v1/base/carrier-vehicles/create', data)
}

export function updateCarrierVehicle(data: any) {
  return request.post('/v1/base/carrier-vehicles/update', data)
}

export function deleteCarrierVehicle(id: number) {
  return request.post(`/v1/base/carrier-vehicles/delete/${id}`)
}

export function getCarrierRouteList(carrierId: number) {
  return request.get('/v1/base/carrier-routes/list', { params: { carrierId } })
}

export function createCarrierRoute(data: any) {
  return request.post('/v1/base/carrier-routes/create', data)
}

export function updateCarrierRoute(data: any) {
  return request.post('/v1/base/carrier-routes/update', data)
}

export function deleteCarrierRoute(id: number) {
  return request.post(`/v1/base/carrier-routes/delete/${id}`)
}
