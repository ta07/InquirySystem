import request from '@/utils/request'

export function getCompareData(sheetId: number) {
  return request.get(`/v1/inquiry/compare/${sheetId}`)
}
