<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="user-card">
          <div class="user-avatar-section">
            <el-avatar :size="100" :src="avatarUrl">{{ nickname.charAt(0) }}</el-avatar>
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :http-request="uploadAvatar"
              accept="image/*"
            >
              <el-button type="primary" size="small" class="upload-btn">
                <el-icon><Camera /></el-icon>
                更换头像
              </el-button>
            </el-upload>
            <h2 class="user-name">{{ nickname }}</h2>
            <p class="user-role">{{ roleText }}</p>
          </div>
          <el-divider />
          <div class="user-info-list">
            <div class="info-item">
              <span class="label">用户名</span>
              <span class="value">{{ username }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱</span>
              <span class="value">{{ email || '未设置' }}</span>
            </div>
            <div class="info-item">
              <span class="label">电话</span>
              <span class="value">{{ phone || '未设置' }}</span>
            </div>
            <div class="info-item">
              <span class="label">当前积分</span>
              <span class="value points">{{ pointsInfo.currentPoints }} 积分</span>
            </div>
            <div class="info-item">
              <span class="label">当前等级</span>
              <span class="value level">{{ pointsInfo.levelName }}</span>
            </div>
          </div>
        </el-card>

        <el-card class="level-card" v-if="pointsInfo.levelName">
          <template #header>
            <div class="card-header">
              <el-icon><Trophy /></el-icon>
              <span>等级特权</span>
            </div>
          </template>
          <div class="level-info">
            <div class="current-level">
              <div class="level-badge">
                <el-icon size="32"><Medal /></el-icon>
              </div>
              <div class="level-detail">
                <h3>{{ pointsInfo.levelName }}</h3>
                <p>{{ pointsInfo.levelDescription || '暂无描述' }}</p>
              </div>
            </div>
            <el-progress
              v-if="pointsInfo.nextLevelName !== '已达最高等级'"
              :percentage="progressPercentage"
              :stroke-width="12"
              :show-text="false"
              class="level-progress"
            />
            <div class="progress-info" v-if="pointsInfo.nextLevelName !== '已达最高等级'">
              <span>距离 {{ pointsInfo.nextLevelName }}</span>
              <span class="points-needed">还需 {{ pointsInfo.pointsToNextLevel }} 积分</span>
            </div>
            <div class="max-level" v-else>
              <el-icon size="20" color="#E6A23C"><Star /></el-icon>
              <span>恭喜您已达到最高等级！</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="edit-card">
          <template #header>
            <div class="card-header">
              <el-icon><Edit /></el-icon>
              <span>编辑个人资料</span>
            </div>
          </template>
          <el-form :model="profileForm" :rules="rules" ref="profileFormRef" label-width="80px">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="电话" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入电话号码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="logs-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <el-icon><List /></el-icon>
              <span>积分变动记录</span>
              <el-select
                v-model="logType"
                placeholder="全部类型"
                style="width: 120px; margin-left: auto"
                @change="loadPointsLog"
              >
                <el-option label="全部类型" value="" />
                <el-option label="借阅奖励" value="BORROW" />
                <el-option label="归还奖励" value="RETURN" />
                <el-option label="评价奖励" value="REVIEW" />
                <el-option label="处罚扣除" value="PUNISH" />
                <el-option label="系统调整" value="SYSTEM" />
              </el-select>
            </div>
          </template>
          <el-table :data="pointsLog" v-loading="loading" style="width: 100%">
            <el-table-column prop="createTime" label="时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)" size="small">
                  {{ getTypeText(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="points" label="变动积分" width="120">
              <template #default="{ row }">
                <span :class="row.points > 0 ? 'points-add' : 'points-sub'">
                  {{ row.points > 0 ? '+' : '' }}{{ row.points }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="source" label="来源说明" />
            <el-table-column prop="balance" label="变动后余额" width="120" />
            <el-table-column prop="operator" label="操作人" width="100" />
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../../utils/request'
import { ElMessage } from 'element-plus'
import { Medal, Trophy, Star, List, Camera, Edit } from '@element-plus/icons-vue'

const nickname = ref(localStorage.getItem('nickname') || '')
const username = ref(localStorage.getItem('username') || '')
const role = ref(localStorage.getItem('role') || 'USER')
const userId = ref(parseInt(localStorage.getItem('userId') || '0'))
const email = ref('')
const phone = ref('')
const avatar = ref('')

const saving = ref(false)
const profileFormRef = ref(null)
const profileForm = ref({
  nickname: '',
  email: '',
  phone: ''
})

const rules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const pointsInfo = ref({
  currentPoints: 0,
  levelName: '',
  levelDescription: '',
  nextLevelName: '',
  pointsToNextLevel: 0,
  nextLevelPoints: 0
})

const pointsLog = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const logType = ref('')

const roleText = computed(() => {
  return role.value === 'ADMIN' ? '系统管理员' : '普通用户'
})

const avatarUrl = computed(() => {
  if (avatar.value) {
    return avatar.value.startsWith('http') ? avatar.value : '/api' + avatar.value
  }
  return ''
})

const progressPercentage = computed(() => {
  if (!pointsInfo.value.nextLevelPoints || !pointsInfo.value.levelName) return 0
  const currentMin = getLevelMinPoints(pointsInfo.value.levelName)
  const totalRange = pointsInfo.value.nextLevelPoints - currentMin
  const currentProgress = pointsInfo.value.currentPoints - currentMin
  return Math.min(100, Math.round((currentProgress / totalRange) * 100))
})

const getLevelMinPoints = (levelName) => {
  const levelMap = {
    '青铜会员': 0,
    '白银会员': 100,
    '黄金会员': 500,
    '铂金会员': 1000,
    '钻石会员': 3000,
    '至尊会员': 10000
  }
  return levelMap[levelName] || 0
}

const getTypeText = (type) => {
  const typeMap = {
    'BORROW': '借阅奖励',
    'RETURN': '归还奖励',
    'REVIEW': '评价奖励',
    'PUNISH': '处罚扣除',
    'SYSTEM': '系统调整'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type) => {
  const typeMap = {
    'BORROW': 'success',
    'RETURN': 'primary',
    'REVIEW': 'warning',
    'PUNISH': 'danger',
    'SYSTEM': 'info'
  }
  return typeMap[type] || 'info'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadProfile = async () => {
  try {
    const res = await request.get('/profile')
    const user = res.data
    nickname.value = user.nickname || ''
    email.value = user.email || ''
    phone.value = user.phone || ''
    avatar.value = user.avatar || ''
    profileForm.value = {
      nickname: user.nickname || '',
      email: user.email || '',
      phone: user.phone || ''
    }
    localStorage.setItem('nickname', user.nickname || '')
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  }
}

const saveProfile = async () => {
  if (!profileFormRef.value) return
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      saving.value = true
      try {
        await request.put('/profile', profileForm.value)
        ElMessage.success('保存成功')
        nickname.value = profileForm.value.nickname
        email.value = profileForm.value.email
        phone.value = profileForm.value.phone
        localStorage.setItem('nickname', profileForm.value.nickname || '')
        refreshLocalStorage()
      } catch (error) {
        ElMessage.error('保存失败')
      } finally {
        saving.value = false
      }
    }
  })
}

const resetForm = () => {
  profileForm.value = {
    nickname: nickname.value,
    email: email.value,
    phone: phone.value
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const uploadAvatar = async (options) => {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const res = await request.post('/profile/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    avatar.value = res.data
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

const loadPointsInfo = async () => {
  try {
    const res = await request.get(`/user-points/${userId.value}/info`)
    pointsInfo.value = res.data
    localStorage.setItem('points', res.data.currentPoints)
    localStorage.setItem('levelName', res.data.levelName)
    localStorage.setItem('levelCode', res.data.levelCode)
  } catch (error) {
    ElMessage.error('获取积分信息失败')
  }
}

const loadPointsLog = async () => {
  loading.value = true
  try {
    const res = await request.get(`/user-points/${userId.value}/log`, {
      params: {
        current: currentPage.value,
        size: pageSize.value,
        type: logType.value
      }
    })
    pointsLog.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取积分记录失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadPointsLog()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadPointsLog()
}

const refreshLocalStorage = () => {
  const event = new CustomEvent('userInfoUpdated')
  window.dispatchEvent(event)
}

onMounted(() => {
  loadProfile()
  loadPointsInfo()
  loadPointsLog()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.user-card {
  margin-bottom: 20px;
}

.user-avatar-section {
  text-align: center;
  padding: 20px 0;
}

.user-avatar-section .el-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 12px;
}

.avatar-uploader {
  margin-bottom: 12px;
}

.upload-btn {
  font-size: 12px;
}

.user-name {
  margin: 12px 0 4px;
  font-size: 20px;
  color: #303133;
}

.user-role {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.user-info-list {
  padding: 0 10px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #909399;
  font-size: 14px;
}

.info-item .value {
  color: #303133;
  font-weight: 500;
}

.info-item .value.points {
  color: #f5576c;
}

.info-item .value.level {
  color: #667eea;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.level-info {
  padding: 10px 0;
}

.current-level {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.level-badge {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.level-detail h3 {
  margin: 0 0 4px;
  font-size: 18px;
  color: #303133;
}

.level-detail p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

.level-progress {
  margin-bottom: 8px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #909399;
}

.progress-info .points-needed {
  color: #f5576c;
  font-weight: 500;
}

.max-level {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #E6A23C;
  font-weight: 500;
  padding: 10px 0;
}

.edit-card {
  min-height: 300px;
}

.logs-card {
  min-height: 400px;
}

.points-add {
  color: #67C23A;
  font-weight: 500;
}

.points-sub {
  color: #F56C6C;
  font-weight: 500;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
