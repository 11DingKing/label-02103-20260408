import { describe, it, expect, vi, beforeEach } from 'vitest'
import { productApi } from './product'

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

describe('Product API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getList', () => {
    it('应该获取商品列表', async () => {
      const mockResponse = {
        code: 200,
        data: {
          list: [{ id: '1', name: '商品1', price: 99.99 }],
          total: 1,
          page: 1,
          pageSize: 10
        }
      }
      request.get.mockResolvedValue(mockResponse)

      const params = { page: 1, pageSize: 10 }
      const result = await productApi.getList(params)

      expect(request.get).toHaveBeenCalledWith('/products', { params })
      expect(result).toEqual(mockResponse)
    })

    it('应该支持关键字和分类筛选', async () => {
      const mockResponse = { code: 200, data: { list: [], total: 0 } }
      request.get.mockResolvedValue(mockResponse)

      const params = { keyword: '测试', category: '电子产品', page: 1, pageSize: 10 }
      await productApi.getList(params)

      expect(request.get).toHaveBeenCalledWith('/products', { params })
    })
  })

  describe('getById', () => {
    it('应该根据ID获取商品', async () => {
      const mockResponse = {
        code: 200,
        data: { id: 'prod001', name: '测试商品', price: 199.99 }
      }
      request.get.mockResolvedValue(mockResponse)

      const result = await productApi.getById('prod001')

      expect(request.get).toHaveBeenCalledWith('/products/prod001')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('create', () => {
    it('应该创建新商品', async () => {
      const mockResponse = {
        code: 200,
        message: '创建成功',
        data: { id: 'new001', name: '新商品' }
      }
      request.post.mockResolvedValue(mockResponse)

      const productData = {
        name: '新商品',
        price: 299.99,
        stock: 100,
        category: '电子产品'
      }
      const result = await productApi.create(productData)

      expect(request.post).toHaveBeenCalledWith('/products', productData)
      expect(result).toEqual(mockResponse)
    })
  })

  describe('update', () => {
    it('应该更新商品信息', async () => {
      const mockResponse = {
        code: 200,
        message: '更新成功',
        data: { id: 'prod001', name: '更新后的商品' }
      }
      request.put.mockResolvedValue(mockResponse)

      const productData = { name: '更新后的商品', price: 399.99 }
      const result = await productApi.update('prod001', productData)

      expect(request.put).toHaveBeenCalledWith('/products/prod001', productData)
      expect(result).toEqual(mockResponse)
    })
  })

  describe('delete', () => {
    it('应该删除商品', async () => {
      const mockResponse = { code: 200, message: '删除成功' }
      request.delete.mockResolvedValue(mockResponse)

      const result = await productApi.delete('prod001')

      expect(request.delete).toHaveBeenCalledWith('/products/prod001')
      expect(result).toEqual(mockResponse)
    })
  })

  describe('getCategories', () => {
    it('应该获取分类列表', async () => {
      const mockResponse = {
        code: 200,
        data: ['电子产品', '服装', '食品']
      }
      request.get.mockResolvedValue(mockResponse)

      const result = await productApi.getCategories()

      expect(request.get).toHaveBeenCalledWith('/products/categories')
      expect(result).toEqual(mockResponse)
    })
  })
})
