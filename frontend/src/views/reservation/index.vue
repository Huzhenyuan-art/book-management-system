<template>
  <div class="page-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <el-icon><Tickets /></el-icon>
          <span>预约管理</span>
        </div>
      </template>

      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 150px">
              <el-option label="全部状态" :value="null" />
              <el-option label="待借阅" :value="0" />
              <el-option label="已借阅" :value="1" />
              <el-option label="已取消" :value="2" />
              <el-option label="已过期" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="reservationList" border stripe v-loading="loading">
        <el-table-column prop="id" label="预约ID" width="80" />
        <el-table-column prop="bookTitle" label="书名" min-width="150" show-overflow-tooltip />
        <el-table-column prop="bookIsbn" label="ISBN" width="140" />
        <el-table-column prop="bookAuthor" label="作者" width="120" />
        <el-table-column v-if="isAdmin" prop="nickname" label="预约用户" width="120" />
        <el-table-column prop="statusName" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusTagType(scope.row.status)" size="small">
              {{ scope.row.statusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reserveTime" label="预约时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.reserveTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.expireTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 0"
              type="danger"
              link
              @click="handleCancel(scope.row)"
            >
              取消预约
            </el-button>
            <el-button
              v-if="isAdmin && scope.row.status === 0"
              type="success"
              link
              @click="handleBorrow(scope.row)"
            >
              转为借阅
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="searchForm.current"
          v-model:page-size="searchForm.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Tickets } from '@element-plus/icons-vue'
import request from '../../utils/request'

const isAdmin = computed(() => localStorage.getItem('role') === 'ADMIN')
const loading = ref(false)
const reservationList = ref([])
const total = ref(0)

const searchForm = reactive({
  status: null,
  current: 1,
  size: 10
})

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const fetchReservations = async () => {
  loading.value = true
  try {
    const params = { ...searchForm }
    if (params.status === null || params.status === '') {
      delete params.status
    }
    const res = await request.get('/reservation/page', { params })
    reservationList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchForm.current = 1
  fetchReservations()
}

const resetSearch = () => {
  searchForm.status = null
  handleSearch()
}

const handleSizeChange = (val) => {
  searchForm.size = val
  fetchReservations()
}

const handleCurrentChange = (val) => {
  searchForm.current = val
  fetchReservations()
}

const handleCancel = (row) => {
  ElMessageBox.confirm(`确定要取消《${row.bookTitle}》的预约吗？`, '取消确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.post(`/reservation/cancel/${row.id}`)
      ElMessage.success('取消成功')
      fetchReservations()
    } catch (error) {
      // 错误信息由后端返回
    }
  }).catch(() => {})
}

const handleBorrow = (row) => {
  ElMessageBox.confirm(`确定将《${row.bookTitle}》的预约转为借阅吗？`, '转为借阅', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request.post(`/reservation/borrow/${row.id}`)
      ElMessage.success('转为借阅成功')
      fetchReservations()
    } catch (error) {
      // 错误信息由后端返回
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchReservations()
})
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.search-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
