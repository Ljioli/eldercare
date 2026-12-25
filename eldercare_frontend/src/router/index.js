import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

/**
 * 路由配置
 * - 登录页与主框架
 * - 业务路由后续按角色逐步补充
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 全局前置守卫骨架：校验登录状态（token）
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const hasToken = !!userStore.token

  // 公开页面（登录页）直接放行
  if (to.meta.public) {
    // 已登录访问登录页则跳转首页
    if (hasToken && to.path === '/login') {
      next('/')
      return
    }
    next()
    return
  }

  // 未登录访问受保护页面 -> 跳转登录页
  if (!hasToken) {
    next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
    return
  }

  next()
})

// 设置页面标题
router.afterEach((to) => {
  const title = to.meta.title
  document.title = title ? `${title} - 养老院综合服务系统` : '养老院综合服务系统'
})

export default router
