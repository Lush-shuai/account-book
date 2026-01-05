import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/pages/LoginPage.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/pages/HomePage.vue'),
    meta: { title: '首页', requiresAuth: true }
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('@/pages/StatisticsPage.vue'),
    meta: { title: '统计', requiresAuth: true }
  },
  {
    path: '/category',
    name: 'Category',
    component: () => import('@/pages/CategoryPage.vue'),
    meta: { title: '分类管理', requiresAuth: true }
  },
  {
    path: '/account',
    name: 'Account',
    component: () => import('@/pages/AccountPage.vue'),
    meta: { title: '账户管理', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/pages/ProfilePage.vue'),
    meta: { title: '我的', requiresAuth: true }
  },
  {
    path: '/transaction/add',
    name: 'TransactionAdd',
    component: () => import('@/pages/TransactionPage.vue'),
    meta: { title: '记一笔', requiresAuth: true }
  },
  {
    path: '/transaction/edit/:id',
    name: 'TransactionEdit',
    component: () => import('@/pages/TransactionPage.vue'),
    meta: { title: '编辑记账', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title as string || '记账小程序'
  
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth as boolean
  
  if (requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/home')
  } else {
    next()
  }
})

export default router
