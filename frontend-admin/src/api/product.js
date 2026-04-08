import request from './request'

export const productApi = {
  getList(params) {
    return request.get('/products', { params })
  },
  
  getById(id) {
    return request.get(`/products/${id}`)
  },
  
  create(data) {
    return request.post('/products', data)
  },
  
  update(id, data) {
    return request.put(`/products/${id}`, data)
  },
  
  delete(id) {
    return request.delete(`/products/${id}`)
  },
  
  getCategories() {
    return request.get('/products/categories')
  }
}
