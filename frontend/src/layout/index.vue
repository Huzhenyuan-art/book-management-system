<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="aside">
      <div class="logo">
        <el-icon size="24"><Management /></el-icon>
        <span v-show="!isCollapse">图书管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        :collapse="isCollapse"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item v-for="item in menuList" :key="item.path" :index="item.path">
          <el-icon><component :is="item.meta.icon" /></el-icon>
          <span>{{ item.meta.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute.meta.title">{{ currentRoute.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge" :max="99">
            <el-tooltip content="我的消息" placement="bottom">
              <el-icon class="notification-icon" @click="goToNotifications">
                <Bell />
              </el-icon>
            </el-tooltip>
          </el-badge>
          <div class="points-info" @click="goToProfile">
            <el-tooltip content="点击查看详情" placement="bottom">
              <span class="points-badge">
                <el-icon><Medal /></el-icon>
                <span class="level-name">{{ levelName }}</span>
              </span>
            </el-tooltip>
            <el-tooltip content="当前积分" placement="bottom">
              <span class="points-value">
                <el-icon><GoldMedal /></el-icon>
                <span>{{ points }} 积分</span>
              </span>
            </el-tooltip>
          </div>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32">{{ nickname.charAt(0) }}</el-avatar>
              <span class="nickname">{{ nickname }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main>
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Medal, GoldMedal, Bell } from '@element-plus/icons-vue'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)
const nickname = ref(localStorage.getItem('nickname') || '管理员')
const role = ref(localStorage.getItem('role') || 'USER')
const points = ref(parseInt(localStorage.getItem('points') || '0'))
const levelName = ref(localStorage.getItem('levelName') || '青铜会员')
const levelCode = ref(localStorage.getItem('levelCode') || 'BRONZE')
const unreadCount = ref(0)
let timer = null

const refreshUserInfo = () => {
  nickname.value = localStorage.getItem('nickname') || '管理员'
  role.value = localStorage.getItem('role') || 'USER'
  points.value = parseInt(localStorage.getItem('points') || '0')
  levelName.value = localStorage.getItem('levelName') || '青铜会员'
  levelCode.value = localStorage.getItem('levelCode') || 'BRONZE'
}

const fetchUnreadCount = async () => {
  const token = localStorage.getItem('token')
  if (!token) return
  try {
    const res = await request.get('/notifications/unread-count')
    unreadCount.value = res.data.unreadCount
  } catch (e) {}
}

const goToNotifications = () => {
  router.push('/notifications')
}

onMounted(() => {
  refreshUserInfo()
  fetchUnreadCount()
  timer = setInterval(fetchUnreadCount, 30000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

const activeMenu = computed(() => route.path)
const currentRoute = computed(() => route)

const allRoutes = router.options.routes.find(r => r.path === '/').children
const menuList = computed(() => {
  return allRoutes.filter(item => {
    if (item.meta.hidden) {
      return false
    }
    if (item.meta.role && item.meta.role !== role.value) {
        return false
    }
    return true
  })
})

const goToProfile = () => {
  router.push('/profile')
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.clear()
      ElMessage.success('已退出登录')
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  font-size: 18px;
  background-color: #2b2f3a;
}

.logo span {
  margin-left: 10px;
}

.el-menu-vertical {
  border-right: none;
}

.header {
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid #e6e6e6;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.nickname {
  margin-left: 10px;
  font-size: 14px;
  color: #606266;
}

.points-info {
  display: flex;
  align-items: center;
  margin-right: 20px;
  cursor: pointer;
  gap: 12px;
}

.points-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.3s;
}

.points-badge:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.points-badge .el-icon {
  font-size: 14px;
}

.points-value {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.3s;
}

.points-value:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 87, 108, 0.4);
}

.points-value .el-icon {
  font-size: 14px;
}

.notification-badge {
  margin-right: 15px;
  cursor: pointer;
}

.notification-icon {
  font-size: 22px;
  color: #606266;
  transition: color 0.3s;
}

.notification-icon:hover {
  color: #409eff;
}
</style>
