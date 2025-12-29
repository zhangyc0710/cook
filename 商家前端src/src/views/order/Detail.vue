<template>
  <div class="order-detail-container">
    <!-- 头部导航 -->
    <header class="order-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">商家管理系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">菜品管理</router-link>
          <router-link to="/order" class="nav-item active">订单管理</router-link>
        </nav>
        
        <div class="user-info">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </div>
    </header>
    
    <!-- 订单详情内容 -->
    <section class="order-detail-section">
      <div class="container" v-if="order">
        <button @click="goBack" class="back-btn">返回订单列表</button>
        
        <!-- 订单基本信息 -->
        <div class="order-basic-info">
          <h2 class="section-title">订单详情</h2>
          
          <div class="order-info-row">
            <div class="info-label">订单号：</div>
            <div class="info-value">{{ order.orderNo }}</div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">订单状态：</div>
            <div class="info-value">
              <span class="status-tag" :class="getStatusClass(order.orderStatus)">
                {{ getStatusText(order.orderStatus) }}
              </span>
            </div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">支付状态：</div>
            <div class="info-value">
              <span class="pay-status-tag" :class="getPayStatusClass(order.payStatus)">
                {{ getPayStatusText(order.payStatus) }}
              </span>
            </div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">下单时间：</div>
            <div class="info-value">{{ formatDate(order.createTime) }}</div>
          </div>
          
          <div class="order-info-row" v-if="order.payTime">
            <div class="info-label">支付时间：</div>
            <div class="info-value">{{ formatDate(order.payTime) }}</div>
          </div>
        </div>
        
        <!-- 收货人信息 -->
        <div class="receiver-info">
          <h3 class="sub-title">收货人信息</h3>
          
          <div class="order-info-row">
            <div class="info-label">收货人：</div>
            <div class="info-value">{{ order.receiverName }}</div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">联系电话：</div>
            <div class="info-value">{{ order.receiverPhone }}</div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">收货地址：</div>
            <div class="info-value">{{ order.receiverAddress }}</div>
          </div>
        </div>
        
        <!-- 订单商品 -->
        <div class="order-items">
          <h3 class="sub-title">订单商品</h3>
          
          <div class="items-list">
            <div 
              v-for="item in order.orderItems" 
              :key="item.orderItemId"
              class="order-item"
            >
              <div class="item-image">
                <img v-if="item.imgUrl" :src="item.imgUrl" :alt="item.dishName">
                <div v-else class="item-placeholder">{{ item.dishName.charAt(0) }}</div>
              </div>
              
              <div class="item-info">
                <div class="item-name">{{ item.dishName }}</div>
                <div class="item-price">¥{{ item.dishPrice.toFixed(2) }}</div>
              </div>
              
              <div class="item-quantity">x{{ item.quantity }}</div>
              
              <div class="item-subtotal">¥{{ (item.dishPrice * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>
        
        <!-- 订单金额 -->
        <div class="order-amount">
          <h3 class="sub-title">订单金额</h3>
          
          <div class="amount-row total">
            <div class="amount-label">订单总计：</div>
            <div class="amount-value total-price">¥{{ order.totalAmount.toFixed(2) }}</div>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="order-actions" v-if="order.orderStatus === 1">
          <button @click="updateOrderStatus(order.orderId, 3)" class="deliver-btn">
            标记为已完成
          </button>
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
import { orderApi } from '../../api/order'

const router = useRouter()
const route = useRoute()

// 用户信息
const userInfo = ref({
  username: localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).username : '管理员'
})

// 订单详情
const order = ref(null)

// 获取订单ID
const orderId = computed(() => route.params.id)

// 获取订单详情
const getOrderDetails = async () => {
  try {
    const response = await orderApi.getOrderById(orderId.value)
    order.value = response.data
  } catch (error) {
    console.error('获取订单详情失败:', error)
    alert('获取订单详情失败')
  }
}

// 更新订单状态
const updateOrderStatus = async (orderId, status) => {
  try {
    if (confirm('确定要将订单标记为已完成吗？')) {
      await orderApi.updateOrderStatus(orderId, status)
      alert('订单状态更新成功')
      goBack()
    }
  } catch (error) {
    console.error('更新订单状态失败:', error)
    alert('更新订单状态失败')
  }
}

// 返回订单列表
const goBack = () => {
  router.push('/order')
}

// 获取订单状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待付款',
    1: '已付款',
    2: '已取消',
    3: '已完成',
    4: '已退款'
  }
  return statusMap[status] || '未知状态'
}

