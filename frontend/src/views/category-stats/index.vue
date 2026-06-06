<template>
  <div class="category-stats-container">
    <el-row :gutter="20" class="stats-overview">
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #e6f7ff; color: #1890ff;">
              <el-icon size="28"><Folder /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">分类总数</div>
              <div class="overview-value">{{ summary.categoryCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #f6ffed; color: #52c41a;">
              <el-icon size="28"><Notebook /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">图书总数</div>
              <div class="overview-value">{{ summary.totalBooks }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overview-card">
          <div class="overview-item">
            <div class="overview-icon" style="background-color: #fff7e6; color: #faad14;">
              <el-icon size="28"><Box /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-label">总库存</div>
              <div class="overview-value">{{ summary.totalStock }}</div>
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
              <div class="overview-label">缺货分类</div>
              <div class="overview-value">{{ summary.outOfStockCategories }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <span>分类库存与借阅对比</span>
          </template>
          <div ref="barChartRef" class="chart-area"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>
            <span>分类借阅占比</span>
          </template>
          <div ref="pieChartRef" class="chart-area"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>分类详细统计</span>
          <el-button type="primary" size="small" @click="fetchCategoryStats" :loading="loading">
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
        </div>
      </template>
      <el-table :data="categoryStats" border stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="categoryName" label="分类名称" min-width="120" />
        <el-table-column prop="bookCount" label="图书数量" align="center" width="100">
          <template #default="scope">
            <el-tag type="info" size="small">{{ scope.row.bookCount || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalStock" label="总库存" align="center" width="90">
          <template #default="scope">
            {{ scope.row.totalStock || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="availableStock" label="可借库存" align="center" width="100">
          <template #default="scope">
            <span :class="{ 'stock-warning': scope.row.availableStock <= 2 && scope.row.availableStock > 0, 'stock-danger': scope.row.availableStock === 0 }">
              {{ scope.row.availableStock || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="activeBorrowCount" label="借出中" align="center" width="90">
          <template #default="scope">
            <el-tag type="warning" size="small" v-if="scope.row.activeBorrowCount > 0">{{ scope.row.activeBorrowCount }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="borrowCount" label="总借阅次数" align="center" width="110">
          <template #default="scope">
            <el-tag :type="scope.row.borrowCount > 10 ? 'danger' : scope.row.borrowCount > 5 ? 'warning' : 'info'" size="small">
              {{ scope.row.borrowCount || 0 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="outOfStockCount" label="缺货图书" align="center" width="100">
          <template #default="scope">
            <el-tag type="danger" size="small" v-if="scope.row.outOfStockCount > 0">{{ scope.row.outOfStockCount }}</el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column label="库存状态" align="center" width="100">
          <template #default="scope">
            <el-tag :type="getStockStatusType(scope.row)" size="small">
              {{ getStockStatusLabel(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="库存利用率" align="center" width="160">
          <template #default="scope">
            <el-progress
              :percentage="getUtilizationRate(scope.row)"
              :color="getUtilizationColor(scope.row)"
              :stroke-width="14"
              :text-inside="true"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

const loading = ref(false)
const categoryStats = ref([])
const barChartRef = ref(null)
const pieChartRef = ref(null)
let barChart = null
let pieChart = null

const summary = reactive({
  categoryCount: 0,
  totalBooks: 0,
  totalStock: 0,
  outOfStockCategories: 0
})

const fetchCategoryStats = async () => {
  loading.value = true
  try {
    const res = await request.get('/stats/category')
    categoryStats.value = res.data
    computeSummary()
  } finally {
    loading.value = false
  }
}

const computeSummary = () => {
  const data = categoryStats.value
  summary.categoryCount = data.length
  summary.totalBooks = data.reduce((sum, item) => sum + (item.bookCount || 0), 0)
  summary.totalStock = data.reduce((sum, item) => sum + (item.totalStock || 0), 0)
  summary.outOfStockCategories = data.filter(item => (item.availableStock || 0) === 0 && (item.bookCount || 0) > 0).length
}

const getStockStatusType = (row) => {
  if ((row.bookCount || 0) === 0) return 'info'
  if ((row.availableStock || 0) === 0) return 'danger'
  if ((row.availableStock || 0) <= 2) return 'warning'
  return 'success'
}

const getStockStatusLabel = (row) => {
  if ((row.bookCount || 0) === 0) return '无图书'
  if ((row.availableStock || 0) === 0) return '缺货'
  if ((row.availableStock || 0) <= 2) return '紧张'
  return '充足'
}

const getUtilizationRate = (row) => {
  if (!row.totalStock || row.totalStock === 0) return 0
  const rate = Math.round(((row.activeBorrowCount || 0) / row.totalStock) * 100)
  return Math.min(rate, 100)
}

const getUtilizationColor = (row) => {
  const rate = getUtilizationRate(row)
  if (rate >= 80) return '#ff4d4f'
  if (rate >= 50) return '#faad14'
  return '#52c41a'
}

const renderBarChart = () => {
  if (!barChart || !categoryStats.value.length) return
  const names = categoryStats.value.map(item => item.categoryName)
  const totalStocks = categoryStats.value.map(item => item.totalStock || 0)
  const availableStocks = categoryStats.value.map(item => item.availableStock || 0)
  const borrowCounts = categoryStats.value.map(item => item.borrowCount || 0)
  barChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['总库存', '可借库存', '借阅次数'], top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { rotate: names.length > 6 ? 30 : 0, fontSize: 11 }
    },
    yAxis: [
      { type: 'value', name: '库存', minInterval: 1 },
      { type: 'value', name: '借阅次数', minInterval: 1 }
    ],
    series: [
      {
        name: '总库存',
        type: 'bar',
        data: totalStocks,
        barWidth: '20%',
        itemStyle: { color: '#1890ff', borderRadius: [4, 4, 0, 0] }
      },
      {
        name: '可借库存',
        type: 'bar',
        data: availableStocks,
        barWidth: '20%',
        itemStyle: { color: '#52c41a', borderRadius: [4, 4, 0, 0] }
      },
      {
        name: '借阅次数',
        type: 'bar',
        yAxisIndex: 1,
        data: borrowCounts,
        barWidth: '20%',
        itemStyle: { color: '#faad14', borderRadius: [4, 4, 0, 0] }
      }
    ]
  })
}

const renderPieChart = () => {
  if (!pieChart || !categoryStats.value.length) return
  const data = categoryStats.value.map(item => ({
    name: item.categoryName,
    value: item.borrowCount || 0
  })).filter(item => item.value > 0)
  pieChart.setOption({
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

const handleResize = () => {
  barChart?.resize()
  pieChart?.resize()
}

watch(categoryStats, () => {
  nextTick(() => {
    renderBarChart()
    renderPieChart()
  })
})

onMounted(async () => {
  await nextTick()
  barChart = echarts.init(barChartRef.value)
  pieChart = echarts.init(pieChartRef.value)
  window.addEventListener('resize', handleResize)
  await fetchCategoryStats()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  barChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.category-stats-container {
  padding: 0;
}

.stats-overview {
  margin-bottom: 0;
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

.chart-area {
  height: 320px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stock-warning {
  color: #faad14;
  font-weight: bold;
}

.stock-danger {
  color: #ff4d4f;
  font-weight: bold;
}
</style>
