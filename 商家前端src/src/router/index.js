import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  // 登录页
  { 
    path: '/login', 
    name: 'Login', 
    component: () => import('../views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  
  // 根路径重定向到首页
  { 
    path: '/', 
    redirect: '/home'
  },
  
  // 首页
  { 
    path: '/home', 
    name: 'Home', 
    component: () => import('../views/home/Index.vue'),
    meta: { title: '首页' }
  },
  
  // 菜品管理首页
  { 
    path: '/dish', 
    name: 'DishList', 
    component: () => import('../views/dish/Index.vue'),
    meta: { title: '菜品管理' }
  },
  
  // 添加菜品
  { 
    path: '/dish/add', 
    name: 'AddDish', 
    component: () => import('../views/dish/Edit.vue'),
    meta: { title: '添加菜品' }
  },
  
  // 编辑菜品
  { 
    path: '/dish/edit/:id', 
    name: 'EditDish', 
    component: () => import('../views/dish/Edit.vue'),
    meta: { title: '编辑菜品' },
    props: true
  },
  
  // 订单管理列表
  { 
    path: '/order', 
    name: 'OrderList', 
    component: () => import('../views/order/Index.vue'),
    meta: { title: '订单管理' }
  },
  
  // 订单详情
  { 
    path: '/order/detail/:id', 
    name: 'OrderDetail', 
    component: () => import('../views/order/Detail.vue'),
    meta: { title: '订单详情' },
    props: true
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
  document.title = to.meta.title || '商家管理系统'
  
  // 检查是否需要登录
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth !== false)
  const isAuthenticated = localStorage.getItem('token')
  
  if (requiresAuth && !isAuthenticated) {
    // 需要登录但未登录，跳转到登录页
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router