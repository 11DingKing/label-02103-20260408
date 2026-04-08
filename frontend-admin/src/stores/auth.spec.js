import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from './auth'

// Mock the auth API
vi.mock('@/api/auth', () => ({
  authApi: {
    login: vi.fn(),
    logout: vi.fn(),
    getUserInfo: vi.fn()
  }
}))

import { authApi } from '@/api/auth'

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    localStorage.getItem.mockReturnValue(null)
  })

  describe('初始状态', () => {
    it('初始状态应该为空', () => {
      const store = useAuthStore()
      
      expect(store.token).toBe('')
      expect(store.username).toBe('')
      expect(store.role).toBe('')
      expect(store.isLoggedIn).toBe(false)
      expect(store.isAdmin).toBe(false)
    })

    it('应该从localStorage读取初始状态', () => {
      localStorage.getItem.mockImplementation((key) => {
        const data = {
          token: 'stored-token',
          username: 'stored-user',
          role: 'ADMIN'
        }
        return data[key] || null
      })

      const store = useAuthStore()
      
      expect(store.token).toBe('stored-token')
      expect(store.username).toBe('stored-user')
      expect(store.role).toBe('ADMIN')
    })
  })

  describe('计算属性', () => {
    it('isLoggedIn 应该在有token时返回true', () => {
      localStorage.getItem.mockImplementation((key) => {
        if (key === 'token') return 'valid-token'
        return null
      })

      const store = useAuthStore()
      expect(store.isLoggedIn).toBe(true)
    })

    it('isAdmin 应该在角色为ADMIN时返回true', () => {
      localStorage.getItem.mockImplementation((key) => {
        if (key === 'role') return 'ADMIN'
        return null
      })

      const store = useAuthStore()
      expect(store.isAdmin).toBe(true)
    })

    it('isAdmin 应该在角色为USER时返回false', () => {
      localStorage.getItem.mockImplementation((key) => {
        if (key === 'role') return 'USER'
        return null
      })

      const store = useAuthStore()
      expect(store.isAdmin).toBe(false)
    })
  })

  describe('login', () => {
    it('登录成功应该更新状态和localStorage', async () => {
      const mockResponse = {
        data: {
          token: 'new-token',
          username: 'testuser',
          role: 'USER'
        }
      }
      authApi.login.mockResolvedValue(mockResponse)

      const store = useAuthStore()
      const result = await store.login({ username: 'testuser', password: 'password' })

      expect(authApi.login).toHaveBeenCalledWith({ username: 'testuser', password: 'password' })
      expect(store.token).toBe('new-token')
      expect(store.username).toBe('testuser')
      expect(store.role).toBe('USER')
      expect(localStorage.setItem).toHaveBeenCalledWith('token', 'new-token')
      expect(localStorage.setItem).toHaveBeenCalledWith('username', 'testuser')
      expect(localStorage.setItem).toHaveBeenCalledWith('role', 'USER')
      expect(result).toEqual(mockResponse)
    })

    it('登录失败应该抛出错误', async () => {
      const error = new Error('登录失败')
      authApi.login.mockRejectedValue(error)

      const store = useAuthStore()
      
      await expect(store.login({ username: 'test', password: 'wrong' }))
        .rejects.toThrow('登录失败')
    })
  })

  describe('logout', () => {
    it('登出应该清除状态和localStorage', () => {
      localStorage.getItem.mockImplementation((key) => {
        const data = {
          token: 'existing-token',
          username: 'existing-user',
          role: 'USER'
        }
        return data[key] || null
      })

      const store = useAuthStore()
      store.logout()

      expect(store.token).toBe('')
      expect(store.username).toBe('')
      expect(store.role).toBe('')
      expect(localStorage.removeItem).toHaveBeenCalledWith('token')
      expect(localStorage.removeItem).toHaveBeenCalledWith('username')
      expect(localStorage.removeItem).toHaveBeenCalledWith('role')
    })
  })
})
