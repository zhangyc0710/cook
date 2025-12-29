<template>
  <div class="home-container">
    <!-- 头部导航组件 -->
    <Header />
    
    
    <!-- 主体内容 -->
    <main class="home-main">
      <!-- 订单推送区域 -->
      <section class="order-push-section">
        <div class="container">
          <h2 class="section-title">订单推送</h2>
          
          <!-- 订单推送列表 -->
          <div class="order-push-list">
            <div 
              v-for="order in orderList" 
              :key="order.orderId" 
              class="order-push-item"
            >
              <div class="order-header">
                <span class="order-no">订单号：{{ order.orderNo }}</span>
                <span class="order-time">{{ formatDate(order.createTime) }}</span>
              </div>
              
              <div class="order-content">
                <div class="order-info">
                  <p class="receiver-info">
                    <span class="label">收货人：</span>
                    <span class="value">{{ order.receiverName }}</span>
                    <span class="phone">{{ order.receiverPhone }}</span>
                  </p>
                  <p class="address-info">
                    <span class="label">收货地址：</span>
                    <span class="value">{{ order.receiverAddress }}</span>
                  </p>
                  <p class="total-amount">
                    <span class="label">订单金额：</span>
                    <span class="value">¥{{ order.totalAmount.toFixed(2) }}</span>
                  </p>
                </div>
                
                <div class="order-items">
                  <h4 class="items-title">商品列表</h4>
                  <ul class="items-list">
                    <li v-for="item in order.orderItems" :key="item.orderItemId" class="item">
                      <span class="dish-name">{{ item.dishName }}</span>
                      <span class="dish-count">x{{ item.quantity }}</span>
                      <span class="dish-price">¥{{ item.dishPrice.toFixed(2) }}</span>
                    </li>
                  </ul>
                </div>
              </div>
              
              <div class="order-footer">
                <span class="order-status">
                  状态：<span class="status-tag" :class="getStatusClass(order.orderStatus)">
                    {{ getStatusText(order.orderStatus) }}
                  </span>
                </span>
                
                <button 
                  v-if="order.orderStatus === 1" 
                  @click="updateOrderStatus(order.orderId, 3)" 
                  class="complete-btn"
                >
                  已完成
                </button>
              </div>
            </div>
            
            <!-- 空数据提示 -->
            <div v-if="orderList.length === 0" class="empty-data">
              暂无已支付未完成的订单
            </div>
          </div>
        </div>
      </section>
      
      <!-- 其他内容区域（预留） -->
      <section class="other-section">
        <div class="container">
          <h2 class="section-title">其他功能区域</h2>
          <div class="placeholder-content">
            <p>这里可以添加其他功能模块</p>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi } from '../../api/order'
import Header from '../../components/Header.vue'

const router = useRouter()

// 订单列表
const orderList = ref([])

// 获取订单列表
const getOrderList = async () => {
  try {
    const response = await orderApi.pageQueryOrder({
      orderStatus: '1', // 默认只显示已支付未完成的订单
      pageNum: 1,
      pageSize: 20,
      orderBy: 'create_time', // 按创建时间排序
      orderDirection: 'asc' // 正序排列（上旧下新）
    })
    
    if (response.data && response.data.records) {
      orderList.value = response.data.records
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    alert('获取订单列表失败')
  }
}

// 更新订单状态
const updateOrderStatus = async (orderId, status) => {
  try {
    if (confirm('确定要将订单标记为已完成吗？')) {
      await orderApi.updateOrderStatus(orderId, status)
      alert('订单状态更新成功')
      getOrderList()
    }
  } catch (error) {
    console.error('更新订单状态失败:', error)
    alert('更新订单状态失败')
  }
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



// 页面加载时获取订单列表
onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}



/* 主体内容样式 */
.home-main {
  padding: 40px 0;
  padding-top: 120px;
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

/* 订单推送区域样式 */
.order-push-section {
  margin-bottom: 50px;
}

.order-push-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-push-item {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 20px;
  transition: transform 0.3s, box-shadow 0.3s;
}

.order-push-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.order-no {
  font-weight: 600;
  color: #3498db;
}

.order-time {
  font-size: 14px;
  color: #666;
}

.order-content {
  margin-bottom: 15px;
}

.order-info {
  margin-bottom: 15px;
}

.receiver-info, .address-info, .total-amount {
  margin-bottom: 8px;
}

.label {
  font-weight: 500;
  color: #666;
  margin-right: 5px;
}

.value {
  color: #333;
}

.phone {
  margin-left: 15px;
  color: #3498db;
}

.total-amount .value {
  font-size: 18px;
  font-weight: 600;
  color: #e74c3c;
}

.order-items {
  background-color: #f9f9f9;
  padding: 15px;
  border-radius: 4px;
}

.items-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
}

.items-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #eee;
}

.item:last-child {
  border-bottom: none;
}

.dish-name {
  flex: 1;
  color: #333;
}

.dish-count {
  margin: 0 20px;
  color: #666;
}

.dish-price {
  font-weight: 500;
  color: #333;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.order-status {
  font-size: 14px;
  color: #666;
}

.status-tag {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  color: white;
}

.status-pending {
  background-color: #f39c12;
}

.status-paid {
  background-color: #3498db;
}

.status-completed {
  background-color: #2ecc71;
}

.status-cancelled {
  background-color: #95a5a6;
}

.status-refunded {
  background-color: #e74c3c;
}

.complete-btn {
  background-color: #2ecc71;
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
}

.complete-btn:hover {
  background-color: #27ae60;
}

/* 空数据提示 */
.empty-data {
  text-align: center;
  padding: 50px 0;
  color: #999;
  font-size: 16px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

/* 其他内容区域样式 */
.other-section {
  background-color: #f9f9f9;
  padding: 40px 0;
  border-radius: 8px;
}

.placeholder-content {
  text-align: center;
  padding: 50px 0;
  color: #999;
  font-size: 16px;
}
</style>