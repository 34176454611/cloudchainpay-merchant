import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import ApiKeysView from '../views/ApiKeysView.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: DashboardView },
    { path: '/api-keys', name: 'api-keys', component: ApiKeysView },
  ],
})
