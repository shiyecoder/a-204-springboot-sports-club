<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #52c41a">
          <div class="stat-info">
            <div class="stat-value">{{ stats.activityTotal || 0 }}</div>
            <div class="stat-label">活动总数</div>
          </div>
          <el-icon class="stat-icon" :size="40" color="#52c41a"><Trophy /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #13c2c2">
          <div class="stat-info">
            <div class="stat-value">{{ stats.venueTotal || 0 }}</div>
            <div class="stat-label">场地总数</div>
          </div>
          <el-icon class="stat-icon" :size="40" color="#13c2c2"><OfficeBuilding /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #faad14">
          <div class="stat-info">
            <div class="stat-value">{{ stats.equipmentTotal || 0 }}</div>
            <div class="stat-label">器材总数</div>
          </div>
          <el-icon class="stat-icon" :size="40" color="#faad14"><Box /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #722ed1">
          <div class="stat-info">
            <div class="stat-value">{{ stats.registrationTotal || 0 }}</div>
            <div class="stat-label">报名总数</div>
          </div>
          <el-icon class="stat-icon" :size="40" color="#722ed1"><Ticket /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">近7天活动报名趋势</h4>
          <div ref="trendChartRef" class="chart-box"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h4 class="chart-title">场地类型分布</h4>
          <div ref="venueTypeChartRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 最新公告 -->
    <div class="chart-card" style="flex-shrink: 0;">
      <h4 class="chart-title">最新公告</h4>
      <el-table :data="noticeList" stripe size="small" max-height="220">
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column label="发布时间" width="180">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import request from '../utils/request'
import { formatTime } from '../utils/time'
import * as echarts from 'echarts'

const stats = ref({})
const noticeList = ref([])
const trendChartRef = ref(null)
const venueTypeChartRef = ref(null)
let charts = []

const loadStats = async () => {
  try {
    const res = await request.get('/api/dashboard/stats')
    stats.value = res.data || {}
  } catch (e) { console.error(e) }
}

const loadNotices = async () => {
  try {
    const res = await request.get('/api/notice/list', { params: { pageNum: 1, pageSize: 5, status: 1 } })
    noticeList.value = res.data?.list || []
  } catch (e) { console.error(e) }
}

const loadTrendChart = async () => {
  try {
    const res = await request.get('/api/dashboard/registrationTrend')
    const data = res.data || []
    const chart = echarts.init(trendChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: data.map(d => d.name), boundaryGap: false },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        name: '报名人数', type: 'line', smooth: true,
        data: data.map(d => d.value),
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(24,144,255,0.3)' }, { offset: 1, color: 'rgba(24,144,255,0.05)' }]) },
        lineStyle: { color: '#1890ff', width: 2 },
        itemStyle: { color: '#1890ff' }
      }]
    })
  } catch (e) { console.error(e) }
}

const loadVenueTypeChart = async () => {
  try {
    const res = await request.get('/api/dashboard/venueTypeStats')
    const data = res.data || []
    const chart = echarts.init(venueTypeChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '0%' },
      series: [{
        type: 'pie', radius: ['35%', '60%'], center: ['50%', '45%'],
        itemStyle: { borderRadius: 6 },
        label: { show: true, formatter: '{b}: {c}' },
        data,
        color: ['#1890ff', '#52c41a', '#13c2c2', '#2f54eb', '#1da57a', '#096dd9', '#36cfc9']
      }]
    })
  } catch (e) { console.error(e) }
}

const handleResize = () => charts.forEach(c => c.resize())

onMounted(async () => {
  await loadStats()
  loadNotices()
  loadTrendChart()
  loadVenueTypeChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  charts.forEach(c => c.dispose())
  window.removeEventListener('resize', handleResize)
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  height: calc(100vh - 88px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.stat-cards { margin-bottom: 12px; flex-shrink: 0; }
.stat-card {
  background: #fff;
  padding: 16px 20px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
}
.stat-value { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.stat-icon { opacity: 0.85; }
.chart-row { margin-bottom: 12px; flex: 1; min-height: 0; }
.chart-card {
  background: #fff;
  padding: 12px 16px;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  height: 100%;
  display: flex;
  flex-direction: column;
}
.chart-title { font-size: 14px; color: #303133; margin-bottom: 8px; flex-shrink: 0; }
.chart-box { flex: 1; min-height: 180px; }
</style>
