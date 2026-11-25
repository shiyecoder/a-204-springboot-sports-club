<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card" style="border-top: 3px solid #1890ff">
          <div class="stat-info">
            <div class="stat-value">{{ stats.userTotal || 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
          <el-icon class="stat-icon" :size="40" color="#1890ff"><User /></el-icon>
        </div>
      </el-col>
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
          <h4 class="chart-title">活动类型分布</h4>
          <div ref="activityTypeChartRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <h4 class="chart-title">场地类型分布</h4>
          <div ref="venueTypeChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h4 class="chart-title">会员等级分布</h4>
          <div ref="memberLevelChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <h4 class="chart-title">业务概览</h4>
          <div ref="overviewChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import request from '../utils/request'
import * as echarts from 'echarts'

const stats = ref({})
const trendChartRef = ref(null)
const activityTypeChartRef = ref(null)
const venueTypeChartRef = ref(null)
const memberLevelChartRef = ref(null)
const overviewChartRef = ref(null)

let charts = []

/* 加载统计数据 */
const loadStats = async () => {
  try {
    const res = await request.get('/api/dashboard/stats')
    stats.value = res.data || {}
  } catch (e) { console.error(e) }
}

/* 加载报名趋势图表 */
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
        name: '报名人数',
        type: 'line',
        smooth: true,
        data: data.map(d => d.value),
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(24,144,255,0.3)' }, { offset: 1, color: 'rgba(24,144,255,0.05)' }]) },
        lineStyle: { color: '#1890ff', width: 2 },
        itemStyle: { color: '#1890ff' }
      }]
    })
  } catch (e) { console.error(e) }
}

/* 加载活动类型分布图 */
const loadActivityTypeChart = async () => {
  try {
    const res = await request.get('/api/dashboard/activityTypeStats')
    const data = res.data || []
    const chart = echarts.init(activityTypeChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '0%' },
      series: [{
        type: 'pie',
        radius: ['35%', '60%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6 },
        label: { show: true, formatter: '{b}: {c}' },
        data: data,
        color: ['#1890ff', '#52c41a', '#13c2c2', '#2f54eb', '#1da57a', '#096dd9', '#36cfc9', '#597ef7']
      }]
    })
  } catch (e) { console.error(e) }
}

/* 加载场地类型分布 */
const loadVenueTypeChart = async () => {
  try {
    const res = await request.get('/api/dashboard/venueTypeStats')
    const data = res.data || []
    const chart = echarts.init(venueTypeChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: '60%',
        center: ['50%', '50%'],
        data: data,
        color: ['#1890ff', '#52c41a', '#13c2c2', '#2f54eb', '#1da57a', '#096dd9', '#36cfc9'],
        label: { fontSize: 11 }
      }]
    })
  } catch (e) { console.error(e) }
}

/* 加载会员等级分布 */
const loadMemberLevelChart = async () => {
  try {
    const res = await request.get('/api/dashboard/memberLevelStats')
    const data = res.data || []
    const levelNames = { 0: '普通会员', 1: '银牌会员', 2: '金牌会员', 3: '钻石会员' }
    const chart = echarts.init(memberLevelChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: data.map(d => levelNames[d.name] || d.name) },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        type: 'bar',
        data: data.map(d => d.value),
        itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#1890ff' }, { offset: 1, color: '#096dd9' }]), borderRadius: [4, 4, 0, 0] },
        barWidth: '40%'
      }]
    })
  } catch (e) { console.error(e) }
}

/* 加载业务概览 */
const loadOverviewChart = () => {
  const chart = echarts.init(overviewChartRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'axis' },
    radar: {
      indicator: [
        { name: '用户', max: Math.max(stats.value.userTotal * 1.5, 10) },
        { name: '活动', max: Math.max(stats.value.activityTotal * 1.5, 10) },
        { name: '场地', max: Math.max(stats.value.venueTotal * 1.5, 10) },
        { name: '预约', max: Math.max(stats.value.venueReservationTotal * 1.5, 10) },
        { name: '报名', max: Math.max(stats.value.registrationTotal * 1.5, 10) }
      ],
      radius: '55%'
    },
    series: [{
      type: 'radar',
      data: [{
        value: [
          stats.value.userTotal || 0,
          stats.value.activityTotal || 0,
          stats.value.venueTotal || 0,
          stats.value.venueReservationTotal || 0,
          stats.value.registrationTotal || 0
        ],
        areaStyle: { color: 'rgba(24,144,255,0.2)' },
        lineStyle: { color: '#1890ff' },
        itemStyle: { color: '#1890ff' }
      }]
    }]
  })
}

/* 窗口大小变化时重绘图表 */
const handleResize = () => {
  charts.forEach(c => c.resize())
}

onMounted(async () => {
  await loadStats()
  loadTrendChart()
  loadActivityTypeChart()
  loadVenueTypeChart()
  loadMemberLevelChart()
  loadOverviewChart()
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
.chart-box-sm { flex: 1; min-height: 160px; }
</style>
