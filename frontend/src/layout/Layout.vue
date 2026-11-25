<template>
  <div class="layout-container">
    <!-- 左侧菜单栏 -->
    <div class="sidebar" :class="{ 'is-collapse': isCollapse }">
      <div class="logo-area">
        <img src="" alt="" style="display:none" />
        <h1 v-if="!isCollapse" class="logo-title">野草体育俱乐部</h1>
        <h1 v-else class="logo-title-mini">野草</h1>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#001529"
        text-color="#ffffffa6"
        active-text-color="#ffffff"
        router
        class="sidebar-menu"
      >
        <template v-for="menu in menuList" :key="menu.id">
          <!-- 有子菜单 -->
          <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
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
          <!-- 无子菜单 -->
          <el-menu-item v-else :index="toRolePath(menu.path)">
            <el-icon><component :is="menu.icon" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>

    <!-- 右侧内容区 -->
    <div class="main-container" :class="{ 'is-collapse': isCollapse }">
      <!-- 顶部导航栏 -->
      <div class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><User /></el-icon>
              </el-avatar>
              <span class="username">{{ user.nickname || user.username }}</span>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 主内容区 -->
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '../utils/request'
import { getRolePrefix } from '../router'

const router = useRouter()
const route = useRoute()
const isCollapse = ref(false)
const menuList = ref([])
const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

const rolePrefix = computed(() => getRolePrefix(user.value.roleId))

const activeMenu = computed(() => route.path)

const avatarUrl = computed(() => {
  if (user.value.avatar) {
    return user.value.avatar.startsWith('http') ? user.value.avatar : user.value.avatar
  }
  return ''
})

const toRolePath = (path) => {
  if (!path) return ''
  const p = path.startsWith('/') ? path.substring(1) : path
  return rolePrefix.value + '/' + p
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push(rolePrefix.value + '/profile')
  } else if (command === 'logout') {
    localStorage.removeItem('user')
    router.push('/login')
  }
}

const loadMenus = async () => {
  try {
    const res = await request.get(`/api/menu/role/${user.value.roleId}`)
    menuList.value = res.data || []
  } catch (e) {
    console.error('获取菜单失败', e)
  }
}

window.addEventListener('avatar-updated', (e) => {
  user.value = JSON.parse(localStorage.getItem('user') || '{}')
})

onMounted(() => {
  loadMenus()
})
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  width: 220px;
  height: 100vh;
  background-color: #001529;
  transition: width 0.3s;
  overflow-y: auto;
  overflow-x: hidden;
  flex-shrink: 0;

  &.is-collapse {
    width: 64px;
  }
}

.logo-area {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #001529;
  border-bottom: 1px solid #0d2b45;
}

.logo-title {
  color: #fff;
  font-size: 16px;
  white-space: nowrap;
  letter-spacing: 2px;
}

.logo-title-mini {
  color: #fff;
  font-size: 16px;
}

.sidebar-menu {
  border-right: none !important;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: margin-left 0.3s;
}

.header {
  height: 56px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #303133;
  &:hover {
    color: #1890ff;
  }
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 8px;
}

.user-avatar {
  background-color: #1890ff;
}

.username {
  font-size: 14px;
  color: #303133;
}

.arrow {
  font-size: 12px;
  color: #909399;
}

.content {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background-color: #f0f2f5;
}
</style>
