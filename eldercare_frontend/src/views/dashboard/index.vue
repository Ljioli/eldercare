<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo || {})
const displayName = computed(() => userInfo.value.realName || userInfo.value.username || '用户')
</script>

<template>
  <div class="dashboard">
    <el-card shadow="never" class="welcome-card">
      <div class="welcome">
        <h2>欢迎，{{ displayName }}</h2>
        <p>您当前以「{{ userInfo.roleName }}」身份登录养老院综合服务系统。</p>
        <p class="sub">业务功能将在后续模块中逐步实现。</p>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.welcome-card {
  border-radius: 8px;
}

.welcome h2 {
  color: var(--primary);
  font-size: 20px;
  margin-bottom: 12px;
}

.welcome p {
  color: var(--text-sub);
  font-size: 14px;
}

.welcome .sub {
  margin-top: 8px;
  font-size: 13px;
}
</style>
