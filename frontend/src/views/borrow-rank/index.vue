<template>
  <div class="borrow-rank-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="never" class="rank-header-card">
          <div class="rank-header">
            <div class="header-title">
              <el-icon size="32" color="#1890ff"><Trophy /></el-icon>
              <div class="title-text">
                <h2>借阅排行榜</h2>
                <p>展示借阅次数最多的图书和最活跃的用户</p>
              </div>
            </div>
            <div class="header-actions">
              <el-select v-model="limit" size="default" @change="fetchData" style="width: 120px;">
                <el-option :value="5">TOP 5</el-option>
                <el-option :value="10">TOP 10</el-option>
                <el-option :value="20">TOP 20</el-option>
              </el-select>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover" class="rank-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon size="20" color="#faad14"><GoldMedal /></el-icon>
                <span>图书借阅排行</span>
              </div>
              <el-tag type="warning" size="small">热门图书</el-tag>
            </div>
          </template>
          <div class="rank-list">
            <div
              v-for="(item, index) in bookRank"
              :key="item.id"
              class="rank-item"
              :class="{ 'top-three': index < 3 }"
            >
              <div class="rank-number" :class="'rank-' + (index + 1)">
                {{ index + 1 }}
              </div>
              <div class="rank-info">
                <div class="rank-name" :title="item.name">{{ item.name }}</div>
                <div class="rank-stats">
                  <el-progress
                    :percentage="getPercentage(item.borrowCount, maxBookCount)"
                    :show-text="false"
                    :stroke-width="6"
                    :color="getRankColor(index)"
                  />
                </div>
              </div>
              <div class="rank-count">
                <el-tag :type="index < 3 ? 'warning' : 'info'" size="small">
                  {{ item.borrowCount }} 次
                </el-tag>
              </div>
            </div>
            <el-empty v-if="!bookRank.length" description="暂无数据" :image-size="80" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" class="rank-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon size="20" color="#52c41a"><User /></el-icon>
                <span>活跃用户排行</span>
              </div>
              <el-tag type="success" size="small">借阅达人</el-tag>
            </div>
          </template>
          <div class="rank-list">
            <div
              v-for="(item, index) in userRank"
              :key="item.id"
              class="rank-item"
              :class="{ 'top-three': index < 3 }"
            >
              <div class="rank-number" :class="'rank-' + (index + 1)">
                {{ index + 1 }}
              </div>
              <div class="rank-info">
                <div class="rank-name" :title="item.name">{{ item.name }}</div>
                <div class="rank-stats">
                  <el-progress
                    :percentage="getPercentage(item.borrowCount, maxUserCount)"
                    :show-text="false"
                    :stroke-width="6"
                    :color="getUserRankColor(index)"
                  />
                </div>
              </div>
              <div class="rank-count">
                <el-tag :type="index < 3 ? 'success' : 'info'" size="small">
                  {{ item.borrowCount }} 次
                </el-tag>
              </div>
            </div>
            <el-empty v-if="!userRank.length" description="暂无数据" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>可视化对比</span>
              <el-radio-group v-model="viewMode" size="small">
                <el-radio-button value="book">图书排行</el-radio-button>
                <el-radio-button value="user">用户排行</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="chartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>图书借阅详细排行</span>
          </template>
          <el-table :data="bookRank" border stripe max-height="400">
            <el-table-column type="index" label="排名" width="70" align="center">
              <template #default="scope">
                <span v-if="scope.$index === 0" class="medal gold">🥇</span>
                <span v-else-if="scope.$index === 1" class="medal silver">🥈</span>
                <span v-else-if="scope.$index === 2" class="medal bronze">🥉</span>
                <span v-else>{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="图书名称" min-width="150" show-overflow-tooltip />
            <el-table-column prop="borrowCount" label="借阅次数" width="120" align="center">
              <template #default="scope">
                <el-tag :type="scope.$index < 3 ? 'warning' : 'info'" size="small">
                  {{ scope.row.borrowCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="占比" width="150" align="center">
              <template #default="scope">
                {{ getPercentage(scope.row.borrowCount, totalBookBorrow) }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>活跃用户详细排行</span>
          </template>
          <el-table :data="userRank" border stripe max-height="400">
            <el-table-column type="index" label="排名" width="70" align="center">
              <template #default="scope">
                <span v-if="scope.$index === 0" class="medal gold">🥇</span>
                <span v-else-if="scope.$index === 1" class="medal silver">🥈</span>
                <span v-else-if="scope.$index === 2" class="medal bronze">🥉</span>
                <span v-else>{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="用户昵称" min-width="150" show-overflow-tooltip />
            <el-table-column prop="borrowCount" label="借阅次数" width="120" align="center">
              <template #default="scope">
                <el-tag :type="scope.$index < 3 ? 'success' : 'info'" size="small">
                  {{ scope.row.borrowCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="占比" width="150" align="center">
              <template #default="scope">
                {{ getPercentage(scope.row.borrowCount, totalUserBorrow) }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

const limit = ref(10)
const viewMode = ref('book')
const bookRank = ref([])
const userRank = ref([])

const chartRef = ref(null)
let chart = null

const maxBookCount = computed(() => {
  if (!bookRank.value.length) return 0
  return Math.max(...bookRank.value.map(item => item.borrowCount))
})

const maxUserCount = computed(() => {
  if (!userRank.value.length) return 0
  return Math.max(...userRank.value.map(item => item.borrowCount))
})

const totalBookBorrow = computed(() => {
  return bookRank.value.reduce((sum, item) => sum + item.borrowCount, 0)
})

const totalUserBorrow = computed(() => {
  return userRank.value.reduce((sum, item) => sum + item.borrowCount, 0)
})

const getPercentage = (count, max) => {
  if (max === 0) return 0
  return Math.round((count / max) * 100)
}

const getRankColor = (index) => {
  const colors = ['#faad14', '#d9d9d9', '#d46b08', '#1890ff']
  return colors[Math.min(index, 3)]
}

const getUserRankColor = (index) => {
  const colors = ['#52c41a', '#73d13d', '#95de64', '#1890ff']
  return colors[Math.min(index, 3)]
}

const fetchBookRank = async () => {
  const res = await request.get('/stats/borrow-rank/book', { params: { limit: limit.value } })
  bookRank.value = res.data
}

const fetchUserRank = async () => {
  const res = await request.get('/stats/borrow-rank/user', { params: { limit: limit.value } })
  userRank.value = res.data
}

const fetchData = () => {
  fetchBookRank()
  fetchUserRank()
}

const renderChart = () => {
  if (!chart) return

  const isBook = viewMode.value === 'book'
  const data = isBook ? bookRank.value : userRank.value
  const names = data.map(item => item.name).reverse()
  const counts = data.map(item => item.borrowCount).reverse()
  const color = isBook 
    ? ['#faad14', '#ffc53d', '#ffd666', '#ffe58f', '#fff1b8']
    : ['#52c41a', '#73d13d', '#95de64', '#b7eb8f', '#d9f7be']

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: '{b}: {c} 次'
    },
    grid: {
      left: '3%',
      right: '10%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: {
        formatter: '{value} 次'
      }
    },
    yAxis: {
      type: 'category',
      data: names,
      axisLabel: {
        width: 100,
        overflow: 'truncate',
        fontSize: 12
      }
    },
    series: [{
      type: 'bar',
      data: counts.map((value, index) => ({
        value,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: color[Math.min(index, color.length - 1)] },
            { offset: 1, color: color[Math.min(index + 1, color.length - 1)] || color[color.length - 1] }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      })),
      barWidth: '55%',
      label: {
        show: true,
        position: 'right',
        formatter: '{c} 次',
        fontSize: 12,
        fontWeight: 'bold'
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.3)'
        }
      }
    }]
  })
}

const initChart = () => {
  chart = echarts.init(chartRef.value)
}

const handleResize = () => {
  chart?.resize()
}

watch([bookRank, userRank, viewMode], () => {
  nextTick(() => renderChart())
})

onMounted(async () => {
  await nextTick()
  initChart()
  window.addEventListener('resize', handleResize)
  fetchData()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
})
</script>

<style scoped>
.borrow-rank-container {
  padding: 0;
}

.rank-header-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.rank-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #fff;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-text h2 {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  color: #fff;
}

