<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="page-header">
        <div class="filter-bar">
          <el-radio-group v-model="filterType" @change="handleFilterChange">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="unread">未读</el-radio-button>
            <el-radio-button value="ANNOUNCEMENT">系统公告</el-radio-button>
            <el-radio-button value="BORROW_DUE">到期提醒</el-radio-button>
            <el-radio-button value="RESERVATION_SUCCESS">预约通知</el-radio-button>
            <el-radio-button value="BORROW_SUCCESS">借阅通知</el-radio-button>
          </el-radio-group>
        </div>
        <div class="action-bar">
          <el-button type="primary" plain @click="handleMarkAllRead" :disabled="unreadCount === 0">
            全部已读
          </el-button>
        </div>
      </div>

      <div class="notification-list" v-loading="loading">
        <div
          v-for="item in notificationList"
          :key="item.id"
          class="notification-item"
          :class="{ 'is-unread': item.isRead === 0 }"
          @click="handleItemClick(item)"
        >
          <div class="notification-icon">
            <el-icon :size="24" :color="getIconColor(item.type)">
              <component :is="getIcon(item.type)" />
            </el-icon>
          </div>
          <div class="notification-content">
            <div class="notification-header">
              <span class="notification-title">{{ item.title }}</span>
              <span class="notification-time">{{ formatDateTime(item.createTime) }}</span>
            </div>
            <div class="notification-body">{{ item.content }}</div>
            <div class="notification-footer">
              <el-tag size="small" :type="getTypeTag(item.type)">{{ item.typeName }}</el-tag>
              <span v-if="item.bookTitle" class="related-book">
                相关图书：{{ item.bookTitle }}
              </span>
            </div>
          </div>
          <div class="notification-status">
            <span v-if="item.isRead === 0" class="unread-dot"></span>
          </div>
        </div>

        <el-empty v-if="notificationList.length === 0 && !loading" description="暂无通知消息" />

        <el-pagination
          v-if="total > 0"
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handleCurrentChange"
          style="margin-top: 20px; justify-content: center"
        />
      </div>
    </el-card>

    <el-dialog title="消息详情" v-model="detailDialogVisible" width="600px">
      <div v-if="currentNotification">
        <div class="detail-header">
          <h3>{{ currentNotification.title }}</h3>
          <div class="detail-meta">
            <el-tag :type="getTypeTag(currentNotification.type)">
              {{ currentNotification.typeName }}
            </el-tag>
            <span>{{ formatDateTime(currentNotification.createTime) }}</span>
          </div>
        </div>
        <div class="detail-content">
          <p style="white-space: pre-wrap">{{ currentNotification.content }}</p>
        </div>
        <div v-if="currentNotification.bookTitle" class="detail-related">
          <el-divider content-position="left">相关图书</el-divider>
          <div class="book-info">
            <el-image
              v-if="currentNotification.bookCoverUrl"
              :src="currentNotification.bookCoverUrl"
              fit="cover"
              class="book-cover"
            />
            <div class="book-meta">
              <strong>{{ currentNotification.bookTitle }}</strong>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关 闭</el-button>
        <el-button
          v-if="currentNotification && currentNotification.isRead === 0"
          type="primary"
          @click="handleMarkRead(currentNotification)"
        >
          标记已读
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell,
  Notification,
  Warning,
  SuccessFilled,
  Reading,
  InfoFilled
} from '@element-plus/icons-vue'
import request from '../../utils/request'

const loading = ref(false)
const notificationList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const unreadCount = ref(0)
const filterType = ref('')

const isReadFilter = computed(() => {
  return filterType.value === 'unread' ? 0 : null
})

const typeFilter = computed(() => {
  return filterType.value === 'unread' || filterType.value === '' ? '' : filterType.value
})

