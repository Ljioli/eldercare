import request from '@/utils/request'

/**
 * 入住申请接口
 */
// 家属：提交入住申请
export function applyAdmission(data) {
  return request.post('/admission/apply', data)
}

// 家属：我的申请列表
export function pageMyApplications(params) {
  return request.get('/admission/my', { params })
}

// 管理员：全部申请列表
export function pageAllApplications(params) {
  return request.get('/admission/page', { params })
}

// 管理员：审核
export function reviewAdmission(id, data) {
  return request.post(`/admission/review/${id}`, data)
}
