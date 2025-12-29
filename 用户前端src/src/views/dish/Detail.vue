<template>
  <div class="dish-detail-container">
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
    
    <!-- 菜品详情内容 -->
    <section class="dish-detail-section">
      <div class="container" v-if="dish">
        <button @click="goBack" class="back-btn">返回列表</button>
        
        <div class="dish-detail-content">
          <div class="dish-image">
            <!-- 如果有图片可以显示 -->
            <div class="dish-placeholder">{{ dish.dishName.charAt(0) }}</div>
          </div>
          
          <div class="dish-info">
            <h1 class="dish-name">{{ dish.dishName }}</h1>
            <div class="dish-category">分类：{{ getCategoryName(dish.categoryId) }}</div>
            <div class="dish-description">
              <h3>菜品描述</h3>
              <p>{{ dish.dishDescription }}</p>
            </div>
            <div class="dish-price">
              <span class="price-label">价格：</span>
              <span class="price-value">¥{{ dish.price }}</span>
            </div>
            <div class="dish-status">
              <span class="status-label">状态：</span>
              <span v-if="dish.status === 1" class="status-available">可售</span>
              <span v-else class="status-unavailable">售罄</span>
            </div>
            
            <div class="dish-quantity">
              <span class="quantity-label">数量：</span>
              <div class="quantity-control">
                <button @click="decreaseQuantity" class="quantity-btn" :disabled="quantity <= 1">-</button>
                <span class="quantity-value">{{ quantity }}</span>
                <button @click="increaseQuantity" class="quantity-btn">+</button>
              </div>
            </div>
            
            <div class="dish-actions">
              <button 
                @click="addToCart" 
                class="add-to-cart-btn"
                :disabled="dish.status !== 1"
              >
                加入购物车
              </button>
              <button 
                @click="buyNow" 
                class="buy-now-btn"
                :disabled="dish.status !== 1"
              >
                立即购买
              </button>
            </div>
          </div>
        </div>
        
        <!-- 评论部分 -->
        <div class="dish-comments">
          <h2>用户评论</h2>
          <div v-if="comments.length > 0" class="comments-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-header">
                <span class="comment-username">{{ comment.userName }}</span>
                <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
              <div class="comment-rating">
                <span v-for="star in 5" :key="star" class="star">
                  {{ star <= comment.rating ? '★' : '☆' }}
                </span>
              </div>
            </div>
          </div>
          <div v-else class="no-comments">
            暂无评论
          </div>
        </div>
      </div>
      
      <div v-else class="loading">
        加载中...
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { dishApi } from '../../api/dish'
import { cartApi } from '../../api/cart'
import { commentApi } from '../../api/comment'

const router = useRouter()
const route = useRoute()

// 用户信息
const userInfo = ref(localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')) : { username: '用户' })

// 登录状态
const isAuthenticated = ref(!!localStorage.getItem('token'))

// 菜品详情
const dish = ref(null)

// 评论列表
const comments = ref([])

// 分类列表
const categories = ref([
  { id: 1, name: '主食' },
  { id: 2, name: '菜品' },
  { id: 3, name: '汤品' },
  { id: 4, name: '甜点' },
  { id: 5, name: '饮料' }
])

// 购买数量
const quantity = ref(1)

// 获取菜品ID
const dishId = computed(() => route.params.id)
console.log('路由参数:', route.params)
console.log('dishId值:', dishId.value)

// 获取菜品详情
const getDishDetails = async () => {
  console.log('准备调用getDishById，dishId:', dishId.value)
  try {
    const response = await dishApi.getDishById(dishId.value)
    // 确保字段名匹配
    const dishData = {
      ...response.data,
      categoryId: response.data.category, // 映射后端的category到前端期望的categoryId
      dishDescription: response.data.description // 映射后端的description到前端期望的dishDescription
    }
    dish.value = dishData
  } catch (error) {
    console.error('获取菜品详情失败:', error)
    alert('获取菜品详情失败')
  }
}

// 获取评论列表
const getComments = async () => {
  try {
    const response = await commentApi.pageQueryComment({
      pageNum: 1,
      pageSize: 10,
      dishId: dishId.value
    })
    comments.value = response.data.list // 后端返回list而不是records
  } catch (error) {
    console.error('获取评论列表失败:', error)
  }
}

// 增加数量
const increaseQuantity = () => {
  quantity.value++
}

// 减少数量
const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--
  }
}

