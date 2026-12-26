<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listRooms, createRoom, updateRoom, deleteRoom, listBeds, createBed, deleteBed, assignBed, changeBed } from '@/api/room'
import { pageElders } from '@/api/elder'

const activeTab = ref('bed')

// ============ 房间管理 ============
const rooms = ref([])
const roomsLoading = ref(false)
const roomKeyword = ref('')

const loadRooms = async () => {
  roomsLoading.value = true
  try {
    rooms.value = await listRooms({ keyword: roomKeyword.value || undefined })
  } finally {
    roomsLoading.value = false
  }
}

const roomDialogVisible = ref(false)
const roomDialogMode = ref('create')
const roomFormRef = ref()
const roomForm = reactive({ id: null, roomNo: '', floor: 1, roomType: 1, capacity: 1 })
const roomRules = {
  roomNo: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
}

const openCreateRoom = () => {
  roomDialogMode.value = 'create'
  roomForm.id = null
  roomForm.roomNo = ''
  roomForm.floor = 1
  roomForm.roomType = 1
  roomForm.capacity = 1
  roomDialogVisible.value = true
}

const openEditRoom = (row) => {
  roomDialogMode.value = 'edit'
  roomForm.id = row.id
  roomForm.roomNo = row.roomNo
  roomForm.floor = row.floor || 1
  roomForm.roomType = row.roomType || 1
  roomForm.capacity = row.capacity || 1
  roomDialogVisible.value = true
}

const handleRoomSubmit = () => {
  roomFormRef.value.validate(async (valid) => {
    if (!valid) return
    const data = {
      roomNo: roomForm.roomNo,
      floor: roomForm.floor,
      roomType: roomForm.roomType,
      capacity: roomForm.capacity,
    }
    if (roomDialogMode.value === 'create') {
      await createRoom(data)
      ElMessage.success('房间新增成功')
    } else {
      await updateRoom(roomForm.id, data)
      ElMessage.success('房间编辑成功')
    }
    roomDialogVisible.value = false
    loadRooms()
    loadBeds()
  })
}

const handleDeleteRoom = (row) => {
  ElMessageBox.confirm(`确认删除房间「${row.roomNo}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      await deleteRoom(row.id)
      ElMessage.success('删除成功')
      loadRooms()
    })
    .catch(() => {})
}

// ============ 床位管理 ============
const beds = ref([])
const bedsLoading = ref(false)
const bedQuery = reactive({ roomId: null, status: null })

const loadBeds = async () => {
  bedsLoading.value = true
  try {
    beds.value = await listBeds({
      roomId: bedQuery.roomId ?? undefined,
      status: bedQuery.status ?? undefined,
    })
  } finally {
    bedsLoading.value = false
  }
}

const bedStatusMap = {
  0: { text: '空闲', type: 'success' },
  1: { text: '占用', type: 'primary' },
  2: { text: '维修', type: 'info' },
}

const bedDialogVisible = ref(false)
const bedFormRef = ref()
const bedForm = reactive({ roomId: null, bedNo: '' })
const bedRules = {
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  bedNo: [{ required: true, message: '请输入床位号', trigger: 'blur' }],
}

const openCreateBed = () => {
  bedForm.roomId = bedQuery.roomId
  bedForm.bedNo = ''
  bedDialogVisible.value = true
}

const handleBedSubmit = () => {
  bedFormRef.value.validate(async (valid) => {
    if (!valid) return
    await createBed({ roomId: bedForm.roomId, bedNo: bedForm.bedNo })
    ElMessage.success('床位新增成功')
    bedDialogVisible.value = false
    loadBeds()
    loadRooms()
  })
}

const handleDeleteBed = (row) => {
  ElMessageBox.confirm(`确认删除床位「${row.roomNo}-${row.bedNo}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      await deleteBed(row.id)
      ElMessage.success('删除成功')
      loadBeds()
      loadRooms()
    })
    .catch(() => {})
}

// ============ 分配床位 ============
const assignVisible = ref(false)
const assignMode = ref('assign') // assign | change
const assignElder = ref(null)
const freeBeds = ref([])
const assignBedId = ref(null)

// 加载待入住老人
const pendingElders = ref([])
const loadPendingElders = async () => {
  const data = await pageElders({ page: 1, size: 100, status: 0 })
  pendingElders.value = data.records || []
}

const openAssign = async (elder) => {
  assignMode.value = 'assign'
  assignElder.value = elder
  assignBedId.value = null
  freeBeds.value = await listBeds({ status: 0 })
  assignVisible.value = true
}

const openChange = async (row) => {
  // 换床：从床位列表行点进来
  assignMode.value = 'change'
  assignElder.value = { id: row.elderId, name: row.elderName }
  assignBedId.value = null
  freeBeds.value = await listBeds({ status: 0 })
  assignVisible.value = true
}

