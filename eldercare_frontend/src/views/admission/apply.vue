<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { applyAdmission } from '@/api/admission'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)

const form = reactive({
  elderName: '',
  gender: 1,
  birthDate: '',
  careLevel: 1,
  dietTaboo: '',
  medicalHistory: '',
  emergencyContact: '',
  emergencyPhone: '',
  expectedDate: '',
  remark: '',
})

const rules = {
  elderName: [{ required: true, message: '请输入老人姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  careLevel: [{ required: true, message: '请选择护理等级', trigger: 'change' }],
  emergencyPhone: [{ pattern: /^1\d{10}$/, message: '紧急联系电话格式不正确', trigger: 'blur' }],
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      await applyAdmission({
        elderName: form.elderName,
        gender: form.gender,
        birthDate: form.birthDate || undefined,
        careLevel: form.careLevel,
        dietTaboo: form.dietTaboo || undefined,
        medicalHistory: form.medicalHistory || undefined,
        emergencyContact: form.emergencyContact || undefined,
        emergencyPhone: form.emergencyPhone || undefined,
        expectedDate: form.expectedDate || undefined,
        remark: form.remark || undefined,
      })
      ElMessage.success('入住申请提交成功')
      router.push('/my-applications')
    } finally {
      submitting.value = false
    }
  })
}

const handleReset = () => {
  formRef.value.resetFields()
}
</script>

<template>
  <div class="apply-page">
    <el-card shadow="never">
      <template #header>
        <span class="card-title">提交入住申请</span>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 640px">
        <el-form-item label="老人姓名" prop="elderName">
          <el-input v-model="form.elderName" placeholder="请输入老人姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期">
          <el-date-picker
            v-model="form.birthDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择出生日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="护理等级" prop="careLevel">
          <el-select v-model="form.careLevel" style="width: 100%">
            <el-option label="一级护理" :value="1" />
            <el-option label="二级护理" :value="2" />
            <el-option label="三级护理" :value="3" />
            <el-option label="特级护理" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="饮食禁忌">
          <el-input v-model="form.dietTaboo" type="textarea" :rows="2" placeholder="如低盐、忌辛辣、忌海鲜等" />
        </el-form-item>
        <el-form-item label="既往病史">
          <el-input v-model="form.medicalHistory" type="textarea" :rows="2" placeholder="请输入既往病史" />
        </el-form-item>
        <el-form-item label="紧急联系人">
          <el-input v-model="form.emergencyContact" placeholder="紧急联系人姓名" />
        </el-form-item>
        <el-form-item label="紧急联系电话" prop="emergencyPhone">
          <el-input v-model="form.emergencyPhone" placeholder="紧急联系电话" />
        </el-form-item>
        <el-form-item label="期望入住日期">
          <el-date-picker
            v-model="form.expectedDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择期望入住日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="补充说明" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交申请</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.card-title {
  font-weight: 600;
  color: var(--primary);
}
</style>
