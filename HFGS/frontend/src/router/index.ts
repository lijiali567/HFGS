import { createRouter, createWebHistory } from 'vue-router'
import type { RouteLocationNormalized } from 'vue-router'

let authSessionReady = false

function readStoredToken(): string {
  const raw = localStorage.getItem('token')
  if (raw == null) return ''
  const t = raw.trim()
  return t || ''
}

function metaFlag(to: RouteLocationNormalized, key: 'auth' | 'guest' | 'admin'): boolean {
  return to.matched.some(record => record.meta[key] === true)
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { guest: true } },
    {
      path: '/',
      component: () => import('@/layouts/MainLayout.vue'),
      meta: { auth: true },
      children: [
        { path: '', name: 'Home', component: () => import('@/views/Home.vue') },
        { path: 'account', name: 'Account', component: () => import('@/views/Account.vue') },
        { path: 'profile', name: 'Profile', component: () => import('@/views/Profile.vue') },
        { path: 'diet-plan', name: 'DietPlan', component: () => import('@/views/DietPlan.vue') },
        { path: 'recipe', name: 'Recipe', component: () => import('@/views/Recipe.vue') },
        { path: 'recipe/:id', name: 'RecipeDetail', component: () => import('@/views/RecipeDetail.vue') },
        { path: 'check-in', name: 'CheckIn', component: () => import('@/views/CheckIn.vue') },
        { path: 'nutrition', name: 'Nutrition', component: () => import('@/views/Nutrition.vue') },
        { path: 'forum', name: 'Forum', component: () => import('@/views/Forum.vue') },
        { path: 'health-records', name: 'HealthRecords', component: () => import('@/views/HealthRecords.vue') },
        { path: 'admin', name: 'Admin', component: () => import('@/views/Admin.vue'), meta: { admin: true } }
      ]
    }
  ]
})

router.beforeEach(async to => {
  const token = readStoredToken()
  if (!token) authSessionReady = false

  const needsAuth = metaFlag(to, 'auth')
  const isGuestRoute = metaFlag(to, 'guest')
  const needsAdmin = metaFlag(to, 'admin')

  const userStr = localStorage.getItem('user')
  const user = userStr ? JSON.parse(userStr) : null
  const isAdmin = user?.role === 'ADMIN'

  async function ensureSessionValid(): Promise<boolean> {
    if (!token) return false
    if (authSessionReady) return true
    const { validateSession } = await import('@/api/user')
    try {
      await validateSession()
      authSessionReady = true
      return true
    } catch {
      authSessionReady = false
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      return false
    }
  }

  if (isGuestRoute && token) {
    const ok = await ensureSessionValid()
    if (ok) return { path: '/' }
    return true
  }

  if (needsAuth) {
    if (!token) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    const ok = await ensureSessionValid()
    if (!ok) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  if (needsAdmin && !isAdmin) {
    return { path: '/' }
  }

  return true
})

export default router