const handleAssignSubmit = async () => {
  if (!assignBedId.value) {
    ElMessage.warning('请选择床位')
    return
  }
  if (assignMode.value === 'assign') {
    await assignBed(assignElder.value.id, assignBedId.value)
    ElMessage.success('分配成功')
  } else {
    await changeBed(assignElder.value.id, assignBedId.value)
    ElMessage.success('换床成功')
  }
  assignVisible.value = false
  loadBeds()
  loadRooms()
}

onMounted(() => {
  loadRooms()
  loadBeds()
  loadPendingElders()
})
</script>

<template>
  <div class="room-page">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 床位管理 -->
        <el-tab-pane label="床位管理" name="bed">
          <el-form :inline="true">
            <el-form-item label="房间">
              <el-select v-model="bedQuery.roomId" placeholder="全部房间" clearable style="width: 160px">
                <el-option v-for="r in rooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="bedQuery.status" placeholder="全部" clearable style="width: 130px">
                <el-option label="空闲" :value="0" />
                <el-option label="占用" :value="1" />
                <el-option label="维修" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadBeds">查询</el-button>
              <el-button type="success" @click="openCreateBed">新增床位</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="beds" v-loading="bedsLoading" border>
            <el-table-column prop="roomNo" label="房间" width="120" />
            <el-table-column prop="bedNo" label="床位号" width="120" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="bedStatusMap[row.status]?.type">{{ bedStatusMap[row.status]?.text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="入住老人" min-width="120">
              <template #default="{ row }">
                <span v-if="row.elderName">{{ row.elderName }}</span>
                <span v-else style="color: #c0c4cc">-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 1" size="small" type="warning" @click="openChange(row)">
                  换床
                </el-button>
                <el-button v-if="row.status === 0" size="small" type="danger" @click="handleDeleteBed(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 房间管理 -->
        <el-tab-pane label="房间管理" name="room">
          <el-form :inline="true">
            <el-form-item label="房间号">
              <el-input v-model="roomKeyword" placeholder="房间号" clearable style="width: 160px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadRooms">查询</el-button>
              <el-button type="success" @click="openCreateRoom">新增房间</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="rooms" v-loading="roomsLoading" border>
            <el-table-column prop="roomNo" label="房间号" min-width="120" />
            <el-table-column prop="floor" label="楼层" width="80" />
            <el-table-column prop="roomTypeName" label="房型" width="100" />
            <el-table-column prop="capacity" label="容量" width="80" />
            <el-table-column label="床位/空闲" width="120">
              <template #default="{ row }">{{ row.bedCount }} / {{ row.freeBedCount }}</template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="openEditRoom(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleDeleteRoom(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 待入住老人（快捷分配入口） -->
    <el-card shadow="never" style="margin-top: 16px">
      <template #header>
        <span class="card-title">待入住老人</span>
      </template>
      <el-table :data="pendingElders" border>
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column label="性别" width="70">
          <template #default="{ row }">{{ row.genderName }}</template>
        </el-table-column>
        <el-table-column label="护理等级" width="110">
          <template #default="{ row }">{{ row.careLevelName }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="openAssign(row)">分配床位</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 房间新增/编辑弹窗 -->
    <el-dialog v-model="roomDialogVisible" :title="roomDialogMode === 'create' ? '新增房间' : '编辑房间'" width="480px">
      <el-form ref="roomFormRef" :model="roomForm" :rules="roomRules" label-width="90px">
        <el-form-item label="房间号" prop="roomNo">
          <el-input v-model="roomForm.roomNo" />
        </el-form-item>
        <el-form-item label="楼层">
          <el-input-number v-model="roomForm.floor" :min="1" />
        </el-form-item>
        <el-form-item label="房型">
          <el-select v-model="roomForm.roomType" style="width: 100%">
            <el-option label="单人间" :value="1" />
            <el-option label="双人间" :value="2" />
            <el-option label="三人间" :value="3" />
            <el-option label="多人间" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="容量">
          <el-input-number v-model="roomForm.capacity" :min="1" :max="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRoomSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 床位新增弹窗 -->
    <el-dialog v-model="bedDialogVisible" title="新增床位" width="420px">
      <el-form ref="bedFormRef" :model="bedForm" :rules="bedRules" label-width="90px">
        <el-form-item label="所属房间" prop="roomId">
          <el-select v-model="bedForm.roomId" style="width: 100%">
            <el-option v-for="r in rooms" :key="r.id" :label="r.roomNo" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="床位号" prop="bedNo">
          <el-input v-model="bedForm.bedNo" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bedDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBedSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配/换床弹窗 -->
    <el-dialog
      v-model="assignVisible"
      :title="assignMode === 'assign' ? '分配床位' : '换床'"
      width="480px"
    >
      <p style="margin-bottom: 12px">
        老人：<strong>{{ assignElder?.name }}</strong>
      </p>
      <el-select v-model="assignBedId" placeholder="请选择空闲床位" style="width: 100%">
        <el-option
          v-for="b in freeBeds"
          :key="b.id"
          :label="`${b.roomNo}-${b.bedNo}`"
          :value="b.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.card-title {
  font-weight: 600;
  color: var(--primary);
}
</style>
