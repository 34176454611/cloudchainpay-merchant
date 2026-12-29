import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import ApiKeysView from '../views/ApiKeysView.vue'
import ReceiptsView from '../views/ReceiptsView.vue'
import PaymentsView from '../views/PaymentsView.vue'
import PaymentIntentCreateView from '../views/PaymentIntentCreateView.vue'
import MerchantProfileView from '../views/MerchantProfileView.vue'
import { hasPortalCredentials } from '../services/api'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: DashboardView },
    { path: '/payments', name: 'payments', component: PaymentsView },
    { path: '/payments/create', name: 'payment-create', component: PaymentIntentCreateView },
    { path: '/api-keys', name: 'api-keys', component: ApiKeysView },
    { path: '/receipts', name: 'receipts', component: ReceiptsView },
    { path: '/merchant-profile', name: 'merchant-profile', component: MerchantProfileView },
  ],
})
router.beforeEach((to) => {
  if (to.path !== '/' && !hasPortalCredentials()) return { path: '/', query: { redirect: to.fullPath } }
})
export default router