// 获取订单状态样式类
const getStatusClass = (status) => {
  const classMap = {
    0: 'status-pending',
    1: 'status-paid',
    2: 'status-cancelled',
    3: 'status-completed',
    4: 'status-refunded'
  }
  return classMap[status] || ''
}

// 获取支付状态文本
const getPayStatusText = (payStatus) => {
  const statusMap = {
    0: '未支付',
    1: '已支付',
    2: '支付失败',
    3: '已退款'
  }
  return statusMap[payStatus] || '未知状态'
}

// 获取支付状态样式类
const getPayStatusClass = (payStatus) => {
  const classMap = {
    0: 'pay-status-pending',
    1: 'pay-status-success',
    2: 'pay-status-failed',
    3: 'pay-status-refunded'
  }
  return classMap[payStatus] || ''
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

// 页面加载时获取订单详情
onMounted(() => {
  getOrderDetails()
})
</script>

<style scoped>
.order-detail-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 头部样式 */
.order-header {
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

/* 订单详情内容样式 */
.order-detail-section {
  padding: 40px 0;
  flex: 1;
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

.section-title {
  font-size: 1.8rem;
  margin-bottom: 20px;
  color: #333;
}

.sub-title {
  font-size: 1.4rem;
  margin-bottom: 20px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

/* 订单基本信息样式 */
.order-basic-info, .receiver-info, .order-items, .order-amount {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.order-info-row {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  align-items: center;
  flex-wrap: wrap;
}

.info-label {
  width: 100px;
  color: #666;
  font-weight: 500;
}

.info-value {
  flex: 1;
  color: #333;
}

/* 状态标签样式 */
.status-tag, .pay-status-tag {
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
  color: white;
}

.status-pending, .pay-status-pending {
  background-color: #f39c12;
}

.status-paid {
  background-color: #3498db;
}

.status-cancelled {
  background-color: #95a5a6;
}

.status-completed {
  background-color: #2ecc71;
}

.status-refunded, .pay-status-refunded {
  background-color: #e74c3c;
}

.pay-status-success {
  background-color: #2ecc71;
}

.pay-status-failed {
  background-color: #e74c3c;
}

/* 订单商品样式 */
.items-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 80px;
  height: 80px;
  background-color: #f0f0f0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-placeholder {
  font-size: 2rem;
  color: #999;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.item-name {
  font-weight: 500;
  color: #333;
}

.item-price {
  color: #e74c3c;
  font-weight: 500;
}

.item-quantity {
  color: #666;
  font-size: 1rem;
  min-width: 50px;
}

.item-subtotal {
  color: #333;
  font-weight: 600;
  min-width: 80px;
  text-align: right;
}

/* 订单金额样式 */
.amount-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  padding: 0 20px;
}

.amount-label {
  color: #666;
}

.amount-value {
  color: #333;
  font-weight: 500;
}

.amount-row.total {
  border-top: 1px solid #eee;
  padding-top: 15px;
  margin-top: 15px;
  font-size: 1.2rem;
}

.total-price {
  color: #e74c3c;
  font-weight: 600;
}

/* 操作按钮样式 */
.order-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 40px;
}

.deliver-btn {
  padding: 10px 25px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
  background-color: #2ecc71;
  color: white;
}

.deliver-btn:hover {
  background-color: #27ae60;
}

/* 加载样式 */
.loading {
  text-align: center;
  padding: 100px 0;
  color: #666;
  font-size: 1.1rem;
}
</style>