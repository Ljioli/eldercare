import request from '@/utils/request'

/**
 * 用户管理接口（仅管理员）
 */
export function pageUsers(params) {
  return request.get('/user/page', { params })
}

export function createUser(data) {
  return request.post('/user', data)
}

export function updateUser(id, data) {
  return request.put(`/user/${id}`, data)
}

export function updateUserStatus(id, status) {
  return request.put(`/user/${id}/status`, null, { params: { status } })
}

export function resetPassword(id, data) {
  return request.put(`/user/${id}/password`, data)
}
