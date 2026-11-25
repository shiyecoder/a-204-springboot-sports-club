<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <header class="top-header">
      <div class="header-inner">
        <div class="header-left">
          <div class="logo" @click="$router.push('/user/home')">
            <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" class="logo-svg">
              <circle cx="24" cy="24" r="22" stroke="white" stroke-width="2"/>
              <path d="M16 32 L24 14 L32 32" stroke="white" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
              <path d="M18.5 27 H29.5" stroke="white" stroke-width="2" stroke-linecap="round"/>
              <circle cx="24" cy="12" r="2" fill="white"/>
            </svg>
            <span class="logo-text">野草体育俱乐部</span>
          </div>
          <nav class="top-nav">
            <el-menu
              :default-active="activeMenu"
              mode="horizontal"
              :ellipsis="false"
              router
              class="nav-menu"
            >
              <template v-for="menu in menuList" :key="menu.id">
                <el-sub-menu
                  v-if="menu.children && menu.children.length > 0"
                  :index="menu.path || String(menu.id)"
                  popper-class="user-nav-popper"
                >
                  <template #title>
                    <el-icon><component :is="menu.icon" /></el-icon>
                    <span>{{ menu.menuName }}</span>
                  </template>
                  <el-menu-item
                    v-for="child in menu.children"
                    :key="child.id"
                    :index="toRolePath(child.path)"
                  >
                    <span>{{ child.menuName }}</span>
                  </el-menu-item>
                </el-sub-menu>
                <el-menu-item v-else :index="toRolePath(menu.path)">
                  <el-icon><component :is="menu.icon" /></el-icon>
                  <span>{{ menu.menuName }}</span>
                </el-menu-item>
              </template>
            </el-menu>
          </nav>
        </div>
        <div class="header-right">
          <div class="balance-badge" @click="$router.push(rolePrefix + '/profile')" title="我的钱包">
            <el-icon :size="16"><Wallet /></el-icon>
            <span>¥{{ balance }}</span>
          </div>
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="34" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><User /></el-icon>
              </el-avatar>
              <span class="username">{{ user.nickname || user.username }}</span>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 页面主体内容 -->
    <main class="user-main">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="user-footer">
      <p>&copy; 2026 野草体育俱乐部 · 专业体育管理平台</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const route = useRoute()
const menuList = ref([])
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
const balance = ref('0.00')

const rolePrefix = '/user'

const activeMenu = computed(() => route.path)

const toRolePath = (path) => {
  if (!path) return ''
  const p = path.startsWith('/') ? path.substring(1) : path
  return rolePrefix + '/' + p
}

const avatarUrl = computed(() => {
  if (user.value.avatar) {
    return user.value.avatar.startsWith('http') ? user.value.avatar : user.value.avatar
  }
  return ''
})

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push(rolePrefix + '/profile')
  } else if (command === 'logout') {
    localStorage.removeItem('user')
    router.push('/login')
  }
}

const userMenuNameMap = {
  '活动管理': '活动中心',
  '场地管理': '场地服务',
  '器材管理': '器材服务',
  '公告管理': '公告中心',
  '反馈管理': '意见反馈',
  '活动列表': '精彩活动',
  '活动报名': '我的报名',
  '场地列表': '场地预览',
  '场地预约': '我的预约',
  '器材列表': '器材浏览',
  '器材借用': '我的借用'
}

const renameMenu = (menu) => {
  const renamed = { ...menu, menuName: userMenuNameMap[menu.menuName] || menu.menuName }
  if (menu.children && menu.children.length > 0) {
    renamed.children = menu.children.map(renameMenu)
  }
  return renamed
}

const loadMenus = async () => {
  try {
    const res = await request.get(`/api/menu/role/${user.value.roleId}`)
    menuList.value = (res.data || []).map(renameMenu)
  } catch (e) {
    console.error('获取菜单失败', e)
  }
}

const loadBalance = async () => {
  try {
    const res = await request.get(`/api/user/balance/${user.value.id}`)
    balance.value = parseFloat(res.data || 0).toFixed(2)
  } catch (e) {}
}

window.addEventListener('avatar-updated', () => {
  user.value = JSON.parse(localStorage.getItem('user') || '{}')
})

window.addEventListener('balance-updated', () => {
  loadBalance()
})

onMounted(() => {
  loadMenus()
  loadBalance()
})
</script>

<style lang="scss" scoped>
.user-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #f5f7fa;
}

.top-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: linear-gradient(135deg, #0a281e 0%, #0f3732 50%, #145a4c 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 64px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
  min-width: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-svg {
  width: 36px;
  height: 36px;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2px;
  white-space: nowrap;
}

.top-nav {
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.nav-menu {
  background: transparent !important;
  border-bottom: none !important;
  height: 64px;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    color: rgba(255, 255, 255, 0.8) !important;
    border-bottom: 3px solid transparent !important;
    height: 64px !important;
    line-height: 64px !important;
    font-size: 14px;
    padding: 0 18px !important;
    transition: all 0.3s;

    &:hover {
      color: #fff !important;
      background: rgba(255, 255, 255, 0.1) !important;
    }

    .el-icon {
      color: inherit;
      margin-right: 4px;
    }
  }

  :deep(.el-menu-item.is-active) {
    color: #fff !important;
    border-bottom-color: #4ecdc4 !important;
    background: rgba(255, 255, 255, 0.08) !important;
  }

  :deep(.el-sub-menu.is-active .el-sub-menu__title) {
    color: #fff !important;
    border-bottom-color: #4ecdc4 !important;
  }
}

.header-right {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  margin-left: 24px;
  gap: 16px;
}

.balance-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 20px;
  cursor: pointer;
  transition: background 0.3s;
  color: #4ecdc4;
  font-size: 14px;
  font-weight: 600;

  &:hover {
    background: rgba(255, 255, 255, 0.2);
  }
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.3s;

  &:hover {
    background: rgba(255, 255, 255, 0.1);
  }
}

.user-avatar {
  background-color: #4ecdc4;
}

.username {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  white-space: nowrap;
}

.arrow {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
}

.user-main {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

.user-footer {
  text-align: center;
  padding: 20px 0;
  color: #909399;
  font-size: 13px;
  background: #fff;
  border-top: 1px solid #e8e8e8;
  margin-top: auto;
}
</style>
