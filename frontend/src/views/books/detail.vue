<template>
  <div class="page-container">
    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="10" animated />
    </div>
    <div v-else-if="book">
      <el-card shadow="never" class="detail-card">
        <el-page-header @back="goBack" content="图书详情" class="page-header" />
        <div class="book-detail">
          <div class="book-cover">
            <div class="cover-placeholder">
              <el-icon :size="120"><Reading /></el-icon>
            </div>
          </div>
          <div class="book-info">
            <h2 class="book-title">{{ book.title }}</h2>
            <div class="book-meta">
              <el-tag size="small" type="success">{{ categoryName }}</el-tag>
              <span class="meta-item">
                <el-icon><User /></el-icon>
                {{ book.author }}
              </span>
              <span class="meta-item">
                <el-icon><OfficeBuilding /></el-icon>
                {{ book.publisher || '未知' }}
              </span>
              <span class="meta-item">
                <el-icon><Calendar /></el-icon>
                {{ book.publishDate || '未知' }}
              </span>
            </div>
            <div class="book-isbn">
              <span class="label">ISBN：</span>{{ book.isbn }}
              <span class="label" style="margin-left: 20px;">条码：</span>{{ book.barcode }}
            </div>
            <div class="book-stock">
              <span class="stock-label">库存：</span>
              <span :class="['stock-value', book.stock > 0 ? 'in-stock' : 'out-of-stock']">
                {{ book.stock > 0 ? `可借 ${book.stock} 本` : '暂无库存' }}
              </span>
            </div>
            <div class="book-description">
              <h4>内容简介</h4>
              <p>{{ book.description || '暂无简介' }}</p>
            </div>
            <div class="book-actions">
              <el-button type="primary" size="large" @click="handleBorrow" :disabled="book.stock <= 0">
                <el-icon><Notebook /></el-icon>
                借阅图书
              </el-button>
              <el-button type="warning" size="large" @click="handleReserve">
                <el-icon><Tickets /></el-icon>
                预约图书
              </el-button>
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="never" class="recommend-card" v-if="recommendations.length > 0">
        <template #header>
          <div class="card-header">
            <el-icon><Star /></el-icon>
            <span>相关推荐</span>
            <span class="header-tip">基于本书分类和您的浏览历史</span>
          </div>
        </template>
        <div class="recommend-list">
          <div
            v-for="item in recommendations"
            :key="item.id"
            class="recommend-item"
            @click="goToBookDetail(item.id)"
          >
            <div class="recommend-cover">
              <el-icon :size="60"><Reading /></el-icon>
            </div>
            <div class="recommend-info">
              <h4 class="recommend-title" :title="item.title">{{ item.title }}</h4>
              <p class="recommend-author">{{ item.author }}</p>
              <el-tag size="mini" :type="getRecommendTagType(item.recommendReason)">
                {{ item.recommendReason }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-card>

      <el-card shadow="never" class="history-card" v-if="browseHistory.length > 0">
        <template #header>
          <div class="card-header">
            <el-icon><Clock /></el-icon>
            <span>浏览历史</span>
            <el-button type="danger" link size="small" @click="clearHistory">清空历史</el-button>
          </div>
        </template>
        <div class="history-list">
          <div
            v-for="item in browseHistory"
            :key="item.id"
            class="history-item"
            @click="goToBookDetail(item.id)"
          >
            <el-icon><Document /></el-icon>
            <span class="history-title">{{ item.title }}</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, User, OfficeBuilding, Calendar, Notebook, Tickets, Star, Clock, Document } from '@element-plus/icons-vue'
import request from '../../utils/request'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const book = ref(null)
const recommendations = ref([])
const allCategories = ref([])
const browseHistory = ref([])

const categoryName = computed(() => {
  if (!book.value || !book.value.categoryId) return '未分类'
  const cat = allCategories.value.find(c => c.id === book.value.categoryId)
  return cat ? cat.name : '未知'
})

const getHistoryIds = () => {
  try {
    const history = JSON.parse(localStorage.getItem('browseHistory') || '[]')
    return history.map(h => h.id).join(',')
  } catch {
    return ''
  }
}

const addToHistory = (bookData) => {
  try {
    let history = JSON.parse(localStorage.getItem('browseHistory') || '[]')
    history = history.filter(h => h.id !== bookData.id)
    history.unshift({
      id: bookData.id,
      title: bookData.title,
      time: Date.now()
    })
    if (history.length > 10) {
      history = history.slice(0, 10)
    }
    localStorage.setItem('browseHistory', JSON.stringify(history))
    loadHistory()
  } catch (e) {
    console.error(e)
  }
}

