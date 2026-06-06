<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="公告类型">
            <el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 150px">
              <el-option label="普通" value="NORMAL" />
              <el-option label="重要" value="IMPORTANT" />
              <el-option label="紧急" value="URGENT" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="草稿" :value="0" />
              <el-option label="已发布" :value="1" />
              <el-option label="已下架" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" @click="handleAdd">新增公告</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="scope">
            <el-tag :type="getTypeTag(scope.row.type)">
              {{ getTypeName(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusTag(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">查看</el-button>
            <el-button type="warning" link @click="handleEdit(scope.row)" :disabled="scope.row.status === 1">编辑</el-button>
            <el-button type="success" link @click="handlePublish(scope.row)" v-if="scope.row.status !== 1">发布</el-button>
            <el-button type="info" link @click="handleWithdraw(scope.row)" v-if="scope.row.status === 1">下架</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        :current-page="currentPage"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="700px" :close-on-click-modal="false">
      <el-form :model="announcementForm" :rules="rules" ref="announcementRef" label-width="80px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="公告类型" prop="type">
          <el-select v-model="announcementForm.type" style="width: 100%">
            <el-option label="普通" value="NORMAL" />
            <el-option label="重要" value="IMPORTANT" />
            <el-option label="紧急" value="URGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-input-number v-model="announcementForm.priority" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="announcementForm.status">
            <el-radio :value="0">存为草稿</el-radio>
            <el-radio :value="1">立即发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="过期时间" prop="expireTime">
          <el-date-picker
            v-model="announcementForm.expireTime"
            type="datetime"
            placeholder="选择过期时间（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="announcementForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入公告内容"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="公告详情" v-model="viewDialogVisible" width="700px">
      <div v-if="currentAnnouncement">
        <div class="detail-header">
          <h2>{{ currentAnnouncement.title }}</h2>
          <div class="detail-meta">
            <el-tag :type="getTypeTag(currentAnnouncement.type)">
              {{ getTypeName(currentAnnouncement.type) }}
            </el-tag>
            <span>优先级：{{ currentAnnouncement.priority }}</span>
            <span>发布人：{{ currentAnnouncement.publisherName }}</span>
            <span>发布时间：{{ formatDateTime(currentAnnouncement.publishTime) }}</span>
          </div>
        </div>
        <div class="detail-content">
          <p style="white-space: pre-wrap">{{ currentAnnouncement.content }}</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const searchForm = reactive({
  type: '',
  status: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/announcements/page', {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        type: searchForm.type || undefined,
        status: searchForm.status !== '' ? searchForm.status : undefined
      }
    })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  const pad = (n) => n.toString().padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const getTypeName = (type) => {
  const map = { NORMAL: '普通', IMPORTANT: '重要', URGENT: '紧急' }
  return map[type] || type
}

const getTypeTag = (type) => {
  const map = { NORMAL: '', IMPORTANT: 'warning', URGENT: 'danger' }
  return map[type] || ''
}

const getStatusName = (status) => {
  const map = { 0: '草稿', 1: '已发布', 2: '已下架' }
  return map[status] || status
}

const getStatusTag = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || ''
}

const handleSearch = () => {
  currentPage.value = 1
  fetchData()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchData()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchData()
}

const dialogVisible = ref(false)
const dialogTitle = ref('新增公告')
const announcementRef = ref(null)
const announcementForm = reactive({
  id: null,
  title: '',
  content: '',
  type: 'NORMAL',
  priority: 0,
  status: 1,
  expireTime: null
})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const handleAdd = () => {
  dialogTitle.value = '新增公告'
  Object.assign(announcementForm, {
    id: null,
    title: '',
    content: '',
    type: 'NORMAL',
    priority: 0,
    status: 1,
    expireTime: null
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑公告'
  Object.assign(announcementForm, { ...row })
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!announcementRef.value) return
  await announcementRef.value.validate(async (valid) => {
    if (valid) {
      if (announcementForm.id) {
        await request.put('/announcements', announcementForm)
        ElMessage.success('更新成功')
      } else {
        await request.post('/announcements', announcementForm)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      fetchData()
    }
  })
}

const handlePublish = (row) => {
  ElMessageBox.confirm(`确定要发布公告「${row.title}」吗？发布后将通知所有用户。`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.post(`/announcements/${row.id}/publish`)
    ElMessage.success('发布成功')
    fetchData()
  }).catch(() => {})
}

const handleWithdraw = (row) => {
  ElMessageBox.confirm(`确定要下架公告「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.post(`/announcements/${row.id}/withdraw`)
    ElMessage.success('下架成功')
    fetchData()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除公告「${row.title}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/announcements/${row.id}`)
    ElMessage.success('删除成功')
    fetchData()
  }).catch(() => {})
}

const viewDialogVisible = ref(false)
const currentAnnouncement = ref(null)

const handleView = async (row) => {
  try {
    const res = await request.get(`/announcements/${row.id}`)
    currentAnnouncement.value = res.data
    viewDialogVisible.value = true
  } catch (e) {}
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.search-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  align-items: flex-end;
}

.detail-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.detail-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.detail-meta {
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
  color: #909399;
  font-size: 14px;
}

.detail-content {
  line-height: 1.8;
  color: #606266;
}
</style>
