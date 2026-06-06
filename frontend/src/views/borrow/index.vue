<template>
  <div class="page-container">
    <el-alert
      v-if="overdueCount > 0"
      :title="`您有 ${overdueCount} 本图书已逾期，请尽快归还！`"
      type="error"
      show-icon
      :closable="false"
      style="margin-bottom: 16px"
    />
    <el-alert
      v-if="expiringRecords.length > 0"
      :title="`您有 ${expiringRecords.length} 本图书即将到期`"
      type="warning"
      show-icon
      style="margin-bottom: 16px"
    >
      <template #default>
        <div v-for="record in expiringRecords" :key="record.id" class="expiring-item">
          <span>图书ID: {{ record.bookId }} - 剩余 {{ getRemainingDays(record.dueTime) }} 天</span>
        </div>
      </template>
    </el-alert>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>借阅记录</span>
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="全部" name="all" />
            <el-tab-pane label="借阅中" name="borrowing" />
            <el-tab-pane label="已逾期" name="overdue" />
            <el-tab-pane label="已归还" name="returned" />
          </el-tabs>
        </div>
      </template>

      <el-table :data="recordList" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="记录ID" width="80" />
        <el-table-column prop="bookId" label="图书ID" width="80" />
        <el-table-column prop="borrowTime" label="借阅时间" min-width="160" />
        <el-table-column prop="dueTime" label="应还时间" min-width="160">
          <template #default="scope">
            <span :class="{ 'overdue-text': isOverdue(scope.row) }">
              {{ scope.row.dueTime || '-' }}
            </span>
            <el-tag
              v-if="isOverdue(scope.row) && scope.row.status === 0"
              type="danger"
              size="small"
              style="margin-left: 8px"
            >
              逾期{{ getOverdueDays(scope.row) }}天
            </el-tag>
            <el-tag
              v-else-if="isExpiringSoon(scope.row) && scope.row.status === 0"
              type="warning"
              size="small"
              style="margin-left: 8px"
            >
              剩{{ getRemainingDays(scope.row.dueTime) }}天
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="returnTime" label="归还时间" min-width="160">
          <template #default="scope">
            {{ scope.row.returnTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row)">
              {{ getStatusLabel(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="120">
          <template #default="scope">
            <el-rate v-if="scope.row.rating" v-model="scope.row.rating" disabled show-score text-color="#ff9900" size="small" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="review" label="评价" min-width="150" :show-overflow-tooltip="true">
          <template #default="scope">
            {{ scope.row.review || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="renewCount" label="续借次数" width="100">
          <template #default="scope">
            {{ scope.row.renewCount || 0 }}/2
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 0"
              type="warning"
              link
              @click="handleRenew(scope.row)"
              :disabled="(scope.row.renewCount || 0) >= 2"
            >
              续借
            </el-button>
            <el-button v-if="scope.row.status === 0" type="primary" link @click="handleReturn(scope.row)">归还</el-button>
            <el-button v-if="scope.row.status === 1 && !scope.row.rating" type="success" link @click="handleReview(scope.row)">评价</el-button>
            <el-button v-if="scope.row.status === 1 && scope.row.rating" type="info" link @click="handleViewReview(scope.row)">查看</el-button>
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

    <el-dialog v-model="reviewDialogVisible" title="评价图书" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input
            v-model="reviewForm.review"
            type="textarea"
            :rows="4"
            placeholder="请输入您的评价（可选）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="submitting">提交评价</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="查看评价" width="500px">
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="currentReview.rating" disabled show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="评价">
          <el-input
            v-model="currentReview.review"
            type="textarea"
            :rows="4"
            disabled
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const recordList = ref([])
const total = ref(0)
const reviewDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const submitting = ref(false)
const currentRecordId = ref(null)
const currentReview = reactive({ rating: 0, review: '' })
const overdueCount = ref(0)
const expiringRecords = ref([])
const activeTab = ref('all')

const searchForm = reactive({
  current: 1,
  size: 10
})

const reviewForm = reactive({
  rating: 5,
  review: ''
})

const fetchRecords = async () => {
  loading.value = true
  try {
    let url = '/borrow/page'
    if (activeTab.value === 'overdue') {
      url = '/borrow/overdue'
    }
    const res = await request.get(url, { params: searchForm })
    recordList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchOverdueCount = async () => {
  try {
    const res = await request.get('/borrow/overdue/count')
    overdueCount.value = res.data.overdueCount
  } catch (e) {
    console.error('获取逾期数量失败', e)
  }
}

const fetchExpiringRecords = async () => {
  try {
    const res = await request.get('/borrow/expiring', { params: { days: 7 } })
    expiringRecords.value = res.data
  } catch (e) {
    console.error('获取即将到期记录失败', e)
  }
}

const isOverdue = (record) => {
  if (!record.dueTime || record.status !== 0) return false
  return new Date(record.dueTime) < new Date()
}

const isExpiringSoon = (record) => {
  if (!record.dueTime || record.status !== 0) return false
  const dueDate = new Date(record.dueTime)
  const now = new Date()
  const sevenDaysLater = new Date()
  sevenDaysLater.setDate(now.getDate() + 7)
  return dueDate >= now && dueDate <= sevenDaysLater
}

const getOverdueDays = (record) => {
  if (!record.dueTime) return 0
  const dueDate = new Date(record.dueTime)
  const now = new Date()
  const diffTime = now - dueDate
  return Math.max(0, Math.ceil(diffTime / (1000 * 60 * 60 * 24)))
}

const getRemainingDays = (dueTime) => {
  if (!dueTime) return 0
  const dueDate = new Date(dueTime)
  const now = new Date()
  const diffTime = dueDate - now
  return Math.max(0, Math.ceil(diffTime / (1000 * 60 * 60 * 24)))
}

const getStatusType = (record) => {
  if (record.status === 0 && isOverdue(record)) {
    return 'danger'
  }
  switch (record.status) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'danger'
    default: return 'info'
  }
}

const getStatusLabel = (record) => {
  if (record.status === 0 && isOverdue(record)) {
    return '已逾期'
  }
  switch (record.status) {
    case 0: return '借阅中'
    case 1: return '已归还'
    case 2: return '已逾期'
    default: return '未知'
  }
}

const handleTabChange = () => {
  searchForm.current = 1
  fetchRecords()
}

const handleSizeChange = (val) => {
  searchForm.size = val
  fetchRecords()
}

const handleCurrentChange = (val) => {
  searchForm.current = val
  fetchRecords()
}

const handleReturn = (row) => {
  ElMessageBox.confirm(`确定要归还该图书吗？`, '归还确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    await request.post(`/borrow/return/${row.id}`)
    ElMessage.success('归还成功')
    fetchRecords()
  }).catch(() => {})
}

const handleRenew = (row) => {
  ElMessageBox.confirm(`确定要续借该图书吗？\n当前续借次数：${row.renewCount || 0}/2`, '续借确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.post(`/borrow/renew/${row.id}`)
    ElMessage.success('续借成功')
    fetchRecords()
  }).catch(() => {})
}

const handleReview = (row) => {
  currentRecordId.value = row.id
  reviewForm.rating = 5
  reviewForm.review = ''
  reviewDialogVisible.value = true
}

const handleViewReview = (row) => {
  currentReview.rating = row.rating
  currentReview.review = row.review || '暂无评价'
  viewDialogVisible.value = true
}

const submitReview = async () => {
  if (!reviewForm.rating) {
    ElMessage.warning('请选择评分')
    return
  }
  submitting.value = true
  try {
    await request.post(`/borrow/review/${currentRecordId.value}`, {
      rating: reviewForm.rating,
      review: reviewForm.review
    })
    ElMessage.success('评价成功')
    reviewDialogVisible.value = false
    fetchRecords()
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchRecords()
  fetchOverdueCount()
  fetchExpiringRecords()
})
</script>

<style scoped>
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.overdue-text {
  color: #f56c6c;
  font-weight: bold;
}

.expiring-item {
  padding: 4px 0;
  font-size: 13px;
}
</style>
