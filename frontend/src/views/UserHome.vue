<template>
  <div class="user-home">
    <!-- 轮播图 Banner -->
    <section class="banner-section">
      <el-carousel height="400px" :interval="5000" arrow="hover" indicator-position="outside">
        <el-carousel-item v-for="(slide, idx) in bannerSlides" :key="idx">
          <div class="banner-slide" :style="{ cursor: slide.linkUrl ? 'pointer' : 'default' }" @click="handleBannerClick(slide)">
            <img v-if="slide.image" :src="getImageUrl(slide.image)" class="banner-bg" alt="" />
            <div v-else class="banner-bg banner-bg-default" :style="{ background: slide.gradient }"></div>
            <div class="banner-overlay"></div>
            <div class="banner-content">
              <h1>{{ slide.title }}</h1>
              <p class="banner-desc">{{ slide.description }}</p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 热门活动 -->
    <section class="home-section">
      <div class="section-header">
        <h2>热门活动</h2>
        <el-button text type="primary" @click="$router.push('/user/activity/list')">查看全部 <el-icon><ArrowRight /></el-icon></el-button>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in activityList" :key="item.id">
          <div class="card activity-card" @click="$router.push('/user/activity/list')">
            <div class="card-img">
              <img v-if="item.image" :src="getImageUrl(item.image)" alt="" />
              <div v-else class="card-img-placeholder">
                <el-icon :size="40" color="#c0c4cc"><Trophy /></el-icon>
              </div>
              <el-tag class="card-tag" :type="statusType(item.status)" size="small">{{ statusText(item.status) }}</el-tag>
            </div>
            <div class="card-body">
              <h4 class="card-title">{{ item.name }}</h4>
              <p class="card-meta"><el-icon><Location /></el-icon> {{ item.location || '待定' }}</p>
              <div class="card-footer">
                <span class="card-price">¥{{ item.fee || 0 }}</span>
                <span class="card-members">{{ item.currentMembers || 0 }}/{{ item.maxMembers }}人</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="activityList.length === 0" description="暂无活动" />
    </section>

    <!-- 场地推荐 -->
    <section class="home-section">
      <div class="section-header">
        <h2>场地推荐</h2>
        <el-button text type="primary" @click="$router.push('/user/venue/list')">查看全部 <el-icon><ArrowRight /></el-icon></el-button>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in venueList" :key="item.id">
          <div class="card venue-card" @click="$router.push('/user/venue/list')">
            <div class="card-img">
              <img v-if="item.image" :src="getImageUrl(item.image)" alt="" />
              <div v-else class="card-img-placeholder">
                <el-icon :size="40" color="#c0c4cc"><OfficeBuilding /></el-icon>
              </div>
              <el-tag class="card-tag" :type="item.status === 1 ? 'success' : 'warning'" size="small">{{ item.status === 1 ? '可用' : '维护中' }}</el-tag>
            </div>
            <div class="card-body">
              <h4 class="card-title">{{ item.name }}</h4>
              <p class="card-meta"><el-icon><Location /></el-icon> {{ item.location || '待定' }}</p>
              <div class="card-footer">
                <span class="card-price">¥{{ item.fee || 0 }}/小时</span>
                <span class="card-members">容量 {{ item.capacity }}人</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="venueList.length === 0" description="暂无场地" />
    </section>

    <!-- 最新公告 -->
    <section class="home-section">
      <div class="section-header">
        <h2>最新公告</h2>
        <el-button text type="primary" @click="$router.push('/user/notice/list')">查看全部 <el-icon><ArrowRight /></el-icon></el-button>
      </div>
      <div class="notice-list">
        <div class="notice-item" v-for="item in noticeList" :key="item.id" @click="showNotice(item)">
          <div class="notice-left">
            <el-tag size="small" :type="noticeTagType(item.type)">{{ item.type }}</el-tag>
            <span class="notice-title">{{ item.title }}</span>
          </div>
          <span class="notice-time">{{ formatTime(item.createTime) }}</span>
        </div>
        <el-empty v-if="noticeList.length === 0" description="暂无公告" />
      </div>
    </section>

    <!-- 公告详情弹窗 -->
    <el-dialog title="公告详情" v-model="noticeDialogVisible" width="600px" destroy-on-close>
      <h3 style="margin: 0 0 12px;">{{ currentNotice.title }}</h3>
      <p style="color: #909399; font-size: 13px; margin-bottom: 16px;">
        {{ currentNotice.type }} · {{ formatTime(currentNotice.createTime) }}
      </p>
      <div style="white-space: pre-wrap; line-height: 1.8; color: #303133;">{{ currentNotice.content }}</div>
      <template #footer>
        <el-button @click="noticeDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { formatTime } from '../utils/time'

const router = useRouter()
const activityList = ref([])
const venueList = ref([])
const noticeList = ref([])
const noticeDialogVisible = ref(false)
const currentNotice = ref({})
const bannerList = ref([])

