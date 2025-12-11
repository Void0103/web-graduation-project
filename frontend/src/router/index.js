import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/exam/paper/:paperId',
    name: 'Exam',
    component: () => import('@/views/Exam.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/exam/continue/:recordId',
    name: 'ContinueExam',
    component: () => import('@/views/Exam.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/exam/result/:recordId',
    name: 'ExamResult',
    component: () => import('@/views/ExamResult.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'papers',
        name: 'AdminPapers',
        component: () => import('@/views/admin/PaperManagement.vue')
      },
      {
        path: 'questions',
        name: 'AdminQuestions',
        component: () => import('@/views/admin/QuestionManagement.vue')
      },
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue')
      }
    ]
  },
  {
    path: '/wrong-questions',
    name: 'WrongQuestions',
    component: () => import('@/views/WrongQuestions.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/my-records',
    name: 'MyRecords',
    component: () => import('@/views/MyRecords.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/papers',
    name: 'PaperSelection',
    component: () => import('@/views/PaperSelection.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && authStore.userInfo?.role !== 'ADMIN') {
    next({ name: 'Home' })
    ElMessage.warning('需要管理员权限')
  } else {
    next()
  }
})

export default router
