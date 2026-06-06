<template>
  <div class="login-wrapper">
    <div class="login-left">
      <div class="brand-info">
        <div class="logo-circle">
          <el-icon size="40"><Management /></el-icon>
        </div>
        <h1>图书管理系统</h1>
        <p class="description">高效、便捷的数字化图书资源协作平台</p>
        <div class="features">
          <div class="feature-item">
            <el-icon><Collection /></el-icon>
            <span>极致的藏书管理体验</span>
          </div>
          <div class="feature-item">
            <el-icon><User /></el-icon>
            <span>多角色精细化权限管控</span>
          </div>
          <div class="feature-item">
            <el-icon><DataLine /></el-icon>
            <span>实时数据可视化看板</span>
          </div>
        </div>
      </div>
    </div>
    <div class="login-right">
      <div class="login-box">
        <div class="login-header">
          <h2>账号登录</h2>
          <p>请输入您的凭证以访问系统</p>
        </div>
        <el-form :model="loginForm" :rules="rules" ref="loginRef" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input 
              v-model="loginForm.username" 
              placeholder="请输入用户名" 
              prefix-icon="User"
              size="large"
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input 
              v-model="loginForm.password" 
              type="password" 
              placeholder="请输入密码" 
              prefix-icon="Lock" 
              show-password 
              size="large"
              @keyup.enter="handleLogin" 
            />
          </el-form-item>

          <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
            立即登录
          </el-button>
        </el-form>
      </div>
      <div class="login-footer">
        <p>© 2026 图书管理系统 - 让阅读触手可及</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { Management, Collection, User, Lock, DataLine } from '@element-plus/icons-vue'

const router = useRouter()
const loginRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginRef.value) return
  await loginRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await request.post('/auth/login', loginForm)
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('username', res.data.username)
        localStorage.setItem('nickname', res.data.nickname)
        localStorage.setItem('role', res.data.role)
        localStorage.setItem('userId', res.data.userId)
        localStorage.setItem('points', res.data.points)
        localStorage.setItem('levelId', res.data.levelId)
        localStorage.setItem('levelName', res.data.levelName)
        localStorage.setItem('levelCode', res.data.levelCode)
        ElMessage.success('登录成功')
        router.push('/')
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-wrapper {
  height: 100vh;
  width: 100vw;
  display: flex;
  overflow: hidden;
  background-color: #f5f7fa;
}

.login-left {
  flex: 1.2;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
}

.login-left::before {
  content: "";
  position: absolute;
  top: -10%;
  right: -10%;
  width: 300px;
  height: 300px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 50%;
}

.login-left::after {
  content: "";
  position: absolute;
  bottom: -5%;
  left: -5%;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 50%;
}

.brand-info {
  color: #fff;
  max-width: 480px;
  z-index: 1;
}

.logo-circle {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
  backdrop-filter: blur(10px);
}

.brand-info h1 {
  font-size: 42px;
  margin: 0 0 16px;
  font-weight: 700;
  letter-spacing: 2px;
}

.brand-info .description {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 48px;
  line-height: 1.6;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
}

.feature-item .el-icon {
  font-size: 20px;
  color: #409EFF;
}

.login-right {
  flex: 1;
  background-color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-box {
  width: 100%;
  max-width: 400px;
}

.login-header {
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 28px;
  color: #303133;
  margin: 0 0 8px;
  font-weight: 600;
}

.login-header p {
  color: #909399;
  font-size: 15px;
}

.login-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.login-footer {
  margin-top: 80px;
  color: #c0c4cc;
  font-size: 13px;
}

@media screen and (max-width: 992px) {
  .login-left {
    display: none;
  }
  .login-wrapper {
    background-color: #fff;
  }
}
</style>
