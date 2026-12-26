import request from '@/utils/request'

/**
 * 认证接口
 */
export function login(data) {
  return request.post('/auth/login', data)
}

export function getMe() {
  return request.get('/auth/me')
}

export function changePassword(data) {
  return request.put('/auth/password', data)
}

export function updateProfile(data) {
  return request.put('/auth/profile', data)
}
