import { describe, it, expect, vi, beforeEach } from 'vitest'
import { createRouter, createWebHistory } from 'vue-router'

// Mock auth store
vi.mock('@/stores/auth', () => ({
  useAuthStore: vi.fn()
}))

import { useAuthStore } from '@/stores/auth'

describe('Router', () => {
  let router

  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('路由守卫', () => {
    it('未登录时访问受保护页面应跳转到登录页', async () => {
      useAuthStore.mockReturnValue({
        isLoggedIn: false
      })

      const routes = [
        { path: '/login', name: 'Login', component: { template: '<div>Login</div>' }, meta: { requiresAuth: false } },
        { path: '/dashboard', name: 'Dashboard', component: { template: '<div>Dashboard</div>' }, meta: { requiresAuth: true } }
      ]

      router = createRouter({
        history: createWebHistory(),
        routes
      })

      router.beforeEach((to, from, next) => {
        const authStore = useAuthStore()
        if (to.meta.requiresAuth !== false && !authStore.isLoggedIn) {
          next('/login')
        } else {
          next()
        }
      })

      await router.push('/dashboard')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/login')
    })

    it('已登录时访问登录页应跳转到仪表盘', async () => {
      useAuthStore.mockReturnValue({
        isLoggedIn: true
      })

      const routes = [
        { path: '/login', name: 'Login', component: { template: '<div>Login</div>' }, meta: { requiresAuth: false } },
        { path: '/dashboard', name: 'Dashboard', component: { template: '<div>Dashboard</div>' }, meta: { requiresAuth: true } }
      ]

      router = createRouter({
        history: createWebHistory(),
        routes
      })

      router.beforeEach((to, from, next) => {
        const authStore = useAuthStore()
        if (to.path === '/login' && authStore.isLoggedIn) {
          next('/dashboard')
        } else {
          next()
        }
      })

      await router.push('/login')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/dashboard')
    })

    it('已登录时可以正常访问受保护页面', async () => {
      useAuthStore.mockReturnValue({
        isLoggedIn: true
      })

      const routes = [
        { path: '/login', name: 'Login', component: { template: '<div>Login</div>' }, meta: { requiresAuth: false } },
        { path: '/dashboard', name: 'Dashboard', component: { template: '<div>Dashboard</div>' }, meta: { requiresAuth: true } },
        { path: '/users', name: 'Users', component: { template: '<div>Users</div>' }, meta: { requiresAuth: true } }
      ]

      router = createRouter({
        history: createWebHistory(),
        routes
      })

      router.beforeEach((to, from, next) => {
        const authStore = useAuthStore()
        if (to.meta.requiresAuth !== false && !authStore.isLoggedIn) {
          next('/login')
        } else {
          next()
        }
      })

      await router.push('/users')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/users')
    })
  })

  describe('路由配置', () => {
    it('根路径应该重定向到仪表盘', async () => {
      useAuthStore.mockReturnValue({
        isLoggedIn: true
      })

      const routes = [
        { path: '/', redirect: '/dashboard' },
        { path: '/dashboard', name: 'Dashboard', component: { template: '<div>Dashboard</div>' } }
      ]

      router = createRouter({
        history: createWebHistory(),
        routes
      })

      await router.push('/')
      await router.isReady()

      expect(router.currentRoute.value.path).toBe('/dashboard')
    })
  })
})
