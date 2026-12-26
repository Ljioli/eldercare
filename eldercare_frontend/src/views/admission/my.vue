<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageMyApplications } from '@/api/admission'

const query = reactive({ page: 1, size: 10, status: null })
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
    const data = await pageMyApplications({
      page: query.page,
      size: query.size,
      status: query.status ?? undefined,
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

onMounted(loadData)
</script>

<template>
  <div class="my-app-page">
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
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="elderName" label="老人姓名" min-width="100" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ row.genderName }}</template>
        </el-table-column>
        <el-table-column label="护理等级" width="110">
          <template #default="{ row }">{{ row.careLevelName }}</template>
        </el-table-column>
        <el-table-column prop="expectedDate" label="期望入住日期" width="130" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="驳回原因" min-width="160">
          <template #default="{ row }">
            <span v-if="row.status === 2 && row.rejectReason" style="color: #f56c6c">
              {{ row.rejectReason }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="170" />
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
