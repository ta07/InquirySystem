import request from '@/utils/request'

export function getGoodsList(params: any) {
  return request.get('/v1/base/goods/list', { params })
}

export function getGoodsDetail(id: number) {
  return request.get(`/v1/base/goods/detail/${id}`)
}

export function createGoods(data: any) {
  return request.post('/v1/base/goods/create', data)
}

export function updateGoods(data: any) {
  return request.post('/v1/base/goods/update', data)
}

export function deleteGoods(id: number) {
  return request.post(`/v1/base/goods/delete/${id}`)
}

export function getGoodsCategoryList() {
  return request.get('/v1/base/goods-category/list')
}

export function createGoodsCategory(data: any) {
  return request.post('/v1/base/goods-category/create', data)
}

export function updateGoodsCategory(data: any) {
  return request.post('/v1/base/goods-category/update', data)
}

export function deleteGoodsCategory(id: number) {
  return request.post(`/v1/base/goods-category/delete/${id}`)
}
