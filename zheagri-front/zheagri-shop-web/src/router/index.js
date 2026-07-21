import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/HomeView.vue')
    },
    {
      path: '/products',
      name: 'products',
      component: () => import('@/views/ProductsView.vue')
    },
    {
      path: '/products/:id',
      name: 'product-detail',
      component: () => import('@/views/ProductDetailView.vue')
    },
    {
      path: '/trace',
      name: 'trace',
      component: () => import('@/views/TraceView.vue')
    },
    {
      path: '/sellers',
      name: 'sellers',
      component: () => import('@/views/SellerView.vue')
    },
    {
      path: '/farmer/register',
      name: 'farmer-register',
      component: () => import('@/views/FarmerRegisterView.vue')
    },
    {
      path: '/farmer/center',
      name: 'farmer-center',
      component: () => import('@/views/FarmerCenterView.vue')
    },
    {
      path: '/farmer/products/new',
      name: 'farmer-product-new',
      component: () => import('@/views/PublishProductView.vue')
    },
    {
      path: '/cart',
      name: 'cart',
      component: () => import('@/views/CartView.vue')
    },
    {
      path: '/checkout',
      name: 'checkout',
      component: () => import('@/views/CheckoutView.vue')
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue')
    }
  ]
})

export default router
