import request from '@/utils/request'

export function getMySheets() {
  return request.get('/v1/inquiry/quote/my-sheets')
}

export function submitQuote(data: any) {
  return request.post('/v1/inquiry/quote/submit', data)
}

export function updateQuote(data: any) {
  return request.post('/v1/inquiry/quote/update', data)
}

export function withdrawQuote(id: number) {
  return request.post(`/v1/inquiry/quote/withdraw/${id}`)
}
