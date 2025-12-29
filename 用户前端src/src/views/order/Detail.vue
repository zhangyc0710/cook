<template>
  <div class="order-detail-container">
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
              <span class="status-tag" :class="getStatusClass(order.status)">
                {{ getStatusText(order.status) }}
              </span>
            </div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">下单时间：</div>
            <div class="info-value">{{ formatDate(order.createTime) }}</div>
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
            <div class="info-label">支付时间：</div>
            <div class="info-value">{{ order.payTime ? formatDate(order.payTime) : '未支付' }}</div>
          </div>
        </div>
        
        <!-- 配送信息 -->
        <div class="shipping-info">
          <h3 class="sub-title">配送信息</h3>
          
          <div class="order-info-row">
            <div class="info-label">收货人：</div>
            <div class="info-value">{{ order.receiverName }}</div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">联系电话：</div>
            <div class="info-value">{{ order.receiverPhone }}</div>
          </div>
          
          <div class="order-info-row">
            <div class="info-label">配送地址：</div>
            <div class="info-value">{{ order.receiverAddress }}</div>
          </div>
        </div>
        
        <!-- 订单商品 -->
        <div class="order-items">
          <h3 class="sub-title">订单商品</h3>
          
          <div class="items-list">
            <div 
              v-for="item in order.orderItems" 
              :key="item.id"
              class="order-item"
            >
              <div class="item-image">
                <div class="item-placeholder">{{ item.dishName.charAt(0) }}</div>
              </div>
              
              <div class="item-info">
                <div class="item-name">{{ item.dishName }}</div>
                <div class="item-description">{{ item.dishDescription }}</div>
                <div class="item-price">¥{{ item.price }}</div>
              </div>
              
              <div class="item-quantity">x{{ item.quantity }}</div>
              
              <div class="item-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>
        
        <!-- 订单金额 -->
        <div class="order-amount">
          <h3 class="sub-title">订单金额</h3>
          
          <div class="amount-row">
            <div class="amount-label">商品总价：</div>
            <div class="amount-value">¥{{ order.totalPrice.toFixed(2) }}</div>
          </div>
          
          <div class="amount-row">
            <div class="amount-label">配送费：</div>
            <div class="amount-value">¥{{ order.deliveryFee.toFixed(2) }}</div>
          </div>
          
          <div class="amount-row">
            <div class="amount-label">优惠金额：</div>
            <div class="amount-value">-¥{{ order.discount.toFixed(2) }}</div>
          </div>
          
          <div class="amount-row total">
            <div class="amount-label">订单总计：</div>
            <div class="amount-value total-price">¥{{ order.totalAmount.toFixed(2) }}</div>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="order-actions" v-if="order.actions && order.actions.length > 0">
          <button 
            v-for="action in order.actions" 
            :key="action.type"
            @click="handleAction(action.type)" 
            class="action-btn"
            :class="getActionClass(action.type)"
          >
            {{ action.text }}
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
  username: localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).username : '用户'
})

// 订单详情
const order = ref(null)

// 获取订单ID
const orderId = computed(() => route.params.id)

// 获取订单详情
const getOrderDetails = async () => {
  try {
    const response = await orderApi.getOrderById(orderId.value)
    const orderData = response.data
    
    // 转换后端返回的数据结构，适配前端需求
    order.value = {
      ...orderData,
      // 转换状态字段
      status: orderData.orderStatusDesc === '待支付' ? 0 : 
             orderData.orderStatusDesc === '已付款' ? 1 :
             orderData.orderStatusDesc === '已取消' ? 2 :
             orderData.orderStatusDesc === '已完成' ? 3 :
             orderData.orderStatusDesc === '已退款' ? 4 : 0,
      payStatus: orderData.payStatusDesc === '未支付' ? 0 :
                orderData.payStatusDesc === '已支付' ? 1 :
                orderData.payStatusDesc === '支付失败' ? 2 :
                orderData.payStatusDesc === '已退款' ? 3 : 0,
      // 转换金额字段
      totalPrice: orderData.totalAmount, // 后端只有totalAmount，前端需要totalPrice
      deliveryFee: 0, // 后端没有配送费，默认0
      discount: 0, // 后端没有优惠金额，默认0
      // 转换订单项数据
      orderItems: orderData.orderItems.map(item => ({
        ...item,
        id: item.orderItemId, // 前端使用id，后端返回orderItemId
        price: item.dishPrice, // 前端使用price，后端返回dishPrice
        dishDescription: '' // 后端没有描述，默认空字符串
      }))
    }
    
    // 根据订单状态生成可执行的操作
    generateOrderActions()
  } catch (error) {
    console.error('获取订单详情失败:', error)
    alert('获取订单详情失败')
  }
}

// 生成订单可执行的操作
const generateOrderActions = () => {
  if (!order.value) return
  
  const actions = []
  
  // 待付款订单可以支付和取消
  if (order.value.status === 0) {
    actions.push({ type: 'pay', text: '立即支付' })
    actions.push({ type: 'cancel', text: '取消订单' })
  }
  
  // 已付款订单可以确认收货
  if (order.value.status === 1) {
    actions.push({ type: 'confirm', text: '确认收货' })
  }
  
  // 可以评价订单（如果有评价功能）
  // if (order.value.status === 3) {
  //   actions.push({ type: 'evaluate', text: '评价订单' })
  // }
  
  order.value.actions = actions
}

// 处理订单操作
const handleAction = async (actionType) => {
  try {
    switch (actionType) {
      case 'pay':
        await orderApi.updatePayStatus(orderId.value, 1) // 1表示已支付
        await orderApi.updateOrderStatus(orderId.value, 1) // 更新订单状态为已付款
        alert('支付成功')
        getOrderDetails()
        break
      case 'cancel':
        if (confirm('确定要取消该订单吗？')) {
          await orderApi.updateOrderStatus(orderId.value, 2) // 2表示已取消
          alert('订单已取消')
          getOrderDetails()
        }
        break
      case 'confirm':
        if (confirm('确定已收到商品吗？')) {
          await orderApi.updateOrderStatus(orderId.value, 3) // 3表示已完成
          alert('已确认收货')
          getOrderDetails()
        }
        break
      // case 'evaluate':
      //   // 跳转到评价页面
      //   break
    }
  } catch (error) {
    console.error('操作失败:', error)
    alert('操作失败')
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

// 获取操作按钮样式类
const getActionClass = (actionType) => {
  const classMap = {
    pay: 'pay-btn',
    cancel: 'cancel-btn',
    confirm: 'confirm-btn',
    evaluate: 'evaluate-btn'
  }
  return classMap[actionType] || ''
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
.order-basic-info {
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

/* 配送信息样式 */
.shipping-info {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

/* 订单商品样式 */
.order-items {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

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

.item-description {
  font-size: 0.9rem;
  color: #666;
  line-height: 1.4;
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
.order-amount {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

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

.action-btn {
  padding: 10px 25px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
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

.evaluate-btn {
  background-color: #f39c12;
  color: white;
}

.evaluate-btn:hover {
  background-color: #e67e22;
}

/* 加载样式 */
.loading {
  text-align: center;
  padding: 100px 0;
  color: #666;
  font-size: 1.1rem;
}
</style>