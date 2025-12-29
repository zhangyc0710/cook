<template>
  <div class="order-container">
    <!-- 头部导航 -->
    <header class="order-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">订餐系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/dish" class="nav-item">菜品列表</router-link>
          <router-link to="/cart" class="nav-item">购物车</router-link>
          <router-link to="/order" class="nav-item active">我的订单</router-link>
          <router-link to="/profile" class="nav-item">个人中心</router-link>
        </nav>
        
        <div class="user-info">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </div>
    </header>
    
    <!-- 订单列表内容 -->
    <section class="order-list-section">
      <div class="container">
        <h2 class="section-title">我的订单</h2>
        
        <!-- 筛选条件 -->
        <div class="filter-options">
          <select v-model="orderStatus" class="status-select">
            <option value="">全部状态</option>
            <option value="0">待付款</option>
            <option value="1">已付款</option>
            <option value="2">已取消</option>
            <option value="3">已完成</option>
            <option value="4">已退款</option>
          </select>
          
          <input
            type="date"
            v-model="startDate"
            class="date-input"
            placeholder="开始日期"
          />
          <span class="date-separator">至</span>
          <input
            type="date"
            v-model="endDate"
            class="date-input"
            placeholder="结束日期"
          />
          
          <button @click="searchOrders" class="search-btn">查询</button>
          <button @click="resetFilters" class="reset-btn">重置</button>
        </div>
        
        <!-- 订单列表 -->
        <div class="orders-container" v-if="orders.records.length > 0">
          <div 
            v-for="order in orders.records" 
            :key="order.orderId"
            class="order-card"
          >
            <div class="order-header-card">
              <div class="order-number">订单号：{{ order.orderNo }}</div>
              <div class="order-date">下单时间：{{ formatDate(order.createTime) }}</div>
              <div class="order-status">
                <span class="status-tag" :class="getStatusClass(order.orderStatus)">
                  {{ getStatusText(order.orderStatus) }}
                </span>
              </div>
            </div>
            
            <div class="order-items">
              <div 
                v-for="item in order.orderItems" 
                :key="item.orderItemId"
                class="order-item"
              >
                <div class="item-info">
                  <div class="item-image">
                    <div class="item-placeholder">{{ item.dishName.charAt(0) }}</div>
                  </div>
                  <div class="item-details">
                    <div class="item-name">{{ item.dishName }}</div>
                  </div>
                </div>
                <div class="item-price">¥{{ item.dishPrice }}</div>
                <div class="item-quantity">x{{ item.quantity }}</div>
                <div class="item-subtotal">¥{{ item.subAmount.toFixed(2) }}</div>
              </div>
            </div>
            
            <div class="order-summary">
              <div class="summary-items">
                <div class="summary-item total">
                  <span class="summary-label">订单总计：</span>
                  <span class="summary-value total-price">¥{{ order.totalAmount.toFixed(2) }}</span>
                </div>
              </div>
              
              <div class="order-actions">
                <button 
                  v-if="order.orderStatus === 0" 
                  @click="payOrder(order.orderId)" 
                  class="action-btn pay-btn"
                >
                  立即支付
                </button>
                <button 
                  v-if="order.orderStatus === 0" 
                  @click="cancelOrder(order.orderId)" 
                  class="action-btn cancel-btn"
                >
                  取消订单
                </button>
                <button 
                  v-if="order.orderStatus === 2" 
                  @click="confirmOrder(order.orderId)" 
                  class="action-btn confirm-btn"
                >
                  确认收货
                </button>
                <button @click="viewOrderDetails(order.orderId)" class="action-btn detail-btn">
                  订单详情
                </button>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="no-orders">
          <div class="no-orders-content">
            <div class="no-orders-icon">📋</div>
            <h3>暂无订单</h3>
            <p>快去下单吧</p>
            <router-link to="/dish" class="go-shopping-btn">去购物</router-link>
          </div>
        </div>
        
        <!-- 分页 -->
        <div class="pagination" v-if="orders.total > 0">
          <button 
            @click="handlePageChange(1)" 
            :disabled="orders.current === 1"
            class="page-btn"
          >
            首页
          </button>
          <button 
            @click="handlePageChange(orders.current - 1)" 
            :disabled="orders.current === 1"
            class="page-btn"
          >
            上一页
          </button>
          
          <span class="page-info">
            第 {{ orders.current }} 页 / 共 {{ orders.pages }} 页
          </span>
          
          <button 
            @click="handlePageChange(orders.current + 1)" 
            :disabled="orders.current === orders.pages"
            class="page-btn"
          >
            下一页
          </button>
          <button 
            @click="handlePageChange(orders.pages)" 
            :disabled="orders.current === orders.pages"
            class="page-btn"
          >
            末页
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi } from '../../api/order'

const router = useRouter()

// 用户信息
const userInfo = ref({
  username: localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).username : '用户'
})

// 订单数据
const orders = ref({
  records: [],
  current: 1,
  size: 10,
  total: 0,
  pages: 0
})

// 筛选条件
const orderStatus = ref('')
const startDate = ref('')
const endDate = ref('')

