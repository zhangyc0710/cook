<template>
  <div class="home-container">
    <!-- 头部导航 -->
    <header class="home-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">订餐系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item active">首页</router-link>
          <router-link to="/dish" class="nav-item">菜品列表</router-link>
          <router-link to="/cart" class="nav-item" v-if="isAuthenticated">购物车</router-link>
          <router-link to="/order" class="nav-item" v-if="isAuthenticated">我的订单</router-link>
          <router-link to="/profile" class="nav-item" v-if="isAuthenticated">个人中心</router-link>
          <router-link to="/login" class="nav-item" v-else>登录</router-link>
          <router-link to="/register" class="nav-item" v-if="!isAuthenticated">注册</router-link>
        </nav>
        
        <div class="user-info" v-if="isAuthenticated">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </div>
    </header>
    
    <!-- 轮播图 -->
    <section class="banner">
      <div class="banner-content">
        <h1>欢迎使用订餐系统</h1>
        <p>丰富美食，快速配送</p>
        <router-link to="/dish" class="order-now-btn">立即点餐</router-link>
      </div>
    </section>
    
    <!-- 特色菜品 -->
    <section class="featured-dishes">
      <div class="container">
        <h2 class="section-title">特色菜品</h2>
        
        <div class="dishes-grid">
          <div 
            v-for="dish in featuredDishes" 
            :key="dish.dishId"
            class="dish-card"
            @click="viewDishDetails(dish.dishId)"
          >
            <div class="dish-image">
              <!-- 如果有图片可以显示 -->
              <div class="dish-placeholder">{{ dish.dishName.charAt(0) }}</div>
            </div>
            <div class="dish-info">
              <h3 class="dish-name">{{ dish.dishName }}</h3>
              <p class="dish-description">{{ dish.dishDescription }}</p>
              <div class="dish-price">¥{{ dish.price }}</div>
              <div class="dish-status">
                <span v-if="dish.status === 1" class="status-available">可售</span>
                <span v-else class="status-unavailable">售罄</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="view-all">
          <router-link to="/dish" class="view-all-link">查看全部菜品 →</router-link>
        </div>
      </div>
    </section>
    
    <!-- 页脚 -->
    <footer class="home-footer">
      <div class="footer-content">
        <p>&copy; 2024 订餐系统. 保留所有权利.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { dishApi } from '../../api/dish'

const router = useRouter()

// 用户信息
const userInfo = ref({
  username: localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).username : '用户'
})

// 登录状态
const isAuthenticated = ref(!!localStorage.getItem('token'))

// 特色菜品列表
const featuredDishes = ref([])

// 加载特色菜品
onMounted(async () => {
  try {
    // 调用菜品API获取前8个菜品作为特色菜品
    const response = await dishApi.pageQueryDish({
      pageNum: 1,
      pageSize: 8,
      // 不传递merchantId，表示查询所有商家的菜品
      status: 1  // 只查询上架状态的菜品
    })
    featuredDishes.value = response.data.list
  } catch (error) {
    console.error('获取特色菜品失败:', error)
  }
})

// 查看菜品详情
const viewDishDetails = (dishId) => {
  router.push(`/dish/${dishId}`)
}

// 退出登录
const handleLogout = () => {
  // 清除本地存储的token和用户信息
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  // 跳转到登录页面
  router.push('/login')
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 头部样式 */
.home-header {
  background-color: #3498db;
  color: white;
  padding: 15px 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo a {
  font-size: 1.5rem;
  font-weight: 700;
  color: white;
  text-decoration: none;
}

.nav-menu {
  display: flex;
  gap: 30px;
}

.nav-item {
  color: white;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s;
}

.nav-item:hover, .nav-item.active {
  color: #ecf0f1;
  border-bottom: 2px solid white;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.welcome-text {
  font-weight: 500;
}

.logout-btn {
  background-color: transparent;
  color: white;
  border: 1px solid white;
  padding: 5px 15px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.logout-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

/* 轮播图样式 */
.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 100px 0;
  text-align: center;
}

.banner-content h1 {
  font-size: 3rem;
  margin-bottom: 20px;
}

.banner-content p {
  font-size: 1.2rem;
  margin-bottom: 30px;
}

.order-now-btn {
  background-color: #2ecc71;
  color: white;
  padding: 12px 30px;
  border-radius: 4px;
  text-decoration: none;
  font-weight: 500;
  transition: background-color 0.3s;
}

.order-now-btn:hover {
  background-color: #27ae60;
}

/* 特色菜品样式 */
.featured-dishes {
  padding: 60px 0;
  background-color: #f5f5f5;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 2rem;
  margin-bottom: 40px;
  color: #333;
}

.dishes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 30px;
  margin-bottom: 40px;
}

.dish-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.dish-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
}

.dish-image {
  height: 200px;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dish-placeholder {
  font-size: 3rem;
  color: #999;
}

.dish-info {
  padding: 20px;
}

.dish-name {
  font-size: 1.2rem;
  margin-bottom: 10px;
  color: #333;
}

.dish-description {
  font-size: 0.9rem;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.4;
}

.dish-price {
  font-size: 1.3rem;
  font-weight: 700;
  color: #e74c3c;
  margin-bottom: 10px;
}

.dish-status {
  font-size: 0.8rem;
}

.status-available {
  color: #2ecc71;
  font-weight: 500;
}

.status-unavailable {
  color: #e74c3c;
  font-weight: 500;
}

.view-all {
  text-align: center;
}

.view-all-link {
  color: #3498db;
  text-decoration: none;
  font-weight: 500;
  font-size: 1.1rem;
  transition: color 0.3s;
}

.view-all-link:hover {
  color: #2980b9;
}

/* 页脚样式 */
.home-footer {
  background-color: #333;
  color: white;
  padding: 20px 0;
  text-align: center;
  margin-top: auto;
}
</style>