import request from './request'

export const categoryApi = {
  getList(params) {
    return request.get('/categories', { params })
  },
  
  getActiveList() {
    return request.get('/categories/active')
  },
  
  getById(id) {
    return request.get(`/categories/${id}`)
  },
  
  create(data) {
    return request.post('/categories', data)
  },
  
  update(id, data) {
    return request.put(`/categories/${id}`, data)
  },
  
  delete(id) {
    return request.delete(`/categories/${id}`)
  }
}
