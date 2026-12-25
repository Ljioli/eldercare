<script setup>
// 首页（占位）：仅展示欢迎信息，业务看板后续实现
</script>

<template>
  <div class="dashboard">
    <el-card shadow="never" class="welcome-card">
      <div class="welcome">
        <h2>欢迎使用养老院综合服务系统</h2>
        <p>当前为项目骨架阶段（模块 0），业务功能将在后续模块中逐步实现。</p>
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
</style>
