import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  // 角色名称映射
  const roleNameMap = { 0: '管理员', 1: '家属', 2: '护工' }

  const roleName = computed(() => {
    if (!userInfo.value) return ''
    return roleNameMap[userInfo.value.role] || ''
  })

  const role = computed(() => (userInfo.value ? userInfo.value.role : null))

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

  return { token, userInfo, roleName, role, setToken, setUserInfo, clearToken }
})
