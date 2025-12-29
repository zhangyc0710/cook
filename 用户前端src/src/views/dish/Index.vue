<template>
  <div class="dish-container">
    <!-- 头部导航 -->
    <header class="dish-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">订餐系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/dish" class="nav-item active">菜品列表</router-link>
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
    
    <!-- 筛选和搜索 -->
    <section class="filter-section">
      <div class="container">
        <div class="filter-content">
          <div class="search-box">
            <input
              type="text"
              v-model="searchKeyword"
              placeholder="搜索菜品名称..."
              class="search-input"
            />
            <button @click="searchDishes" class="search-btn">搜索</button>
          </div>
          
          <div class="filter-options">
            <select v-model="categoryId" class="category-select">
              <option value="">全部分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
            
            <select v-model="sortBy" class="sort-select">
              <option value="">默认排序</option>
              <option value="price_asc">价格从低到高</option>
              <option value="price_desc">价格从高到低</option>
            </select>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 菜品列表 -->
    <section class="dish-list-section">
      <div class="container">
        <div class="dishes-grid">
          <div 
            v-for="dish in dishes.records" 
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
              <p class="dish-description">{{ dish.description }}</p>
              <div class="dish-price">¥{{ dish.price }}</div>
              <div class="dish-status">
                <span v-if="dish.status === 1" class="status-available">可售</span>
                <span v-else class="status-unavailable">售罄</span>
              </div>
              <button 
                @click.stop="addToCart(dish)" 
                class="add-to-cart-btn"
                :disabled="dish.status !== 1"
              >
                加入购物车
              </button>
            </div>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination" v-if="dishes.total > 0">
          <button 
            @click="handlePageChange(1)" 
            :disabled="dishes.current === 1"
            class="page-btn"
          >
            首页
          </button>
          <button 
            @click="handlePageChange(dishes.current - 1)" 
            :disabled="dishes.current === 1"
            class="page-btn"
          >
            上一页
          </button>
          
          <span class="page-info">
            第 {{ dishes.current }} 页 / 共 {{ dishes.pages }} 页
          </span>
          
          <button 
            @click="handlePageChange(dishes.current + 1)" 
            :disabled="dishes.current === dishes.pages"
            class="page-btn"
          >
            下一页
          </button>
          <button 
            @click="handlePageChange(dishes.pages)" 
            :disabled="dishes.current === dishes.pages"
            class="page-btn"
          >
            末页
          </button>
        </div>
        
        <div v-else class="no-data">
          没有找到菜品数据
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { dishApi } from '../../api/dish'
import { cartApi } from '../../api/cart'

const router = useRouter()

// 用户信息
const userInfo = ref({
  username: localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).username : '用户'
})

// 登录状态
const isAuthenticated = ref(!!localStorage.getItem('token'))

// 搜索条件
const searchKeyword = ref('')
const categoryId = ref('')
const sortBy = ref('')

// 菜品数据
const dishes = ref({
  records: [],
  current: 1,
  size: 12,
  total: 0,
  pages: 0
})

// 分类列表
const categories = ref([
  { id: 1, name: '主食' },
  { id: 2, name: '菜品' },
  { id: 3, name: '汤品' },
  { id: 4, name: '甜点' },
  { id: 5, name: '饮料' }
])

// 获取菜品列表
const getDishes = async () => {
  try {
    const response = await dishApi.pageQueryDish({
      pageNum: dishes.value.current,
      pageSize: dishes.value.size,
      category: categoryId.value,
      status: 1  // 只查询上架状态的菜品
    })
    console.log('后端返回数据:', response)
    // 响应拦截器返回的是包含code、message和data字段的对象
    // data字段是PageRespVO类型，包含pageNum、pageSize、total、pages和list字段
    dishes.value = {
      ...response.data, // 复制PageRespVO的所有字段
      records: response.data.list,  // 映射后端的list到前端期望的records
      current: response.data.pageNum, // 映射后端的pageNum到前端期望的current
      size: response.data.pageSize // 映射后端的pageSize到前端期望的size
    }
    console.log('处理后的数据:', dishes.value)
  } catch (error) {
    console.error('获取菜品列表失败:', error)
    alert('获取菜品列表失败')
  }
}

// 搜索菜品
const searchDishes = () => {
  dishes.value.current = 1
  getDishes()
}

// 分页处理
const handlePageChange = (page) => {
  if (page >= 1 && page <= dishes.value.pages) {
    dishes.value.current = page
    getDishes()
  }
}

// 查看菜品详情
const viewDishDetails = (dishId) => {
  router.push(`/dish/${dishId}`)
}

// 加入购物车
const addToCart = async (dish) => {
  if (!isAuthenticated.value) {
    alert('请先登录')
    router.push('/login')
    return
  }
  
  try {
    await cartApi.addCartItem({
      dishId: dish.dishId,
      quantity: 1
    })
    alert('已添加到购物车')
  } catch (error) {
    console.error('添加到购物车失败:', error)
    alert('添加到购物车失败')
  }
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}

// 页面加载时获取菜品列表
onMounted(() => {
  getDishes()
})
</script>

<style scoped>
.dish-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 头部样式 */
.dish-header {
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

/* 筛选和搜索样式 */
.filter-section {
  background-color: #f8f9fa;
  padding: 20px 0;
  border-bottom: 1px solid #e9ecef;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.filter-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.search-box {
  display: flex;
  gap: 10px;
}

.search-input {
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  width: 300px;
  font-size: 1rem;
}

.search-btn {
  padding: 10px 20px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-btn:hover {
  background-color: #2980b9;
}

.filter-options {
  display: flex;
  gap: 15px;
}

.category-select, .sort-select {
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  cursor: pointer;
}

/* 菜品列表样式 */
.dish-list-section {
  padding: 40px 0;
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
  margin-bottom: 15px;
}

.status-available {
  color: #2ecc71;
  font-weight: 500;
}

.status-unavailable {
  color: #e74c3c;
  font-weight: 500;
}

.add-to-cart-btn {
  width: 100%;
  padding: 10px;
  background-color: #2ecc71;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-weight: 500;
}

.add-to-cart-btn:hover {
  background-color: #27ae60;
}

.add-to-cart-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 40px;
}

.page-btn {
  padding: 8px 15px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background-color: #f0f0f0;
  border-color: #3498db;
  color: #3498db;
}

.page-btn:disabled {
  cursor: not-allowed;
  color: #999;
  background-color: #f5f5f5;
}

.page-info {
  font-size: 0.9rem;
  color: #666;
}

/* 无数据样式 */
.no-data {
  text-align: center;
  padding: 60px 0;
  color: #999;
  font-size: 1.1rem;
}
</style>