const loadHistory = () => {
  try {
    browseHistory.value = JSON.parse(localStorage.getItem('browseHistory') || '[]')
  } catch {
    browseHistory.value = []
  }
}

const clearHistory = () => {
  ElMessageBox.confirm('确定要清空浏览历史吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('browseHistory')
    browseHistory.value = []
    ElMessage.success('已清空')
  }).catch(() => {})
}

const fetchCategories = async () => {
  try {
    const res = await request.get('/categories/list')
    allCategories.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const fetchBookDetail = async () => {
  const id = route.params.id
  try {
    const res = await request.get(`/books/${id}`)
    book.value = res.data
    if (book.value) {
      addToHistory(book.value)
      fetchRecommendations()
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('获取图书详情失败')
  } finally {
    loading.value = false
  }
}

const fetchRecommendations = async () => {
  try {
    const historyIds = getHistoryIds()
    const params = { limit: 6 }
    if (historyIds) {
      params.historyIds = historyIds
    }
    const res = await request.get(`/books/${book.value.id}/recommendations`, { params })
    recommendations.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const getRecommendTagType = (reason) => {
  switch (reason) {
    case '同类推荐':
      return 'success'
    case '浏览历史':
      return 'primary'
    case '热门推荐':
      return 'warning'
    default:
      return 'info'
  }
}

const goBack = () => {
  router.push('/books')
}

const goToBookDetail = (id) => {
  router.push(`/books/${id}`)
}

const handleBorrow = () => {
  ElMessageBox.confirm(`确定要借阅《${book.value.title}》吗？`, '借阅确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request.post(`/borrow/checkout/${book.value.id}`)
      ElMessage.success('借阅成功')
      fetchBookDetail()
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

const handleReserve = () => {
  ElMessageBox.confirm(`确定要预约《${book.value.title}》吗？预约成功后请及时办理借阅手续。`, '预约确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.post(`/reservation/${book.value.id}`)
      ElMessage.success('预约成功')
    } catch (e) {
      console.error(e)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadHistory()
  fetchCategories()
  fetchBookDetail()
})
</script>

<style scoped>
.loading-wrapper {
  padding: 20px;
}

.detail-card {
  margin-bottom: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.book-detail {
  display: flex;
  gap: 30px;
  padding: 20px 0;
}

.book-cover {
  flex-shrink: 0;
}

.cover-placeholder {
  width: 200px;
  height: 280px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.book-info {
  flex: 1;
}

.book-title {
  font-size: 24px;
  margin: 0 0 16px 0;
  color: #303133;
}

.book-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
  align-items: center;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #606266;
  font-size: 14px;
}

.book-isbn {
  margin-bottom: 16px;
  color: #606266;
  font-size: 14px;
}

.book-isbn .label {
  color: #909399;
}

.book-stock {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.stock-label {
  color: #606266;
  font-weight: 500;
}

.stock-value {
  font-weight: bold;
  font-size: 16px;
}

.stock-value.in-stock {
  color: #67c23a;
}

.stock-value.out-of-stock {
  color: #f56c6c;
}

.book-description {
  margin-bottom: 24px;
}

.book-description h4 {
  margin: 0 0 12px 0;
  color: #303133;
  font-size: 16px;
}

.book-description p {
  color: #606266;
  line-height: 1.8;
  margin: 0;
}

.book-actions {
  display: flex;
  gap: 12px;
}

.recommend-card,
.history-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.header-tip {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
  margin-left: auto;
}

.recommend-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.recommend-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.recommend-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
  transform: translateY(-2px);
}

.recommend-cover {
  width: 80px;
  height: 100px;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666;
  flex-shrink: 0;
}

.recommend-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.recommend-title {
  margin: 0;
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.recommend-author {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.history-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background-color: #f5f7fa;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.history-item:hover {
  background-color: #ecf5ff;
  color: #409eff;
}

.history-title {
  font-size: 14px;
  color: #606266;
  max-width: 150px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

@media (max-width: 768px) {
  .book-detail {
    flex-direction: column;
    align-items: center;
  }

  .recommend-list {
    grid-template-columns: 1fr;
  }

  .book-actions {
    flex-direction: column;
  }

  .book-actions .el-button {
    width: 100%;
  }
}
</style>
