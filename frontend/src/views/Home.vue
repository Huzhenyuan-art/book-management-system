<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon book-icon"><el-icon><Notebook /></el-icon></div>
          <div class="stats-info">
            <div class="stats-label">图书总数</div>
            <div class="stats-value">{{ stats.bookCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon user-icon"><el-icon><User /></el-icon></div>
          <div class="stats-info">
            <div class="stats-label">注册用户</div>
            <div class="stats-value">{{ stats.userCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon borrow-icon"><el-icon><List /></el-icon></div>
          <div class="stats-info">
            <div class="stats-label">借阅记录</div>
            <div class="stats-value">{{ stats.borrowCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon active-icon"><el-icon><Calendar /></el-icon></div>
          <div class="stats-info">
            <div class="stats-label">当前借出</div>
            <div class="stats-value">{{ stats.activeBorrowCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="welcome-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>系统公告</span>
        </div>
      </template>
      <div class="welcome-content">
        <h3>欢迎使用图书管理系统</h3>
        <p>这是一个基于 Vue 3 + Spring Boot 的现代化图书管理解决方案。</p>
        <p>您可以在左侧菜单进行图书查询、借阅管理等操作。</p>
        <el-timeline>
          <el-timeline-item timestamp="2026-02-25" placement="top">
            <el-card>
              <h4>系统上线</h4>
              <p>图书管理系统正式上线运行，欢迎使用！</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'

const stats = ref({})

const fetchStats = async () => {
  try {
    const res = await request.get('/stats/overview')
    stats.value = res.data
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.stats-card {
  display: flex;
  align-items: center;
  padding: 10px;
  margin-bottom: 20px;
}

:deep(.el-card__body) {
  display: flex;
  align-items: center;
  width: 100%;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  margin-right: 20px;
}

.book-icon { background-color: #e6f7ff; color: #1890ff; }
.user-icon { background-color: #f6ffed; color: #52c41a; }
.borrow-icon { background-color: #fff7e6; color: #faad14; }
.active-icon { background-color: #fff1f0; color: #ff4d4f; }

.stats-info {
  flex: 1;
}

.stats-label {
  font-size: 14px;
  color: #8c8c8c;
  margin-bottom: 4px;
}

.stats-value {
  font-size: 24px;
  font-weight: bold;
  color: #262626;
}

.welcome-card {
  margin-top: 10px;
}

.welcome-content h3 {
  margin-top: 0;
}
</style>
