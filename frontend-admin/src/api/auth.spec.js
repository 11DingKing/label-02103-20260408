import { describe, it, expect, vi, beforeEach } from 'vitest'
import { authApi } from './auth'

// Mock the request module
vi.mock('./request', () => ({
  default: {
    post: vi.fn(),
    get: vi.fn()
  }
}))

import request from './request'

describe('Auth API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('login', () => {
    it('应该发送正确的登录请求', async () => {
      const mockResponse = {
        code: 200,
        data: { token: 'test-token', username: 'admin', role: 'ADMIN' }
      }
      request.post.mockResolvedValue(mockResponse)

      const credentials = { username: 'admin', password: 'admin123' }
      const result = await authApi.login(credentials)

      expect(request.post).toHaveBeenCalledWith('/auth/login', credentials)
      expect(result).toEqual(mockResponse)
    })

    it('登录失败应该抛出错误', async () => {
      const error = new Error('用户名或密码错误')
      request.post.mockRejectedValue(error)

      await expect(authApi.login({ username: 'test', password: 'wrong' }))
        .rejects.toThrow('用户名或密码错误')
    })
  })

  describe('logout', () => {
    it('应该发送登出请求', async () => {
      const mockResponse = { code: 200, message: '登出成功' }
      request.post.mockResolvedValue(mockResponse)

      const result = await authApi.logout()

      expect(request.post).toHaveBeenCalledWith('/auth/logout')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getUserInfo', () => {
    it('应该获取当前用户信息', async () => {
      const mockResponse = {
        code: 200,
        data: { id: '1', username: 'admin', role: 'ADMIN' }
      }
      request.get.mockResolvedValue(mockResponse)

      const result = await authApi.getUserInfo()

      expect(request.get).toHaveBeenCalledWith('/auth/info')
      expect(result).toEqual(mockResponse)
    })
  })
})
