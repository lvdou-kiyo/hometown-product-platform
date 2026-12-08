export const roleLabels = { CUSTOMER: '家乡买家', SELLER: '入驻商家', ADMIN: '平台管理员' }

export const orderStatusLabels = {
  PENDING_PAYMENT: '待付款',
  PAID: '待发货',
  SHIPPED: '待收货',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
}

export const orderStatusTypes = {
  PENDING_PAYMENT: 'warning',
  PAID: 'primary',
  SHIPPED: 'primary',
  COMPLETED: 'success',
  CANCELLED: 'info',
}

export const productStatusLabels = { DRAFT: '草稿', ON_SALE: '在售', OFF_SALE: '已下架' }

export function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

export function roleHome(role) {
  if (role === 'ADMIN') return '/admin/dashboard'
  if (role === 'SELLER') return '/seller/dashboard'
  return '/home'
}
