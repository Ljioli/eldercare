<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

// 管理员菜单：预留全部业务入口
const adminMenus = [
  { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
  { path: '/admission-review', title: '入住审核', icon: 'Checked' },
  { path: '/elder', title: '老人管理', icon: 'Avatar' },
  { path: '/room', title: '房间床位', icon: 'OfficeBuilding' },
  { path: '/care', title: '照护管理', icon: 'FirstAidKit' },
  { path: '/finance', title: '费用管理', icon: 'Money' },
  { path: '/announcement', title: '公告管理', icon: 'Bell' },
  { path: '/user', title: '用户管理', icon: 'UserFilled' },
]

// 家属菜单
const familyMenus = [
  { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
  { path: '/admission-apply', title: '入住申请', icon: 'DocumentAdd' },
  { path: '/my-applications', title: '我的申请', icon: 'List' },
]

// 护工菜单
const caregiverMenus = [
  { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
]

const menus = computed(() => {
  const role = userStore.role
  if (role === 0) return adminMenus
  if (role === 1) return familyMenus
  if (role === 2) return caregiverMenus
  return []
})

const userInfo = computed(() => userStore.userInfo || { realName: '', roleName: '' })
const displayName = computed(() => userInfo.value.realName || userInfo.value.username || '用户')

const handleLogout = () => {
  ElMessageBox.confirm('确认退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(() => {
      userStore.clearToken()
      router.push('/login')
    })
    .catch(() => {})
}

const goProfile = () => {
  router.push('/profile')
}
</script>

<template>
  <el-container class="layout">
    <!-- 左侧菜单 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <span class="logo-icon">养</span>
        <span v-show="!isCollapse" class="logo-text">养老院综合服务系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#0b4f8c"
        text-color="#cfe0f0"
        active-text-color="#ffffff"
        class="layout-menu"
      >
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <template #title>{{ m.title }}</template>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <span class="header-title">{{ route.meta.title || '首页' }}</span>
        </div>
        <div class="header-right">
          <el-dropdown @command="(cmd) => cmd === 'profile' ? goProfile() : handleLogout()">
            <span class="user-info">
              <el-avatar :size="30" style="background: var(--primary)">
                {{ displayName.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ displayName }}</span>
              <el-tag size="small" type="primary" effect="plain">{{ userInfo.roleName }}</el-tag>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100%;
}

.layout-aside {
  background: var(--primary);
  transition: width 0.25s;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  background: #093f70;
}

.logo-icon {
  width: 32px;
  height: 32px;
  line-height: 32px;
  text-align: center;
  border-radius: 8px;
  background: #fff;
  color: var(--primary);
  font-weight: 700;
  flex-shrink: 0;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
}

.layout-menu {
  border-right: none;
}

.layout-menu :deep(.el-menu-item.is-active) {
  background: #093f70 !important;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--bg-content);
  border-bottom: 1px solid #e4e7ed;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: var(--text-main);
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.user-name {
  font-size: 14px;
  color: var(--text-main);
}

.layout-main {
  background: var(--bg-page);
  padding: 16px;
}
</style>
