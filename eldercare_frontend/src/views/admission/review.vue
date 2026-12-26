<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageAllApplications, reviewAdmission } from '@/api/admission'

const query = reactive({ page: 1, size: 10, status: null, keyword: '' })
const list = ref([])
const total = ref(0)
const loading = ref(false)

const statusMap = {
  0: { text: '待审核', type: 'warning' },
  1: { text: '已通过', type: 'success' },
  2: { text: '已驳回', type: 'danger' },
  3: { text: '已入住', type: 'primary' },
}

const loadData = async () => {
  loading.value = true
  try {
    const data = await pageAllApplications({
      page: query.page,
      size: query.size,
      status: query.status ?? undefined,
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
  query.status = null
  query.keyword = ''
  query.page = 1
  loadData()
}

// 通过（二次确认）
const handleApprove = (row) => {
  ElMessageBox.confirm(`确认通过「${row.elderName}」的入住申请吗？通过后将自动建立老人档案。`, '审核确认', {
    confirmButtonText: '通过',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      await reviewAdmission(row.id, { result: 1 })
      ElMessage.success('已通过，老人档案已建立')
      loadData()
    })
    .catch(() => {})
}

// 拒绝（弹窗填原因）
const handleReject = (row) => {
  ElMessageBox.prompt(`请输入拒绝「${row.elderName}」申请的原因`, '拒绝申请', {
    confirmButtonText: '确定拒绝',
    cancelButtonText: '取消',
    type: 'warning',
    inputType: 'textarea',
    inputValidator: (val) => (val && val.trim() ? true : '拒绝原因不能为空'),
  })
    .then(async ({ value }) => {
      await reviewAdmission(row.id, { result: 2, rejectReason: value })
      ElMessage.success('已拒绝')
      loadData()
    })
    .catch(() => {})
}

const showDetail = (row) => {
  ElMessageBox.alert(
    `老人姓名：${row.elderName}<br/>性别：${row.genderName}<br/>护理等级：${row.careLevelName || '-'}<br/>` +
      `饮食禁忌：${row.dietTaboo || '-'}<br/>既往病史：${row.medicalHistory || '-'}<br/>` +
      `紧急联系人：${row.emergencyContact || '-'}（${row.emergencyPhone || '-'}）<br/>` +
      `期望入住日期：${row.expectedDate || '-'}<br/>备注：${row.remark || '-'}`,
    '申请详情',
    { dangerouslyUseHTMLString: true }
  )
}

onMounted(loadData)
</script>

<template>
  <div class="review-page">
    <el-card shadow="never">
      <el-form :inline="true">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
            <el-option label="已入住" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="老人姓名/紧急联系人"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="elderName" label="老人姓名" min-width="100" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ row.genderName }}</template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" min-width="100" />
        <el-table-column label="护理等级" width="110">
          <template #default="{ row }">{{ row.careLevelName }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="showDetail(row)">详情</el-button>
            <template v-if="row.status === 0">
              <el-button size="small" type="success" @click="handleApprove(row)">通过</el-button>
              <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
            </template>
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
  </div>
</template>
