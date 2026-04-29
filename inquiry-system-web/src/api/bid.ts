import request from '@/utils/request'

export function getBidDetail(sheetId: number) {
  return request.get(`/v1/inquiry/bid/detail/${sheetId}`)
}

export function selectBid(data: any) {
  return request.post('/v1/inquiry/bid/select', data)
}
