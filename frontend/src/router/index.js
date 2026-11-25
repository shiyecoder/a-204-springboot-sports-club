import { createRouter, createWebHistory } from 'vue-router'

const adminChildren = [
  { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页' } },
  { path: 'system/user', name: 'User', component: () => import('../views/system/User.vue'), meta: { title: '用户管理' } },
  { path: 'system/role', name: 'Role', component: () => import('../views/system/Role.vue'), meta: { title: '角色管理' } },
  { path: 'system/menu', name: 'Menu', component: () => import('../views/system/Menu.vue'), meta: { title: '菜单管理' } },
  { path: 'activity/list', name: 'AdminActivityList', component: () => import('../views/activity/ActivityList.vue'), meta: { title: '活动列表' } },
  { path: 'activity/registration', name: 'AdminRegistration', component: () => import('../views/activity/Registration.vue'), meta: { title: '活动报名' } },
  { path: 'venue/list', name: 'AdminVenueList', component: () => import('../views/venue/VenueList.vue'), meta: { title: '场地列表' } },
  { path: 'venue/reservation', name: 'AdminReservation', component: () => import('../views/venue/Reservation.vue'), meta: { title: '场地预约' } },
  { path: 'equipment/list', name: 'AdminEquipmentList', component: () => import('../views/equipment/EquipmentList.vue'), meta: { title: '器材列表' } },
  { path: 'equipment/borrow', name: 'AdminBorrow', component: () => import('../views/equipment/Borrow.vue'), meta: { title: '器材借用' } },
  { path: 'member/list', name: 'AdminMemberList', component: () => import('../views/member/MemberList.vue'), meta: { title: '会员管理' } },
  { path: 'notice/list', name: 'AdminNoticeList', component: () => import('../views/notice/NoticeList.vue'), meta: { title: '公告管理' } },
  { path: 'feedback/list', name: 'AdminFeedbackList', component: () => import('../views/feedback/FeedbackList.vue'), meta: { title: '反馈管理' } },
  { path: 'employee/list', name: 'AdminEmployeeList', component: () => import('../views/employee/EmployeeList.vue'), meta: { title: '员工管理' } },
  { path: 'banner/list', name: 'AdminBannerList', component: () => import('../views/banner/BannerList.vue'), meta: { title: '轮播图管理' } },
  { path: 'profile', name: 'AdminProfile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } }
]

const employeeChildren = [
  { path: 'dashboard', name: 'EmployeeDashboard', component: () => import('../views/EmployeeDashboard.vue'), meta: { title: '首页' } },
  { path: 'activity/list', name: 'EmpActivityList', component: () => import('../views/activity/ActivityList.vue'), meta: { title: '活动列表' } },
  { path: 'activity/registration', name: 'EmpRegistration', component: () => import('../views/activity/Registration.vue'), meta: { title: '活动报名' } },
  { path: 'venue/list', name: 'EmpVenueList', component: () => import('../views/venue/VenueList.vue'), meta: { title: '场地列表' } },
  { path: 'venue/reservation', name: 'EmpReservation', component: () => import('../views/venue/Reservation.vue'), meta: { title: '场地预约' } },
  { path: 'equipment/list', name: 'EmpEquipmentList', component: () => import('../views/equipment/EquipmentList.vue'), meta: { title: '器材列表' } },
  { path: 'equipment/borrow', name: 'EmpBorrow', component: () => import('../views/equipment/Borrow.vue'), meta: { title: '器材借用' } },
  { path: 'member/list', name: 'EmpMemberList', component: () => import('../views/member/MemberList.vue'), meta: { title: '会员管理' } },
  { path: 'notice/list', name: 'EmpNoticeList', component: () => import('../views/notice/NoticeList.vue'), meta: { title: '公告管理' } },
  { path: 'feedback/list', name: 'EmpFeedbackList', component: () => import('../views/feedback/FeedbackList.vue'), meta: { title: '反馈管理' } },
  { path: 'employee/list', name: 'EmpEmployeeList', component: () => import('../views/employee/EmployeeList.vue'), meta: { title: '员工管理' } },
  { path: 'profile', name: 'EmpProfile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } }
]

const userChildren = [
  { path: 'home', name: 'UserHome', component: () => import('../views/UserHome.vue'), meta: { title: '首页' } },
  { path: 'dashboard', redirect: '/user/home' },
  { path: 'activity/list', name: 'UserActivityList', component: () => import('../views/activity/ActivityList.vue'), meta: { title: '活动列表' } },
  { path: 'activity/registration', name: 'UserRegistration', component: () => import('../views/activity/Registration.vue'), meta: { title: '活动报名' } },
  { path: 'venue/list', name: 'UserVenueList', component: () => import('../views/venue/VenueList.vue'), meta: { title: '场地列表' } },
  { path: 'venue/reservation', name: 'UserReservation', component: () => import('../views/venue/Reservation.vue'), meta: { title: '场地预约' } },
  { path: 'equipment/list', name: 'UserEquipmentList', component: () => import('../views/equipment/EquipmentList.vue'), meta: { title: '器材列表' } },
  { path: 'equipment/borrow', name: 'UserBorrow', component: () => import('../views/equipment/Borrow.vue'), meta: { title: '器材借用' } },
  { path: 'notice/list', name: 'UserNoticeList', component: () => import('../views/notice/NoticeList.vue'), meta: { title: '公告管理' } },
  { path: 'feedback/list', name: 'UserFeedbackList', component: () => import('../views/feedback/FeedbackList.vue'), meta: { title: '反馈管理' } },
  { path: 'profile', name: 'UserProfile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } }
]

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('../layout/Layout.vue'),
    redirect: '/admin/dashboard',
    children: adminChildren
  },
  {
    path: '/employee',
    name: 'EmployeeLayout',
    component: () => import('../layout/Layout.vue'),
    redirect: '/employee/dashboard',
    children: employeeChildren
  },
  {
    path: '/user',
    name: 'UserLayout',
    component: () => import('../layout/UserLayout.vue'),
    redirect: '/user/home',
    children: userChildren
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

function getRolePrefix(roleId) {
  if (roleId === 1) return '/admin'
  if (roleId === 2) return '/employee'
  return '/user'
}

function getRoleHome(roleId) {
  if (roleId === 1) return '/admin/dashboard'
  if (roleId === 2) return '/employee/dashboard'
  return '/user/home'
}

router.beforeEach((to, from, next) => {
  if (to.path === '/login' || to.path === '/register') {
    return next()
  }

  const userStr = localStorage.getItem('user')
  if (!userStr) {
    return next('/login')
  }

  const user = JSON.parse(userStr)
  const prefix = getRolePrefix(user.roleId)

  if (to.path === '/' || to.path === '/dashboard' || to.path === '/home' || to.path === '/index') {
    return next(getRoleHome(user.roleId))
  }

  if (!to.path.startsWith('/admin') && !to.path.startsWith('/employee') && !to.path.startsWith('/user')) {
    const newPath = prefix + (to.path.startsWith('/') ? to.path : '/' + to.path)
    return next(newPath)
  }

  next()
})

export { getRolePrefix, getRoleHome }
export default router
