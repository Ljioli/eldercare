<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageElders, getElderDetail, updateElder, changeElderStatus } from '@/api/elder'

const query = reactive({ page: 1, size: 10, keyword: '', status: null, careLevel: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)

const statusMap = {
  0: { text: '待入住', type: 'warning' },
  1: { text: '在住', type: 'success' },
  2: { text: '外出', type: 'info' },
  3: { text: '退住', type: 'danger' },
}

const loadData = async () => {
  loading.value = true
  try {
    const data = await pageElders({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status ?? undefined,
      careLevel: query.careLevel ?? undefined,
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
  query.keyword = ''
  query.status = null
  query.careLevel = null
  query.page = 1
  loadData()
}

// 详情抽屉
const drawerVisible = ref(false)
const detail = ref(null)
const detailLoading = ref(false)
const openDetail = async (row) => {
  drawerVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await getElderDetail(row.id)
  } finally {
    detailLoading.value = false
  }
}

// 编辑弹窗
const editVisible = ref(false)
const editFormRef = ref()
const editForm = reactive({
  id: null,
  name: '',
  gender: 1,
  age: null,
  idCard: '',
  phone: '',
  birthDate: '',
  medicalHistory: '',
  allergy: '',
  dietTaboo: '',
  emergencyContact: '',
  emergencyPhone: '',
  healthLevel: 1,
  careLevel: 1,
})
const editRules = {
  name: [{ required: true, message: '请输入老人姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1\d{10}$/, message: '联系电话格式不正确', trigger: 'blur' }],
}

const openEdit = async (row) => {
  const d = await getElderDetail(row.id)
  Object.assign(editForm, {
    id: d.id,
    name: d.name,
    gender: d.gender,
    age: d.age,
    idCard: d.idCard || '',
    phone: d.phone || '',
    birthDate: d.birthDate || '',
    medicalHistory: d.medicalHistory || '',
    allergy: d.allergy || '',
    dietTaboo: d.dietTaboo || '',
    emergencyContact: d.emergencyContact || '',
    emergencyPhone: d.emergencyPhone || '',
    healthLevel: d.healthLevel,
    careLevel: d.careLevel,
  })
  editVisible.value = true
}

const handleEditSubmit = () => {
  editFormRef.value.validate(async (valid) => {
    if (!valid) return
    await updateElder(editForm.id, {
      name: editForm.name,
      gender: editForm.gender,
      age: editForm.age,
      idCard: editForm.idCard || undefined,
      phone: editForm.phone || undefined,
      birthDate: editForm.birthDate || undefined,
      medicalHistory: editForm.medicalHistory || undefined,
      allergy: editForm.allergy || undefined,
      dietTaboo: editForm.dietTaboo || undefined,
      emergencyContact: editForm.emergencyContact || undefined,
      emergencyPhone: editForm.emergencyPhone || undefined,
      healthLevel: editForm.healthLevel,
      careLevel: editForm.careLevel,
    })
    ElMessage.success('保存成功')
    editVisible.value = false
    loadData()
  })
}

// 状态流转
const handleChangeStatus = (row, targetStatus, label) => {
  ElMessageBox.confirm(`确认将「${row.name}」状态变更为「${label}」吗？`, '状态变更', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      await changeElderStatus(row.id, targetStatus)
      ElMessage.success('状态已变更')
      loadData()
    })
    .catch(() => {})
}

onMounted(loadData)
</script>

<template>
  <div class="elder-page">
    <el-card shadow="never">
      <el-form :inline="true">
        <el-form-item label="姓名">
          <el-input
            v-model="query.keyword"
            placeholder="老人姓名"
            clearable
            style="width: 160px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
            <el-option label="待入住" :value="0" />
            <el-option label="在住" :value="1" />
            <el-option label="外出" :value="2" />
            <el-option label="退住" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="护理等级">
          <el-select v-model="query.careLevel" placeholder="全部" clearable style="width: 130px">
            <el-option label="一级护理" :value="1" />
            <el-option label="二级护理" :value="2" />
            <el-option label="三级护理" :value="3" />
            <el-option label="特级护理" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ row.genderName }}</template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="70" />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <el-table-column label="护理等级" width="110">
          <template #default="{ row }">{{ row.careLevelName }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDetail(row)">详情</el-button>
            <el-button size="small" type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status === 0"
              size="small"
              type="success"
              @click="handleChangeStatus(row, 1, '在住')"
            >
              设为在住
            </el-button>
            <el-button
              v-if="row.status === 1"
              size="small"
              type="info"
              @click="handleChangeStatus(row, 2, '外出')"
            >
              外出
            </el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              size="small"
              type="danger"
              @click="handleChangeStatus(row, 3, '退住')"
            >
              退住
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

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="老人档案详情" size="480px">
      <div v-loading="detailLoading">
        <template v-if="detail">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ detail.genderName }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ detail.age ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ detail.idCard ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ detail.phone ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="出生日期">{{ detail.birthDate ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="护理等级">{{ detail.careLevelName }}</el-descriptions-item>
            <el-descriptions-item label="健康等级">{{ detail.healthLevelName }}</el-descriptions-item>
            <el-descriptions-item label="饮食禁忌">{{ detail.dietTaboo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="既往病史">{{ detail.medicalHistory ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="过敏史">{{ detail.allergy ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="紧急联系人">
              {{ detail.emergencyContact ?? '-' }}（{{ detail.emergencyPhone ?? '-' }}）
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="statusMap[detail.status]?.type">{{ statusMap[detail.status]?.text }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </template>
      </div>
    </el-drawer>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑老人档案" width="600px">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="110px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="editForm.age" :min="0" :max="150" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="editForm.idCard" placeholder="身份证号" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker v-model="editForm.birthDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="护理等级">
          <el-select v-model="editForm.careLevel" style="width: 100%">
            <el-option label="一级护理" :value="1" />
            <el-option label="二级护理" :value="2" />
            <el-option label="三级护理" :value="3" />
            <el-option label="特级护理" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="健康等级">
          <el-select v-model="editForm.healthLevel" style="width: 100%">
            <el-option label="自理" :value="1" />
            <el-option label="半自理" :value="2" />
            <el-option label="不能自理" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="饮食禁忌">
          <el-input v-model="editForm.dietTaboo" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="既往病史">
          <el-input v-model="editForm.medicalHistory" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="过敏史">
          <el-input v-model="editForm.allergy" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-input v-model="editForm.emergencyContact" />
        </el-form-item>
        <el-form-item label="紧急联系电话">
          <el-input v-model="editForm.emergencyPhone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
