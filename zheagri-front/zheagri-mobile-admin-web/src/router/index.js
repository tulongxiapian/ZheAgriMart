import { createRouter, createWebHistory } from 'vue-router'
import MobileLayout from '@/layout/MobileLayout.vue'
import { useSessionStore } from '@/stores/session'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true, title: '注册' }
  },
  {
    path: '/',
    component: MobileLayout,
    redirect: '/home',
    children: [
      { path: 'home', name: 'Home', component: () => import('@/views/Home.vue'), meta: { title: '首页', tab: true } },
      { path: 'market', name: 'Market', component: () => import('@/views/Products.vue'), meta: { title: '选购', tab: true, consumer: true } },
      { path: 'orders', name: 'Orders', component: () => import('@/views/Orders.vue'), meta: { title: '订单', tab: true } },
      { path: 'farmer', name: 'FarmerCenter', component: () => import('@/views/FarmerCenter.vue'), meta: { title: '农户中心', tab: true } },
      { path: 'farmer/publish', name: 'FarmerPublish', component: () => import('@/views/FarmerPublish.vue'), meta: { title: '发布农产品', role: 'farmer' } },
      { path: 'farmer/product/:id/edit', name: 'FarmerProductEdit', component: () => import('@/views/FarmerProductEdit.vue'), meta: { title: '修改农产品', role: 'farmer' } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/Profile.vue'), meta: { title: '我的', tab: true } }
    ]
  },
  { path: '/products', redirect: '/market' },
  { path: '/tasks', redirect: '/home' },
  { path: '/stock', redirect: '/farmer' },
  { path: '/trace', redirect: '/market' },
  { path: '/suppliers', redirect: '/market' },
  { path: '/settlements', redirect: '/farmer' },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/home'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const session = useSessionStore()
  document.title = to.meta.title ? to.meta.title + ' - 浙江农品移动平台' : '浙江农品移动平台'
  if (to.meta.public) return true
  if (!session.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.role === 'farmer' && !session.isFarmer) {
    return { path: '/farmer' }
  }
  if (to.meta.consumer && session.isFarmer) {
    return true
  }
  return true
})

export default router
