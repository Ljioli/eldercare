import request from '@/utils/request'

/**
 * 老人档案接口（仅管理员）
 */
export function pageElders(params) {
  return request.get('/elder/page', { params })
}

export function getElderDetail(id) {
  return request.get(`/elder/${id}`)
}

export function updateElder(id, data) {
  return request.put(`/elder/${id}`, data)
}

export function changeElderStatus(id, status) {
  return request.put(`/elder/${id}/status`, null, { params: { status } })
}