// 获取订单列表
const getOrders = async () => {
  try {
    // 处理日期格式：转换为ISO 8601格式（YYYY-MM-DDTHH:MM:SS）
    const start = startDate.value ? startDate.value + 'T00:00:00' : ''
    const end = endDate.value ? endDate.value + 'T23:59:59' : ''
    
    const params = {
      pageNum: orders.value.current,
      pageSize: orders.value.size,
      orderStatus: orderStatus.value,
      startDate: start,
      endDate: end
    }
    const response = await orderApi.pageQueryOrder(params)
    // 转换后端返回的数据结构以匹配前端期望的结构
    orders.value = {
      ...response.data,
      records: response.data.list || [] // 将list转换为records
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    alert('获取订单列表失败')
  }
}

// 搜索订单
const searchOrders = () => {
  orders.value.current = 1
  getOrders()
}

// 重置筛选条件
const resetFilters = () => {
  orderStatus.value = ''
  startDate.value = ''
  endDate.value = ''
  orders.value.current = 1
  getOrders()
}

// 分页处理
const handlePageChange = (page) => {
  if (page >= 1 && page <= orders.value.pages) {
    orders.value.current = page
    getOrders()
  }
}

// 支付订单
const payOrder = async (orderId) => {
  try {
    await orderApi.updatePayStatus(orderId, 1) // 1表示已支付
    await orderApi.updateOrderStatus(orderId, 1) // 更新订单状态为已付款
    alert('支付成功')
    getOrders()
  } catch (error) {
    console.error('支付失败:', error)
    alert('支付失败')
  }
}

// 取消订单
const cancelOrder = async (orderId) => {
  if (confirm('确定要取消该订单吗？')) {
    try {
      await orderApi.updateOrderStatus(orderId, 2) // 2表示已取消
      alert('订单已取消')
      getOrders()
    } catch (error) {
      console.error('取消订单失败:', error)
      alert('取消订单失败')
    }
  }
}

// 确认收货
const confirmOrder = async (orderId) => {
  if (confirm('确定已收到商品吗？')) {
    try {
      await orderApi.updateOrderStatus(orderId, 3) // 3表示已完成
      alert('已确认收货')
      getOrders()
    } catch (error) {
      console.error('确认收货失败:', error)
      alert('确认收货失败')
    }
  }
}

// 查看订单详情
const viewOrderDetails = (orderId) => {
  router.push(`/order/${orderId}`)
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

// 页面加载时获取订单列表
onMounted(() => {
  getOrders()
})
</script>

<style scoped>
.order-container {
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

/* 订单列表内容样式 */
.order-list-section {
  padding: 40px 0;
  flex: 1;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  font-size: 1.8rem;
  margin-bottom: 30px;
  color: #333;
}

/* 筛选条件样式 */
.filter-options {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
  flex-wrap: wrap;
  align-items: center;
}

.status-select, .date-input {
  padding: 8px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 0.95rem;
}

.date-separator {
  color: #666;
}

.search-btn, .reset-btn {
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 0.95rem;
}

.search-btn {
  background-color: #3498db;
  color: white;
}

.search-btn:hover {
  background-color: #2980b9;
}

.reset-btn {
  background-color: #f0f0f0;
  color: #333;
}

.reset-btn:hover {
  background-color: #e0e0e0;
}

/* 订单卡片样式 */
.orders-container {
  display: flex;
  flex-direction: column;
  gap: 30px;
  margin-bottom: 40px;
}

.order-card {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.order-header-card {
  padding: 15px 20px;
  background-color: #f8f9fa;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.order-number {
  font-weight: 500;
  color: #333;
}

.order-date {
  color: #666;
  font-size: 0.9rem;
}

.status-tag {
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 500;
  color: white;
}

.status-pending {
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

.status-refunded {
  background-color: #e74c3c;
}

/* 订单项样式 */
.order-items {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.order-item:last-child {
  border-bottom: none;
}

.item-info {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
}

.item-image {
  width: 60px;
  height: 60px;
  background-color: #f0f0f0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-placeholder {
  font-size: 1.5rem;
  color: #999;
}

.item-details {
  flex: 1;
}

.item-name {
  font-weight: 500;
  margin-bottom: 5px;
  color: #333;
}

.item-description {
  font-size: 0.8rem;
  color: #666;
  line-height: 1.4;
}

.item-price {
  color: #e74c3c;
  font-weight: 500;
  margin-right: 20px;
}

.item-quantity {
  color: #666;
  margin-right: 20px;
}

.item-subtotal {
  color: #333;
  font-weight: 500;
}

/* 订单总结样式 */
.order-summary {
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 20px;
}

.summary-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
}

.summary-item {
  display: flex;
  gap: 10px;
  font-size: 1rem;
}

.summary-label {
  color: #666;
}

.summary-value {
  font-weight: 500;
  color: #333;
}

.summary-item.total {
  font-size: 1.2rem;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #eee;
}

.total-price {
  color: #e74c3c;
  font-weight: 600;
}

/* 订单操作按钮 */
.order-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.action-btn {
  padding: 8px 18px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 0.9rem;
  font-weight: 500;
}

.pay-btn {
  background-color: #2ecc71;
  color: white;
}

.pay-btn:hover {
  background-color: #27ae60;
}

.cancel-btn {
  background-color: #e74c3c;
  color: white;
}

.cancel-btn:hover {
  background-color: #c0392b;
}

.confirm-btn {
  background-color: #3498db;
  color: white;
}

.confirm-btn:hover {
  background-color: #2980b9;
}

.detail-btn {
  background-color: #f0f0f0;
  color: #333;
}

.detail-btn:hover {
  background-color: #e0e0e0;
}

/* 无订单样式 */
.no-orders {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.no-orders-content {
  text-align: center;
}

.no-orders-icon {
  font-size: 5rem;
  margin-bottom: 20px;
  color: #bdc3c7;
}

.no-orders-content h3 {
  font-size: 1.5rem;
  margin-bottom: 10px;
  color: #333;
}

.no-orders-content p {
  color: #666;
  margin-bottom: 30px;
}

.go-shopping-btn {
  padding: 12px 30px;
  background-color: #3498db;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  transition: background-color 0.3s;
  font-weight: 500;
}

.go-shopping-btn:hover {
  background-color: #2980b9;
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
</style>