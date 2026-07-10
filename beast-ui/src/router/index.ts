import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes: RouteRecordRaw[] = [
  // 登录/注册
  { path: '/login', name: 'Login', component: () => import('../views/auth/Login.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('../views/auth/Register.vue'), meta: { guest: true } },

  // 教师端（Element Plus 后台）
  {
    path: '/teacher',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'teacher' },
    children: [
      { path: '', redirect: '/teacher/dashboard' },
      { path: 'dashboard', name: 'TeacherDashboard', component: () => import('../views/teacher/dashboard/index.vue') },
      { path: 'scoring', name: 'Scoring', component: () => import('../views/teacher/scoring/index.vue') },
      { path: 'students', name: 'Students', component: () => import('../views/teacher/students/index.vue') },
      { path: 'groups', name: 'Groups', component: () => import('../views/teacher/groups/index.vue') },
      { path: 'rules', name: 'Rules', component: () => import('../views/teacher/rules/index.vue') },
      { path: 'shop', name: 'ShopManage', component: () => import('../views/teacher/shop/index.vue') },
      { path: 'lottery', name: 'LotteryManage', component: () => import('../views/teacher/lottery/index.vue') },
      { path: 'tools', name: 'Tools', component: () => import('../views/teacher/tools/index.vue') },
      { path: 'report', name: 'Report', component: () => import('../views/teacher/report/index.vue') },
      { path: 'pets', name: 'Pets', component: () => import('../views/teacher/pets/index.vue') },
      { path: 'settings', name: 'Settings', component: () => import('../views/teacher/settings/index.vue') },
    ],
  },

  // 学生端（Vant 移动端）
  {
    path: '/student',
    component: () => import('../layouts/MobileLayout.vue'),
    meta: { requiresAuth: true, role: 'student' },
    children: [
      { path: '', redirect: '/student/home' },
      { path: 'home', name: 'StudentHome', component: () => import('../views/student/home/index.vue') },
      { path: 'tasks', name: 'StudentTasks', component: () => import('../views/student/tasks/index.vue') },
      { path: 'shop', name: 'StudentShop', component: () => import('../views/student/shop/index.vue') },
      { path: 'lottery', name: 'StudentLottery', component: () => import('../views/student/lottery/index.vue') },
      { path: 'story', name: 'StudentStory', component: () => import('../views/student/story/index.vue') },
      { path: 'profile', name: 'StudentProfile', component: () => import('../views/student/profile/index.vue') },
    ],
  },

  // 家长端（Vant 移动端）
  {
    path: '/parent',
    component: () => import('../layouts/MobileLayout.vue'),
    meta: { requiresAuth: true, role: 'parent' },
    children: [
      { path: '', redirect: '/parent/children' },
      { path: 'bind', name: 'ParentBind', component: () => import('../views/parent/bind/index.vue') },
      { path: 'children', name: 'ParentChildren', component: () => import('../views/parent/children/index.vue') },
      { path: 'children/:id', name: 'ParentDetail', component: () => import('../views/parent/detail/index.vue') },
    ],
  },

  // 大屏端（课堂工具箱）
  {
    path: '/screen',
    component: () => import('../layouts/ScreenLayout.vue'),
    children: [
      { path: 'scoreboard/:classId', name: 'Scoreboard', component: () => import('../views/screen/scoreboard/index.vue') },
      { path: 'rollcall/:classId', name: 'RollCall', component: () => import('../views/screen/rollcall/index.vue') },
      { path: 'timer', name: 'Timer', component: () => import('../views/screen/timer/index.vue') },
      { path: 'wheel/:classId', name: 'Wheel', component: () => import('../views/screen/wheel/index.vue') },
      { path: 'egg/:classId', name: 'Egg', component: () => import('../views/screen/egg/index.vue') },
      { path: 'scratch/:classId', name: 'Scratch', component: () => import('../views/screen/scratch/index.vue') },
      { path: 'exam-clock', name: 'ExamClock', component: () => import('../views/screen/exam-clock/index.vue') },
    ],
  },

  // 默认首页：根据角色跳转
  { path: '/', name: 'Home', component: () => import('../views/auth/Home.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  // 公开页面
  if (to.meta.guest) {
    if (userStore.isLoggedIn()) {
      next('/')
    } else {
      next()
    }
    return
  }

  // 需要登录的页面
  if (to.meta.requiresAuth && !userStore.isLoggedIn()) {
    next('/login')
    return
  }

  // 获取用户信息（如果还没有）
  if (userStore.isLoggedIn() && !userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.logout()
      next('/login')
      return
    }
  }

  // 角色检查
  if (to.meta.role === 'teacher' && !userStore.isTeacher()) {
    next('/')
    return
  }
  if (to.meta.role === 'student' && !userStore.isStudent()) {
    next('/')
    return
  }
  if (to.meta.role === 'parent' && !userStore.isParent()) {
    next('/')
    return
  }

  next()
})

export default router