const fetchNotifications = async () => {
  loading.value = true
  try {
    const res = await request.get('/notifications/page', {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        isRead: isReadFilter.value,
        type: typeFilter.value || undefined
      }
    })
    notificationList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const fetchUnreadCount = async () => {
  try {
    const res = await request.get('/notifications/unread-count')
    unreadCount.value = res.data.unreadCount
  } catch (e) {}
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  const pad = (n) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const getIcon = (type) => {
  const map = {
    ANNOUNCEMENT: Notification,
    BORROW_DUE: Warning,
    RESERVATION_SUCCESS: SuccessFilled,
    BORROW_SUCCESS: Reading,
    RETURN_SUCCESS: SuccessFilled,
    OVERDUE: Warning,
    SYSTEM: InfoFilled
  }
  return map[type] || Bell
}

const getIconColor = (type) => {
  const map = {
    ANNOUNCEMENT: '#409EFF',
    BORROW_DUE: '#E6A23C',
    RESERVATION_SUCCESS: '#67C23A',
    BORROW_SUCCESS: '#409EFF',
    RETURN_SUCCESS: '#67C23A',
    OVERDUE: '#F56C6C',
    SYSTEM: '#909399'
  }
  return map[type] || '#909399'
}

const getTypeTag = (type) => {
  const map = {
    ANNOUNCEMENT: 'primary',
    BORROW_DUE: 'warning',
    RESERVATION_SUCCESS: 'success',
    BORROW_SUCCESS: 'primary',
    RETURN_SUCCESS: 'success',
    OVERDUE: 'danger',
    SYSTEM: 'info'
  }
  return map[type] || 'info'
}

const handleFilterChange = () => {
  currentPage.value = 1
  fetchNotifications()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchNotifications()
}

const detailDialogVisible = ref(false)
const currentNotification = ref(null)

const handleItemClick = (item) => {
  currentNotification.value = { ...item }
  detailDialogVisible.value = true
  if (item.isRead === 0) {
    markAsRead(item.id)
  }
}

const markAsRead = async (id) => {
  try {
    await request.post(`/notifications/${id}/read`)
    const item = notificationList.value.find(n => n.id === id)
    if (item) {
      item.isRead = 1
    }
    fetchUnreadCount()
  } catch (e) {}
}

const handleMarkRead = (item) => {
  markAsRead(item.id)
  if (currentNotification.value) {
    currentNotification.value.isRead = 1
  }
  ElMessage.success('已标记为已读')
}

const handleMarkAllRead = () => {
  ElMessageBox.confirm('确定要将所有未读消息标记为已读吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.post('/notifications/read-all')
    ElMessage.success('已全部标记为已读')
    notificationList.value.forEach(item => {
      item.isRead = 1
    })
    fetchUnreadCount()
  }).catch(() => {})
}

onMounted(() => {
  fetchNotifications()
  fetchUnreadCount()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.filter-bar {
  flex: 1;
}

.notification-list {
  min-height: 400px;
}

.notification-item {
  display: flex;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
  position: relative;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.is-unread {
  background-color: #f0f9ff;
}

.notification-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notification-title {
  font-weight: 500;
  color: #303133;
  font-size: 15px;
}

.is-unread .notification-title {
  font-weight: 600;
}

.notification-time {
  color: #909399;
  font-size: 12px;
  flex-shrink: 0;
  margin-left: 10px;
}

.notification-body {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notification-footer {
  display: flex;
  align-items: center;
  gap: 15px;
}

.related-book {
  color: #909399;
  font-size: 12px;
}

.notification-status {
  width: 20px;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  margin-left: 10px;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #f56c6c;
  margin-top: 6px;
}

.detail-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.detail-header h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.detail-meta {
  display: flex;
  gap: 15px;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}

.detail-content {
  line-height: 1.8;
  color: #606266;
}

.book-info {
  display: flex;
  gap: 15px;
  align-items: center;
}

.book-cover {
  width: 60px;
  height: 80px;
  border-radius: 4px;
}

.book-meta {
  color: #606266;
}
</style>