const defaultBanners = [
  { title: '欢迎来到野草体育俱乐部', description: '专业体育场馆 · 丰富活动赛事 · 一站式运动服务', gradient: 'linear-gradient(135deg, #0a281e 0%, #145a4c 50%, #1a8a6e 100%)', linkUrl: '/user/activity/list', image: null },
  { title: '发现精彩赛事', description: '篮球、足球、羽毛球……多种运动等你参与', gradient: 'linear-gradient(135deg, #1a3a5c 0%, #1890ff 50%, #36cfc9 100%)', linkUrl: '/user/activity/list', image: null },
  { title: '预约专业场地', description: '室内外场馆一键预约，享受高品质运动体验', gradient: 'linear-gradient(135deg, #2f1a5c 0%, #722ed1 50%, #b37feb 100%)', linkUrl: '/user/venue/list', image: null }
]

const bannerSlides = computed(() => {
  if (bannerList.value.length > 0) return bannerList.value
  return defaultBanners
})

const handleBannerClick = (slide) => {
  if (slide.linkUrl) {
    router.push(slide.linkUrl)
  }
}

const loadBanners = async () => {
  try {
    const res = await request.get('/api/banner/enabled')
    bannerList.value = res.data || []
  } catch (e) { console.error(e) }
}

const getImageUrl = (path) => path ? (path.startsWith('http') ? path : path) : ''

const statusText = (s) => ({ 0: '已取消', 1: '报名中', 2: '进行中', 3: '已结束' }[s] || '未知')
const statusType = (s) => ({ 0: 'info', 1: 'success', 2: 'primary', 3: 'danger' }[s] || 'info')
const noticeTagType = (type) => {
  const map = { '系统通知': '', '活动通知': 'success', '场地通知': 'warning' }
  return map[type] || 'info'
}

const showNotice = (item) => {
  currentNotice.value = { ...item }
  noticeDialogVisible.value = true
}

const loadActivities = async () => {
  try {
    const res = await request.get('/api/activity/list', { params: { pageNum: 1, pageSize: 4, status: 1 } })
    activityList.value = res.data?.list || []
  } catch (e) { console.error(e) }
}

const loadVenues = async () => {
  try {
    const res = await request.get('/api/venue/list', { params: { pageNum: 1, pageSize: 4, status: 1 } })
    venueList.value = res.data?.list || []
  } catch (e) { console.error(e) }
}

const loadNotices = async () => {
  try {
    const res = await request.get('/api/notice/list', { params: { pageNum: 1, pageSize: 6, status: 1 } })
    noticeList.value = res.data?.list || []
  } catch (e) { console.error(e) }
}

onMounted(() => {
  loadBanners()
  loadActivities()
  loadVenues()
  loadNotices()
})
</script>

<style lang="scss" scoped>
.user-home {
  max-width: 1200px;
  margin: 0 auto;
}

/* Banner 轮播 */
.banner-section {
  margin-bottom: 32px;
  border-radius: 16px;
  overflow: hidden;

  :deep(.el-carousel__container) {
    border-radius: 16px;
  }

  :deep(.el-carousel__indicators--outside) {
    margin-top: -30px;
    position: relative;
    z-index: 10;

    .el-carousel__indicator .el-carousel__button {
      width: 28px;
      height: 4px;
      border-radius: 2px;
      background: rgba(0, 0, 0, 0.2);
    }

    .el-carousel__indicator.is-active .el-carousel__button {
      background: #145a4c;
    }
  }

  :deep(.el-carousel__arrow) {
    background: rgba(0, 0, 0, 0.25);
    width: 44px;
    height: 44px;
    font-size: 16px;
    &:hover { background: rgba(0, 0, 0, 0.45); }
  }
}

.banner-slide {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
}

.banner-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.banner-bg-default {
  width: 100%;
  height: 100%;
}

.banner-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to right, rgba(0, 0, 0, 0.55) 0%, rgba(0, 0, 0, 0.15) 60%, transparent 100%);
}

.banner-content {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 60px;
  color: #fff;

  h1 {
    font-size: 34px;
    font-weight: 700;
    margin: 0 0 12px;
    letter-spacing: 2px;
    text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
    max-width: 600px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.banner-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 24px;
  letter-spacing: 1px;
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.2);
  max-width: 500px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.banner-actions {
  .el-button--primary {
    background: #4ecdc4;
    border-color: #4ecdc4;
    font-weight: 600;
    letter-spacing: 1px;
    &:hover { background: #3dbdb5; border-color: #3dbdb5; }
  }
}

/* Section */
.home-section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;

  h2 {
    font-size: 20px;
    font-weight: 600;
    color: #1a2332;
    margin: 0;
  }
}

/* Cards */
.card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 28px rgba(0, 0, 0, 0.12);
  }
}

.card-img {
  position: relative;
  height: 160px;
  background: #f5f7fa;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.card-img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f2f5 0%, #e8eaed 100%);
}

.card-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.card-body {
  padding: 14px 16px 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a2332;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-meta {
  font-size: 13px;
  color: #909399;
  margin: 0 0 10px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-price {
  font-size: 18px;
  font-weight: 700;
  color: #ff6b35;
}

.card-members {
  font-size: 12px;
  color: #909399;
}

/* 公告列表 */
.notice-list {
  background: #fff;
  border-radius: 12px;
  padding: 8px 0;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}

.notice-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  cursor: pointer;
  transition: background 0.2s;

  &:hover { background: #f5f7fa; }
  &:not(:last-child) { border-bottom: 1px solid #f0f0f0; }
}

.notice-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.notice-title {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time {
  font-size: 13px;
  color: #909399;
  flex-shrink: 0;
  margin-left: 16px;
}
</style>