// 加入购物车
const addToCart = async () => {
  try {
    if (!userInfo.value.userId) {
      alert('用户未登录，请先登录')
      router.push('/login')
      return
    }
    await cartApi.addCartItem({
      dishId: dish.value.dishId,
      quantity: quantity.value
    })
    alert('已添加到购物车')
  } catch (error) {
    console.error('添加到购物车失败:', error)
    alert('添加到购物车失败')
  }
}

// 立即购买
const buyNow = async () => {
  try {
    if (!userInfo.value.userId) {
      alert('用户未登录，请先登录')
      router.push('/login')
      return
    }
    // 先添加到购物车
    await cartApi.addCartItem({
        dishId: dish.value.dishId,
        quantity: quantity.value
    })
    // 然后跳转到购物车页面
    router.push('/cart')
  } catch (error) {
    console.error('添加到购物车失败:', error)
    alert('购买失败')
  }
}

// 返回列表
const goBack = () => {
  router.push('/dish')
}

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category ? category.name : '未知分类'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString()
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}

// 页面加载时获取菜品详情和评论
onMounted(() => {
  getDishDetails()
  getComments()
})
</script>

<style scoped>
.dish-detail-container {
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

/* 菜品详情样式 */
.dish-detail-section {
  padding: 40px 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.back-btn {
  padding: 8px 15px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  margin-bottom: 30px;
  transition: all 0.3s;
}

.back-btn:hover {
  background-color: #f0f0f0;
  border-color: #3498db;
  color: #3498db;
}

.dish-detail-content {
  display: flex;
  gap: 50px;
  flex-wrap: wrap;
  margin-bottom: 60px;
}

.dish-image {
  flex: 1;
  min-width: 300px;
  max-width: 500px;
  height: 400px;
  background-color: #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dish-placeholder {
  font-size: 6rem;
  color: #999;
}

.dish-info {
  flex: 1;
  min-width: 300px;
}

.dish-name {
  font-size: 2rem;
  margin-bottom: 15px;
  color: #333;
}

.dish-category {
  margin-bottom: 15px;
  color: #666;
  font-size: 1rem;
}

.dish-description {
  margin-bottom: 25px;
}

.dish-description h3 {
  margin-bottom: 10px;
  font-size: 1.2rem;
  color: #333;
}

.dish-description p {
  color: #666;
  line-height: 1.6;
}

.dish-price {
  margin-bottom: 15px;
  font-size: 1.5rem;
}

.price-label {
  color: #666;
}

.price-value {
  font-weight: 700;
  color: #e74c3c;
}

.dish-status {
  margin-bottom: 30px;
}

.status-label {
  color: #666;
}

.status-available {
  color: #2ecc71;
  font-weight: 500;
}

.status-unavailable {
  color: #e74c3c;
  font-weight: 500;
}

.dish-quantity {
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  gap: 15px;
}

.quantity-label {
  color: #333;
  font-weight: 500;
}

.quantity-control {
  display: flex;
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.quantity-btn {
  padding: 8px 15px;
  border: none;
  background-color: white;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 1.1rem;
}

.quantity-btn:hover:not(:disabled) {
  background-color: #f0f0f0;
}

.quantity-btn:disabled {
  color: #999;
  cursor: not-allowed;
}

.quantity-value {
  padding: 8px 20px;
  font-weight: 500;
  border-left: 1px solid #ddd;
  border-right: 1px solid #ddd;
}

.dish-actions {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.add-to-cart-btn, .buy-now-btn {
  padding: 12px 30px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.add-to-cart-btn {
  background-color: #2ecc71;
  color: white;
}

.add-to-cart-btn:hover:not(:disabled) {
  background-color: #27ae60;
}

.buy-now-btn {
  background-color: #e74c3c;
  color: white;
}

.buy-now-btn:hover:not(:disabled) {
  background-color: #c0392b;
}

.add-to-cart-btn:disabled, .buy-now-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

/* 评论样式 */
.dish-comments {
  margin-top: 60px;
}

.dish-comments h2 {
  font-size: 1.8rem;
  margin-bottom: 30px;
  color: #333;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.comment-item {
  border-bottom: 1px solid #eee;
  padding-bottom: 20px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.comment-username {
  font-weight: 500;
  color: #333;
}

.comment-time {
  color: #999;
  font-size: 0.9rem;
}

.comment-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
}

.comment-rating {
  color: #f39c12;
  font-size: 1.1rem;
}

.star {
  margin-right: 2px;
}

.no-comments {
  color: #999;
  text-align: center;
  padding: 40px 0;
}

/* 加载样式 */
.loading {
  text-align: center;
  padding: 100px 0;
  color: #666;
  font-size: 1.1rem;
}
</style>