import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  // 首页
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/home/Index.vue'),
    meta: { title: '首页', requiresAuth: false }
  },
  
  // 登录页
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  
  // 注册页
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  
  // 菜品模块
  {
    path: '/dish',
    name: 'Dish',
    component: () => import('../views/dish/Index.vue'),
    meta: { title: '菜品列表', requiresAuth: false }
  },
  
  // 菜品详情
  {
    path: '/dish/:id',
    name: 'DishDetail',
    component: () => import('../views/dish/Detail.vue'),
    meta: { title: '菜品详情', requiresAuth: false },
    props: true
  },
  
  // 购物车
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/cart/Index.vue'),
    meta: { title: '购物车', requiresAuth: true }
  },
  
  // 订单模块
  {
    path: '/order',
    name: 'Order',
    component: () => import('../views/order/Index.vue'),
    meta: { title: '订单列表', requiresAuth: true }
  },
  
  // 订单详情
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('../views/order/Detail.vue'),
    meta: { title: '订单详情', requiresAuth: true },
    props: true
  },
  
  // 个人中心
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/profile/index.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/404.vue'),
    meta: { title: '页面不存在' }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || '订餐系统'
  
  // 检查是否需要登录
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth === true)
  const isAuthenticated = localStorage.getItem('token')
  
  if (requiresAuth && !isAuthenticated) {
    // 需要登录但未登录，跳转到登录页
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
