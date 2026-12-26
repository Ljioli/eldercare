<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMe, changePassword, updateProfile } from '@/api/auth'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const roleNameMap = { 0: '管理员', 1: '家属', 2: '护工' }

// 个人信息
const info = reactive({
  username: '',
  realName: '',
  phone: '',
  role: null,
})

// 修改资料表单
const profileFormRef = ref()
const profileForm = reactive({ realName: '', phone: '' })
const profileRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }],
}

// 修改密码表单
const pwdFormRef = ref()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) => {
        if (value !== pwdForm.newPassword) cb(new Error('两次输入的新密码不一致'))
        else cb()
      },
      trigger: 'blur',
    },
  ],
}

const loadInfo = async () => {
  const data = await getMe()
  info.username = data.username
  info.realName = data.realName
  info.phone = data.phone
  info.role = data.role
  profileForm.realName = data.realName
  profileForm.phone = data.phone || ''
}

const handleUpdateProfile = () => {
  profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    await updateProfile({ realName: profileForm.realName, phone: profileForm.phone })
    ElMessage.success('个人信息已更新')
    // 同步更新本地用户信息
    const cur = userStore.userInfo || {}
    userStore.setUserInfo({ ...cur, realName: profileForm.realName })
    await loadInfo()
  })
}

const handleChangePassword = () => {
  pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    await changePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    pwdFormRef.value.resetFields()
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  })
}

onMounted(loadInfo)
</script>

<template>
  <div class="profile-page">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never" header="基本信息">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="账号">{{ info.username }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ info.realName }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ info.phone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              {{ roleNameMap[info.role] || '' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card shadow="never" header="修改资料" style="margin-top: 16px">
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="80px"
          >
            <el-form-item label="姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never" header="修改密码">
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.profile-page {
  max-width: 1000px;
}
</style>
