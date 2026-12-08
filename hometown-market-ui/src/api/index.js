import http from './http'

export const authApi = {
  captcha: () => http.get('/auth/captcha'),
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  me: () => http.get('/auth/me'),
}

export const productApi = {
  page: (params) => http.get('/products', { params }),
  detail: (id) => http.get(`/products/${id}`),
  reviews: (id) => http.get(`/products/${id}/reviews`),
}

export const categoryApi = {
  list: () => http.get('/categories'),
  create: (data) => http.post('/categories', data),
  update: (id, data) => http.put(`/categories/${id}`, data),
}

export const cartApi = {
  list: () => http.get('/cart'),
  add: (data) => http.post('/cart', data),
  update: (id, quantity) => http.put(`/cart/${id}`, { quantity }),
  remove: (id) => http.delete(`/cart/${id}`),
}

export const addressApi = {
  list: () => http.get('/addresses'),
  create: (data) => http.post('/addresses', data),
  update: (id, data) => http.put(`/addresses/${id}`, data),
  remove: (id) => http.delete(`/addresses/${id}`),
}

export const orderApi = {
  page: (params) => http.get('/orders', { params }),
  detail: (id) => http.get(`/orders/${id}`),
  checkout: (data) => http.post('/orders', data),
  pay: (id) => http.post(`/orders/${id}/payment`),
  cancel: (id) => http.put(`/orders/${id}/cancel`),
  confirm: (id) => http.put(`/orders/${id}/confirm`),
  review: (id, data) => http.post(`/orders/${id}/reviews`, data),
}

export const sellerApi = {
  dashboard: () => http.get('/seller/dashboard'),
  shop: () => http.get('/seller/shop'),
  products: (params) => http.get('/seller/products', { params }),
  createProduct: (data) => http.post('/seller/products', data),
  updateProduct: (id, data) => http.put(`/seller/products/${id}`, data),
  changeProductStatus: (id, status) => http.put(`/seller/products/${id}/status`, { status }),
  orders: (params) => http.get('/seller/orders', { params }),
  ship: (id, trackingNo) => http.put(`/seller/orders/${id}/ship`, { trackingNo }),
}

export const adminApi = {
  dashboard: () => http.get('/admin/dashboard'),
  orders: (params) => http.get('/admin/orders', { params }),
  users: (params) => http.get('/admin/users', { params }),
  changeUserStatus: (id, status) => http.put(`/admin/users/${id}/status`, { status }),
  shops: (params) => http.get('/admin/shops', { params }),
  auditShop: (id, data) => http.put(`/admin/shops/${id}/status`, data),
}

export const userApi = {
  profile: () => http.get('/users/profile'),
  updateProfile: (data) => http.put('/users/profile', data),
}

export const notificationApi = {
  page: (params) => http.get('/notifications', { params }),
  unreadCount: () => http.get('/notifications/unread-count'),
  read: (id) => http.put(`/notifications/${id}/read`),
  readAll: () => http.put('/notifications/read-all'),
}
