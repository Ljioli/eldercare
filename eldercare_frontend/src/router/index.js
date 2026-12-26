import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

/**
 * 路由配置
 * meta.roles: 允许访问的角色数组（0-管理员 1-家属 2-护工），不填表示登录即可
 * meta.public: 公开页面（无需登录）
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
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' },
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'UserFilled', roles: [0] },
      },
      // 模块2：入住申请（家属端）
      {
        path: 'admission-apply',
        name: 'AdmissionApply',
        component: () => import('@/views/admission/apply.vue'),
        meta: { title: '入住申请', icon: 'DocumentAdd', roles: [1] },
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('@/views/admission/my.vue'),
        meta: { title: '我的申请', icon: 'List', roles: [1] },
      },
      // 模块2：管理员端
      {
        path: 'admission-review',
        name: 'AdmissionReview',
        component: () => import('@/views/admission/review.vue'),
        meta: { title: '入住审核', icon: 'Checked', roles: [0] },
      },
      {
        path: 'elder',
        name: 'ElderManage',
        component: () => import('@/views/elder/index.vue'),
        meta: { title: '老人管理', icon: 'Avatar', roles: [0] },
      },
      {
        path: 'room',
        name: 'RoomManage',
        component: () => import('@/views/room/index.vue'),
        meta: { title: '房间床位', icon: 'OfficeBuilding', roles: [0] },
      },
      {
        path: 'care',
        name: 'CareManage',
        component: () => import('@/views/placeholder/index.vue'),
        meta: { title: '照护管理', icon: 'FirstAidKit', roles: [0] },
      },
      {
        path: 'finance',
        name: 'FinanceManage',
        component: () => import('@/views/placeholder/index.vue'),
        meta: { title: '费用管理', icon: 'Money', roles: [0] },
      },
      {
        path: 'announcement',
        name: 'AnnouncementManage',
        component: () => import('@/views/placeholder/index.vue'),
        meta: { title: '公告管理', icon: 'Bell', roles: [0] },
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

// 全局前置守卫：登录校验 + 角色校验
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const hasToken = !!userStore.token

  // 公开页面（登录页）
  if (to.meta.public) {
    if (hasToken && to.path === '/login') {
      next('/')
      return
    }
    next()
    return
  }

  // 未登录 -> 跳登录页
  if (!hasToken) {
    next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
    return
  }

  // 角色校验：已登录但无权限 -> 跳回首页并提示
  const roles = to.meta.roles
  if (roles && roles.length > 0) {
    const currentRole = userStore.role
    if (!roles.includes(currentRole)) {
      ElMessage.warning('无访问权限，已返回首页')
      next('/')
      return
    }
  }

  next()
})

// 设置页面标题
router.afterEach((to) => {
  const title = to.meta.title
  document.title = title ? `${title} - 养老院综合服务系统` : '养老院综合服务系统'
})

export default router
