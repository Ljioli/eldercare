import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

/**
 * Axios 统一封装
 * - 自动携带 Token（Authorization: Bearer xxx）
 * - 统一响应结构 { code, message, data }
 * - 统一错误提示
 */

const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截器：注入 Token
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    const token = userStore.token
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理返回结果与错误提示
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 非标准结构直接返回
    if (res === null || typeof res !== 'object' || res.code === undefined) {
      return res
    }
    if (res.code === 200) {
      return res.data
    }
    // 401 未登录：清除凭证并跳转登录页
    if (res.code === 401) {
      const userStore = useUserStore()
      userStore.clearToken()
      ElMessage.error(res.message || '登录已过期，请重新登录')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    let message = '网络异常，请稍后再试'
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        message = '登录已过期，请重新登录'
        const userStore = useUserStore()
        userStore.clearToken()
        if (window.location.pathname !== '/login') {
          window.location.href = '/login'
        }
      } else if (data && data.message) {
        message = data.message
      } else {
        message = `请求失败（${status}）`
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时，请稍后再试'
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
