import { createRouter, createWebHistory } from 'vue-router'
import { hasPortalCredentials } from '../services/api'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: () => import('../views/DashboardView.vue') },
    { path: '/payments', name: 'payments', component: () => import('../views/PaymentsView.vue') },
    { path: '/payments/create', name: 'payment-create', component: () => import('../views/PaymentIntentCreateView.vue') },
    { path: '/api-keys', name: 'api-keys', component: () => import('../views/ApiKeysView.vue') },
    { path: '/receipts', name: 'receipts', component: () => import('../views/ReceiptsView.vue') },
    { path: '/merchant-profile', name: 'merchant-profile', component: () => import('../views/MerchantProfileView.vue') },
  ],
})
router.beforeEach((to) => {
  if (to.path !== '/' && !hasPortalCredentials()) return { path: '/', query: { redirect: to.fullPath } }
})
export default router
