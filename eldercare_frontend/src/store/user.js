import { defineStore } from 'pinia'
import { ref } from 'vue'

/**
 * 用户状态管理
 * 本模块仅维护 token / 用户信息的基础能力，登录接口后续实现。
 */
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  function setToken(value) {
    token.value = value
    localStorage.setItem('token', value)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function clearToken() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, setToken, setUserInfo, clearToken }
})
