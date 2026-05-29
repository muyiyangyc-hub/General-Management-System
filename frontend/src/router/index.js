import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../views/layout/MainLayout.vue'

const routes = [
  // 1. 根路径重定向：强制跳转到登录页
  // (之前这里写了智能判断代码，现在改回死板的跳转)
  {
    path: '/',
    redirect: '/login'
  },
  // 2. 登录页路由
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/public/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/public/Register.vue')
  },
  // 3. 主应用布局路由
  {
    path: '/',
    component: MainLayout,
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/public/Home.vue') 
      },
      // --- 学生模块 ---
      {
        path: 'student/booking',
        name: 'StudentBooking',
        component: () => import('../views/student/Booking.vue')
      },
      {
        path: 'student/booking/:id',
        name: 'VenueBooking',
        component: () => import('../views/student/VenueBooking.vue')
      },
      {
        path: 'student/personal',
        name: 'StudentPersonal',
        component: () => import('../views/student/Personal.vue')
      },
      {
        path: 'student/repair',
        name: 'StudentRepair',
        component: () => import('../views/student/Repair.vue')
      },
      // 兼容旧路径
      {
        path: 'student/market',
        name: 'CourseMarketOld',
        component: () => import('../views/student/CourseMarket.vue')
      },
      {
        path: 'student/courses',
        name: 'StudentCourseMarket',
        component: () => import('../views/student/CourseMarket.vue')
      },
      // 联系我们
      {
        path: '/contact',
        name: 'Contact',
        component: () => import('../views/student/Contact.vue')
      },
      // 问题反馈
      {
        path: '/feedback',
        name: 'Feedback',
        component: () => import('../views/student/Feedback.vue')
      },
      // 使用帮助
      {
        path: '/help',
        name: 'Help',
        component: () => import('../views/public/Help.vue')
      },
      
      // --- 管理员模块 ---
      {
        path: 'admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      //数据统计路由 (整合进您的新结构)
      {
        path: 'admin/stats',
        name: 'AdminStats',
        component: () => import('../views/admin/Stats.vue')
      },
      {
        path: 'admin/venues',
        name: 'AdminVenues',
        component: () => import('../views/admin/Venues.vue')
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('../views/admin/UserManage.vue')
      },
      // 反馈管理
      {
        path: 'admin/feedback',
        name: 'AdminFeedback',
        component: () => import('../views/admin/FeedbackManage.vue')
      },
      
      // --- 维修工模块 ---
      {
        path: 'maintenance/work',
        name: 'MaintenanceWork',
        component: () => import('../views/maintenance/WorkOrders.vue') 
      },
      
      // --- 教练模块 ---
      {
        path: 'coach/courses',
        name: 'CoachCourses',
        component: () => import('../views/coach/MyCourses.vue')
      },
      {
        path: 'coach/students',
        name: 'CoachStudents',
        component: () => import('../views/coach/StudentManage.vue')
      },
      
      // 临时占位路由
      { path: 'student/fitness', component: () => import('../views/public/Home.vue') },
      { path: 'student/rehab', component: () => import('../views/public/Home.vue') },
      { path: 'admin/logs', component: () => import('../views/public/Home.vue') },
      
      // 修复：补全了 admin 前缀，以匹配侧边栏跳转路径
      {
        path: 'admin/pwd-reset',
        name: 'PwdResetManage',
        component: () => import('@/views/admin/PwdResetManage.vue'),
        meta: { title: '密码重置审核', requiresAuth: true, role: 'admin' }
      },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：只负责拦截未登录访问受保护页面的情况
// 不再拦截已登录用户访问登录页的情况
router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user');
  const whiteList = ['/login', '/register'];
  // 如果去的不是登录页，且没有用户信息，强制去登录
   if (!whiteList.includes(to.path) && !user) {
    next('/login');
  } else {
    next();
  }
})

export default router