<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const data = await login({ username: form.username, password: form.password })
      // 保存 token 与用户信息
      userStore.setToken(data.token)
      userStore.setUserInfo({
        id: data.id,
        username: data.username,
        realName: data.realName,
        role: data.role,
        roleName: data.roleName,
      })
      ElMessage.success('登录成功')
      // 按角色进入首页（所有角色默认首页）
      const redirect = route.query.redirect
      router.push(redirect || '/')
    } catch (e) {
      // 错误提示已在 request 拦截器统一处理
    } finally {
      loading.value = false
    }
  })
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-brand">
        <div class="brand-logo">养</div>
        <h1 class="brand-title">养老院综合服务系统</h1>
        <p class="brand-sub">基于大模型 API 的智慧养老服务平台</p>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            size="large"
            :prefix-icon="User"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-button
          type="primary"
          size="large"
          class="login-btn"
          :loading="loading"
          @click="handleLogin"
        >
          登 录
        </el-button>
      </el-form>

      <div class="login-tip">
        <span>演示账号：admin / family01 / caregiver01（密码 123456）</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0b4f8c 0%, #1a6bb0 50%, #3c72a3 100%);
}

.login-card {
  width: 420px;
  background: #fff;
  border-radius: 12px;
  padding: 48px 40px 32px;
  box-shadow: 0 12px 40px rgba(9, 63, 112, 0.25);
}

.login-brand {
  text-align: center;
  margin-bottom: 32px;
}

.brand-logo {
  width: 56px;
  height: 56px;
  line-height: 56px;
  margin: 0 auto 16px;
  border-radius: 12px;
  background: var(--primary);
  color: #fff;
  font-size: 28px;
  font-weight: 700;
}

.brand-title {
  font-size: 22px;
  color: var(--primary);
  font-weight: 700;
}

.brand-sub {
  margin-top: 8px;
  font-size: 13px;
  color: var(--text-sub);
}

.login-btn {
  width: 100%;
  margin-top: 8px;
  letter-spacing: 6px;
  font-weight: 600;
}

.login-tip {
  margin-top: 24px;
  text-align: center;
  font-size: 12px;
  color: var(--text-sub);
}
</style>
