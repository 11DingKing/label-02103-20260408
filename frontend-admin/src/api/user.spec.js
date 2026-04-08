import { describe, it, expect, vi, beforeEach } from 'vitest'
import { userApi } from './user'

// Mock the request module
vi.mock('./request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

import request from './request'

describe('User API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getList', () => {
    it('应该获取用户列表', async () => {
      const mockResponse = {
        code: 200,
        data: {
          list: [{ id: '1', username: 'user1' }],
          total: 1,
          page: 1,
          pageSize: 10
        }
      }
      request.get.mockResolvedValue(mockResponse)

      const params = { page: 1, pageSize: 10 }
      const result = await userApi.getList(params)

      expect(request.get).toHaveBeenCalledWith('/users', { params })
      expect(result).toEqual(mockResponse)
    })

    it('应该支持关键字搜索', async () => {
      const mockResponse = { code: 200, data: { list: [], total: 0 } }
      request.get.mockResolvedValue(mockResponse)

      const params = { keyword: 'test', page: 1, pageSize: 10 }
      await userApi.getList(params)

      expect(request.get).toHaveBeenCalledWith('/users', { params })
    })
  })

  describe('getById', () => {
    it('应该根据ID获取用户', async () => {
      const mockResponse = {
        code: 200,
        data: { id: 'user001', username: 'testuser' }
      }
      request.get.mockResolvedValue(mockResponse)

      const result = await userApi.getById('user001')

      expect(request.get).toHaveBeenCalledWith('/users/user001')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('create', () => {
    it('应该创建新用户', async () => {
      const mockResponse = {
        code: 200,
        message: '创建成功',
        data: { id: 'new001', username: 'newuser' }
      }
      request.post.mockResolvedValue(mockResponse)

      const userData = {
        username: 'newuser',
        password: 'password123',
        email: 'new@test.com'
      }
      const result = await userApi.create(userData)

      expect(request.post).toHaveBeenCalledWith('/users', userData)
      expect(result).toEqual(mockResponse)
    })
  })

  describe('update', () => {
    it('应该更新用户信息', async () => {
      const mockResponse = {
        code: 200,
        message: '更新成功',
        data: { id: 'user001', username: 'updateduser' }
      }
      request.put.mockResolvedValue(mockResponse)

      const userData = { username: 'updateduser', email: 'updated@test.com' }
      const result = await userApi.update('user001', userData)

      expect(request.put).toHaveBeenCalledWith('/users/user001', userData)
      expect(result).toEqual(mockResponse)
    })
  })

  describe('delete', () => {
    it('应该删除用户', async () => {
      const mockResponse = { code: 200, message: '删除成功' }
      request.delete.mockResolvedValue(mockResponse)

      const result = await userApi.delete('user001')

      expect(request.delete).toHaveBeenCalledWith('/users/user001')
      expect(result).toEqual(mockResponse)
    })
  })
})
