<template>
  <div class="stats-container">
    <el-row :gutter="20" class="stats-overview">
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #e6f7ff; color: #1890ff;">
              <el-icon size="28"><Notebook /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">图书总数</div>
              <div class="overview-value">{{ overview.bookCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #f6ffed; color: #52c41a;">
              <el-icon size="28"><List /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">借阅总数</div>
              <div class="overview-value">{{ overview.borrowCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #fff7e6; color: #faad14;">
              <el-icon size="28"><Calendar /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">当前借出</div>
              <div class="overview-value">{{ overview.activeBorrowCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #fff1f0; color: #ff4d4f;">
              <el-icon size="28"><WarningFilled /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">逾期总数</div>
              <div class="overview-value">{{ overdueStats.totalOverdue || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span>借阅趋势</span>
              <el-radio-group v-model="trendDays" size="small" @change="fetchBorrowTrend">
                <el-radio-button :value="7">近7天</el-radio-button>
                <el-radio-button :value="30">近30天</el-radio-button>
                <el-radio-button :value="90">近90天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-area"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>分类借阅占比</span>
          </template>
          <div ref="categoryChartRef" class="chart-area"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>逾期借阅统计</span>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="逾期总数">{{ overdueStats.totalOverdue || 0 }}</el-descriptions-item>
            <el-descriptions-item label="逾期率">{{ overdueStats.overdueRate || 0 }}%</el-descriptions-item>
            <el-descriptions-item label="当前逾期未还">{{ overdueStats.currentOverdue || 0 }}</el-descriptions-item>
            <el-descriptions-item label="已归还逾期">{{ overdueStats.returnedOverdue || 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span>分类借阅统计</span>
          </template>
          <el-table :data="categoryStats" border stripe size="small" max-height="220">
            <el-table-column prop="categoryName" label="分类名称" />
            <el-table-column prop="bookCount" label="图书数量" align="center" width="100" />
            <el-table-column prop="borrowCount" label="借阅次数" align="center" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>热门图书 TOP 10</span>
              <el-tag type="danger" size="small">借阅排行</el-tag>
            </div>
          </template>
          <el-table :data="popularBooks" border stripe size="small" max-height="400">
            <el-table-column type="index" label="排名" width="60" align="center">
              <template #default="scope">
                <span :class="scope.$index < 3 ? 'top-rank' : ''">{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="书名" min-width="150" show-overflow-tooltip />
            <el-table-column prop="author" label="作者" width="120" />
            <el-table-column prop="categoryName" label="分类" width="100" />
            <el-table-column prop="borrowCount" label="借阅次数" width="90" align="center">
              <template #default="scope">
                <el-tag :type="scope.$index < 3 ? 'danger' : 'info'" size="small">{{ scope.row.borrowCount }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>借阅次数排名</span>
              <el-radio-group v-model="rankType" size="small" @change="handleRankChange">
                <el-radio-button value="book">图书</el-radio-button>
                <el-radio-button value="user">用户</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="rankChartRef" class="chart-area-rank"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

const overview = ref({})
const overdueStats = ref({})
const popularBooks = ref([])
const categoryStats = ref([])
const trendDays = ref(30)
const rankType = ref('book')
const bookRank = ref([])
const userRank = ref([])

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
const rankChartRef = ref(null)

let trendChart = null
let categoryChart = null
let rankChart = null

const fetchOverview = async () => {
  const res = await request.get('/stats/overview')
  overview.value = res.data
}

const fetchOverdueStats = async () => {
  const res = await request.get('/stats/overdue')
  overdueStats.value = res.data
}

const fetchPopularBooks = async () => {
  const res = await request.get('/stats/popular-books', { params: { limit: 10 } })
  popularBooks.value = res.data
}

const fetchCategoryStats = async () => {
  const res = await request.get('/stats/category')
  categoryStats.value = res.data
}

const fetchBorrowTrend = async () => {
  const res = await request.get('/stats/borrow-trend', { params: { days: trendDays.value } })
  renderTrendChart(res.data)
}

const fetchBookRank = async () => {
  const res = await request.get('/stats/borrow-rank/book', { params: { limit: 10 } })
  bookRank.value = res.data
}

const fetchUserRank = async () => {
  const res = await request.get('/stats/borrow-rank/user', { params: { limit: 10 } })
  userRank.value = res.data
}

const handleRankChange = () => {
  renderRankChart()
}

const renderTrendChart = (data) => {
  if (!trendChart) return
  const dates = data.map(item => item.date)
  const counts = data.map(item => item.count)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLabel: {
        rotate: dates.length > 15 ? 45 : 0,
        fontSize: 11
      }
    },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{
      name: '借阅次数',
      type: 'line',
      smooth: true,
      data: counts,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
          { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
        ])
      },
      lineStyle: { color: '#1890ff', width: 2 },
      itemStyle: { color: '#1890ff' }
    }]
  })
}

const renderCategoryChart = () => {
  if (!categoryChart || !categoryStats.value.length) return
  const data = categoryStats.value.map(item => ({
    name: item.categoryName,
    value: item.borrowCount
  }))
  categoryChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      labelLine: { show: false },
      data: data
    }]
  })
}

const renderRankChart = () => {
  if (!rankChart) return
  const isBook = rankType.value === 'book'
  const data = isBook ? bookRank.value : userRank.value
  const names = data.map(item => item.name).reverse()
  const counts = data.map(item => item.borrowCount).reverse()
  rankChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: names,
      axisLabel: {
        width: 80,
        overflow: 'truncate',
        fontSize: 11
      }
    },
    series: [{
      type: 'bar',
      data: counts,
      barWidth: '60%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#1890ff' },
          { offset: 1, color: '#36cfc9' }
        ]),
        borderRadius: [0, 4, 4, 0]
      },
      label: { show: true, position: 'right', fontSize: 11 }
    }]
  })
}

const initCharts = () => {
  trendChart = echarts.init(trendChartRef.value)
  categoryChart = echarts.init(categoryChartRef.value)
  rankChart = echarts.init(rankChartRef.value)
}

const handleResize = () => {
  trendChart?.resize()
  categoryChart?.resize()
  rankChart?.resize()
}

watch(categoryStats, () => {
  nextTick(() => renderCategoryChart())
})

watch([bookRank, userRank], () => {
  nextTick(() => renderRankChart())
})

onMounted(async () => {
  await nextTick()
  initCharts()
  window.addEventListener('resize', handleResize)

  await Promise.all([
    fetchOverview(),
    fetchOverdueStats(),
    fetchPopularBooks(),
    fetchCategoryStats(),
    fetchBorrowTrend(),
    fetchBookRank(),
    fetchUserRank()
  ])
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  categoryChart?.dispose()
  rankChart?.dispose()
})
</script>

<style scoped>
.stats-container {
  padding: 0;
}

.stats-overview {
  margin-bottom: 20px;
}

.overview-card {
  height: 100%;
}

.overview-item {
  display: flex;
  align-items: center;
}

.overview-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.overview-info {
  flex: 1;
}

.overview-label {
  font-size: 14px;
  color: #8c8c8c;
  margin-bottom: 4px;
}

.overview-value {
  font-size: 24px;
  font-weight: bold;
  color: #262626;
}

.chart-card {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-area {
  height: 320px;
}

.chart-area-rank {
  height: 380px;
}

.top-rank {
  color: #ff4d4f;
  font-weight: bold;
}

:deep(.el-descriptions__label) {
  font-weight: 600;
}
</style>