.title-text p {
  margin: 4px 0 0 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.rank-card {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  font-size: 16px;
}

.rank-list {
  max-height: 420px;
  overflow-y: auto;
}

.rank-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s ease;
}

.rank-item:last-child {
  border-bottom: none;
}

.rank-item:hover {
  background-color: #fafafa;
  border-radius: 4px;
  padding-left: 8px;
  padding-right: 8px;
  margin-left: -8px;
  margin-right: -8px;
}

.rank-item.top-three {
  background: linear-gradient(90deg, #fffbe6 0%, transparent 100%);
  border-radius: 4px;
  margin-left: -8px;
  margin-right: -8px;
  padding-left: 8px;
  padding-right: 8px;
}

.rank-number {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 16px;
  margin-right: 12px;
  flex-shrink: 0;
  background-color: #f0f0f0;
  color: #8c8c8c;
}

.rank-number.rank-1 {
  background: linear-gradient(135deg, #ffd700 0%, #ffb800 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(255, 184, 0, 0.4);
}

.rank-number.rank-2 {
  background: linear-gradient(135deg, #c0c0c0 0%, #a8a8a8 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(168, 168, 168, 0.4);
}

.rank-number.rank-3 {
  background: linear-gradient(135deg, #cd7f32 0%, #b5651d 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(181, 101, 29, 0.4);
}

.rank-info {
  flex: 1;
  min-width: 0;
}

.rank-name {
  font-size: 14px;
  font-weight: 500;
  color: #262626;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 6px;
}

.rank-stats {
  width: 100%;
}

.rank-count {
  margin-left: 12px;
  flex-shrink: 0;
}

.chart-container {
  height: 400px;
}

.medal {
  font-size: 20px;
}

.medal.gold {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

:deep(.el-card__header) {
  background-color: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.rank-header-card .el-card__header) {
  background: transparent;
  border-bottom: none;
}

:deep(.rank-header-card .el-card__body) {
  padding: 20px;
}
</style>
