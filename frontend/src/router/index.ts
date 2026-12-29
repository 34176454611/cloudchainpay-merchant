import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import ApiKeysView from '../views/ApiKeysView.vue'
import { hasPortalCredentials } from '../services/api'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: DashboardView },
    { path: '/api-keys', name: 'api-keys', component: ApiKeysView },
  ],
})

router.beforeEach((to) => {
  if (to.path === '/api-keys' && !hasPortalCredentials()) {
    return { path: '/', query: { redirect: to.fullPath } }
  }
})

export default router
