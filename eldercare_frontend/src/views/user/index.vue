<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageUsers, createUser, updateUser, updateUserStatus, resetPassword } from '@/api/user'

// 查询条件
const query = reactive({
  page: 1,
  size: 10,
  role: null,
  keyword: '',
})

const list = ref([])
const total = ref(0)
const loading = ref(false)

const roleNameMap = { 1: '家属', 2: '护工' }

const loadData = async () => {
  loading.value = true
  try {
    const data = await pageUsers({
      page: query.page,
      size: query.size,
      role: query.role ?? undefined,
      keyword: query.keyword || undefined,
    })
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  loadData()
}

const handleReset = () => {
  query.role = null
  query.keyword = ''
  query.page = 1
  loadData()
}

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogMode = ref('create') // create | edit
const dialogFormRef = ref()
const dialogForm = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  role: 1,
})

const dialogRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  phone: [{ pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }],
}

const openCreate = () => {
  dialogMode.value = 'create'
  dialogForm.id = null
  dialogForm.username = ''
  dialogForm.password = ''
  dialogForm.realName = ''
  dialogForm.phone = ''
  dialogForm.role = 1
  dialogVisible.value = true
}

const openEdit = (row) => {
  dialogMode.value = 'edit'
  dialogForm.id = row.id
  dialogForm.username = row.username
  dialogForm.password = ''
  dialogForm.realName = row.realName
  dialogForm.phone = row.phone || ''
  dialogForm.role = row.role
  dialogVisible.value = true
}

const handleSubmit = () => {
  dialogFormRef.value.validate(async (valid) => {
    if (!valid) return
    if (dialogMode.value === 'create') {
      await createUser({
        username: dialogForm.username,
        password: dialogForm.password,
        realName: dialogForm.realName,
        phone: dialogForm.phone,
        role: dialogForm.role,
      })
      ElMessage.success('新增成功')
    } else {
      await updateUser(dialogForm.id, {
        realName: dialogForm.realName,
        phone: dialogForm.phone,
      })
      ElMessage.success('编辑成功')
    }
    dialogVisible.value = false
    loadData()
  })
}

const handleToggleStatus = (row) => {
  const action = row.status === 1 ? '禁用' : '启用'
  ElMessageBox.confirm(`确认${action}账号「${row.username}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      const newStatus = row.status === 1 ? 0 : 1
      await updateUserStatus(row.id, newStatus)
      ElMessage.success(`${action}成功`)
      loadData()
    })
    .catch(() => {})
}

const handleResetPassword = (row) => {
  ElMessageBox.prompt(`请输入账号「${row.username}」的新密码`, '重置密码', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'password',
    inputValidator: (val) => (val && val.length >= 6 ? true : '密码至少 6 位'),
  })
    .then(async ({ value }) => {
      await resetPassword(row.id, { newPassword: value })
      ElMessage.success('密码重置成功')
    })
    .catch(() => {})
}

onMounted(loadData)
</script>

<template>
  <div class="user-page">
    <!-- 查询区 -->
    <el-card shadow="never">
      <el-form :inline="true">
        <el-form-item label="角色">
          <el-select v-model="query.role" placeholder="全部" clearable style="width: 140px">
            <el-option label="家属" :value="1" />
            <el-option label="护工" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="账号/姓名/手机号"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
        <el-form-item style="float: right">
          <el-button type="primary" @click="openCreate">新增账号</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 1 ? 'primary' : 'success'">
              {{ roleNameMap[row.role] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button
              size="small"
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '新增账号' : '编辑账号'"
      width="480px"
    >
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="dialogForm.username" :disabled="dialogMode === 'edit'" placeholder="登录账号" />
        </el-form-item>
        <el-form-item v-if="dialogMode === 'create'" label="密码" prop="password">
          <el-input v-model="dialogForm.password" type="password" show-password placeholder="初始密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="dialogForm.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="dialogForm.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="dialogForm.role" :disabled="dialogMode === 'edit'" style="width: 100%">
            <el-option label="家属" :value="1" />
            <el-option label="护工" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
