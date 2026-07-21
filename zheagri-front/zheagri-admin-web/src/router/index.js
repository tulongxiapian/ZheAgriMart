import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '@/layout/AdminLayout.vue'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: AdminLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/Workbench.vue'), meta: { title: '经营看板' } },
      { path: 'product/list', name: 'ProductList', component: () => import('@/views/product/ProductList.vue'), meta: { title: '商品管理' } },
      { path: 'order/list', name: 'OrderList', component: () => import('@/views/order/OrderList.vue'), meta: { title: '订单管理' } },
      { path: 'stock/monitor', name: 'StockMonitor', component: () => import('@/views/stock/StockMonitor.vue'), meta: { title: '库存监控' } },
      { path: 'trace/list', name: 'TraceList', component: () => import('@/views/trace/TraceList.vue'), meta: { title: '溯源管理' } },
      { path: 'supplier/list', name: 'SupplierList', component: () => import('@/views/supplier/SupplierList.vue'), meta: { title: '卖家管理' } },
      { path: 'marketing/list', name: 'MarketingList', component: () => import('@/views/marketing/MarketingList.vue'), meta: { title: '营销活动' } },
      { path: 'logistics/list', name: 'LogisticsList', component: () => import('@/views/logistics/LogisticsList.vue'), meta: { title: '物流配送' } },
      { path: 'settlement/list', name: 'SettlementList', component: () => import('@/views/settlement/SettlementList.vue'), meta: { title: '财务结算' } },
      { path: 'statistics/index', name: 'Statistics', component: () => import('@/views/statistics/StatisticsView.vue'), meta: { title: '经营统计' } },
      { path: 'system/users', name: 'SystemUsers', component: () => import('@/views/system/UserRole.vue'), meta: { title: '用户与角色' } },
      { path: 'system/middleware', name: 'MiddlewareConsole', component: () => import('@/views/system/MiddlewareConsole.vue'), meta: { title: '中间件控制台' } }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.meta.public) {
    return true
  }
  if (!userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
