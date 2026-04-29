import request from '@/utils/request'

export function getLogList(params: {
  current?: number
  size?: number
  logType?: string
  title?: string
  startTime?: string
  endTime?: string
}) {
  return request.get('/v1/system/log/list', { params })
}

export function getLogDetail(id: number) {
  return request.get(`/v1/system/log/detail/${id}`)
}

export function deleteLog(id: number) {
  return request.post(`/v1/system/log/delete/${id}`)
}

export function clearLogs() {
  return request.post('/v1/system/log/clear')
}
