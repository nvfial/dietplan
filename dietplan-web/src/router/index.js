import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/DashboardPage.vue'),
    meta: { title: '数据看板' }
  },
  {
    path: '/calendar',
    name: 'Calendar',
    component: () => import('@/views/MealCalendarPage.vue'),
    meta: { title: '配餐日历' }
  },
  {
    path: '/templates',
    name: 'Templates',
    component: () => import('@/views/TemplatesPage.vue'),
    meta: { title: '配餐模板' }
  },
  {
    path: '/ingredients',
    name: 'Ingredients',
    component: () => import('@/views/IngredientsPage.vue'),
    meta: { title: '食材库' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/ProfilePage.vue'),
    meta: { title: '个人档案' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
