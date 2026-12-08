import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue'), meta: { public: true, title: '登录' } },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue'), meta: { public: true, title: '注册' } },
  {
    path: '/',
    component: () => import('../layouts/AppLayout.vue'),
    children: [
      { path: '', name: 'home-redirect', redirect: () => { const auth = useAuthStore(); return auth.role === 'ADMIN' ? '/admin/dashboard' : auth.role === 'SELLER' ? '/seller/dashboard' : '/home' } },
      { path: 'home', name: 'home', component: () => import('../views/HomeView.vue'), meta: { roles: ['CUSTOMER'], title: '家乡好物' } },
      { path: 'shop', name: 'shop', component: () => import('../views/ProductListView.vue'), meta: { roles: ['CUSTOMER'], title: '全部商品' } },
      { path: 'products/:id', name: 'product-detail', component: () => import('../views/ProductDetailView.vue'), meta: { roles: ['CUSTOMER', 'SELLER', 'ADMIN'], title: '商品详情' } },
      { path: 'cart', name: 'cart', component: () => import('../views/CartView.vue'), meta: { roles: ['CUSTOMER'], title: '购物车' } },
      { path: 'checkout', name: 'checkout', component: () => import('../views/CheckoutView.vue'), meta: { roles: ['CUSTOMER'], title: '确认订单' } },
      { path: 'orders', name: 'orders', component: () => import('../views/OrderListView.vue'), meta: { roles: ['CUSTOMER'], title: '我的订单' } },
      { path: 'orders/:id', name: 'order-detail', component: () => import('../views/OrderDetailView.vue'), meta: { roles: ['CUSTOMER', 'SELLER', 'ADMIN'], title: '订单详情' } },
      { path: 'addresses', name: 'addresses', component: () => import('../views/AddressView.vue'), meta: { roles: ['CUSTOMER'], title: '收货地址' } },
      { path: 'notifications', name: 'notifications', component: () => import('../views/NotificationsView.vue'), meta: { title: '通知中心' } },
      { path: 'profile', name: 'profile', component: () => import('../views/ProfileView.vue'), meta: { title: '个人资料' } },
      { path: 'seller/dashboard', name: 'seller-dashboard', component: () => import('../views/seller/SellerDashboardView.vue'), meta: { roles: ['SELLER'], title: '商家概览' } },
      { path: 'seller/products', name: 'seller-products', component: () => import('../views/seller/SellerProductsView.vue'), meta: { roles: ['SELLER'], title: '商品管理' } },
      { path: 'seller/orders', name: 'seller-orders', component: () => import('../views/seller/SellerOrdersView.vue'), meta: { roles: ['SELLER'], title: '订单发货' } },
      { path: 'admin/dashboard', name: 'admin-dashboard', component: () => import('../views/admin/AdminDashboardView.vue'), meta: { roles: ['ADMIN'], title: '平台概览' } },
      { path: 'admin/orders', name: 'admin-orders', component: () => import('../views/admin/AdminOrdersView.vue'), meta: { roles: ['ADMIN'], title: '全部订单' } },
      { path: 'admin/users', name: 'admin-users', component: () => import('../views/admin/AdminUsersView.vue'), meta: { roles: ['ADMIN'], title: '用户管理' } },
      { path: 'admin/categories', name: 'admin-categories', component: () => import('../views/admin/AdminCategoriesView.vue'), meta: { roles: ['ADMIN'], title: '分类管理' } },
      { path: 'admin/shops', name: 'admin-shops', component: () => import('../views/admin/AdminShopsView.vue'), meta: { roles: ['ADMIN'], title: '商家审核' } },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFoundView.vue'), meta: { public: true, title: '页面不存在' } },
]

const router = createRouter({ history: createWebHistory(), routes, scrollBehavior: () => ({ top: 0 }) })

router.beforeEach((to) => {
  document.title = `${to.meta.title || '家乡好物'} | 家乡特色产品交易平台`
  const auth = useAuthStore()
  if (to.meta.public) {
    if (auth.isLoggedIn && ['login', 'register'].includes(to.name)) return '/'
    return true
  }
  if (!auth.isLoggedIn) return { name: 'login', query: { redirect: to.fullPath } }
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) return '/'
  return true
})

export default router
