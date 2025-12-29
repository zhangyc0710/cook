<template>
  <div class="order-list-container">
    <!-- 头部导航组件 -->
    <Header />
    
    
    <!-- 订单列表内容 -->
    <section class="order-list-section">
      <div class="container">
        <h2 class="section-title">订单管理</h2>
        
        <!-- 搜索和筛选 -->
        <div class="filter-bar">
          <div class="filter-item">
            <label>订单号：</label>
            <input v-model="searchParams.orderNo" placeholder="请输入订单号" class="search-input">
          </div>
          
          <div class="filter-item">
            <label>订单状态：</label>
            <select v-model="searchParams.orderStatus" class="filter-select">
              <option value="">全部</option>
              <option value="0">待付款</option>
              <option value="1">已付款</option>
              <option value="2">已取消</option>
              <option value="3">已完成</option>
              <option value="4">已退款</option>
            </select>
          </div>
          
          <div class="filter-item">
            <label>开始时间：</label>
            <input v-model="searchParams.startTime" type="datetime-local" class="date-input">
          </div>
          
          <div class="filter-item">
            <label>结束时间：</label>
            <input v-model="searchParams.endTime" type="datetime-local" class="date-input">
          </div>
          
          <button @click="handleSearch" class="search-btn">搜索</button>
          <button @click="handleReset" class="reset-btn">重置</button>
        </div>
        
        <!-- 订单列表 -->
        <div class="order-table-container">
          <table class="order-table">
            <thead>
              <tr>
                <th>订单号</th>
                <th>下单用户</th>
                <th>总金额</th>
                <th>订单状态</th>
                <th>支付状态</th>
                <th>下单时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="order in orderList" :key="order.orderId">
                <td>{{ order.orderNo }}</td>
                <td>{{ order.receiverName }}</td>
                <td>¥{{ order.totalAmount.toFixed(2) }}</td>
                <td>
                  <span class="status-tag" :class="getStatusClass(order.orderStatus)">
                    {{ getStatusText(order.orderStatus) }}
                  </span>
                </td>
                <td>
                  <span class="pay-status-tag" :class="getPayStatusClass(order.payStatus)">
                    {{ getPayStatusText(order.payStatus) }}
                  </span>
                </td>
                <td>{{ formatDate(order.createTime) }}</td>
                <td>
                  <button @click="viewOrder(order.orderId)" class="view-btn">查看详情</button>
                  <button 
                    v-if="order.orderStatus === 1" 
                    @click="updateOrderStatus(order.orderId, 3)" 
                    class="deliver-btn"
                  >
                    已完成
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          
          <!-- 空数据提示 -->
          <div v-if="orderList.length === 0" class="empty-data">
            暂无订单数据
          </div>
        </div>
        
        <!-- 分页控件 -->
        <div class="pagination" v-if="orderList.length > 0">
          <button 
            @click="handlePageChange(1)" 
            :disabled="currentPage === 1"
            class="page-btn"
          >
            首页
          </button>
          <button 
            @click="handlePageChange(currentPage - 1)" 
            :disabled="currentPage === 1"
            class="page-btn"
          >
            上一页
          </button>
          
          <span class="page-info">
            第 {{ currentPage }} 页 / 共 {{ totalPages }} 页
          </span>
          
          <button 
            @click="handlePageChange(currentPage + 1)" 
            :disabled="currentPage === totalPages"
            class="page-btn"
          >
            下一页
          </button>
          <button 
            @click="handlePageChange(totalPages)" 
            :disabled="currentPage === totalPages"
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
import Header from '../../components/Header.vue'

const router = useRouter()

// 订单列表
const orderList = ref([])

// 搜索参数
const searchParams = ref({
  orderNo: '',
  orderStatus: '', // 默认显示所有订单
  startTime: '',
  endTime: '',
  pageNum: 1,
  pageSize: 10
})

// 分页信息
const currentPage = ref(1)
const totalPages = ref(1)
const totalRecords = ref(0)

// 获取订单列表
const getOrderList = async () => {
  try {
    const response = await orderApi.pageQueryOrder({
      ...searchParams.value,
      pageNum: currentPage.value,
      pageSize: searchParams.value.pageSize,
      orderBy: 'create_time', // 按创建时间排序
      orderDirection: 'desc' // 倒序排列
    })
    
    if (response.data && response.data.records) {
      orderList.value = response.data.records
      totalRecords.value = response.data.total
      totalPages.value = Math.ceil(totalRecords.value / searchParams.value.pageSize)
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    alert('获取订单列表失败')
  }
}

// 查看订单详情
const viewOrder = (orderId) => {
  router.push(`/order/detail/${orderId}`)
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

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getOrderList()
}

// 重置
const handleReset = () => {
  searchParams.value = {
    orderNo: '',
    orderStatus: '',
    startTime: '',
    endTime: '',
    pageNum: 1,
    pageSize: 10
  }
  currentPage.value = 1
  getOrderList()
}

// 分页
const handlePageChange = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    getOrderList()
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



// 页面加载时获取订单列表
onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.order-list-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}



/* 订单列表内容样式 */
.order-list-section {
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

/* 筛选栏样式 */
.filter-bar {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 8px;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-input, .filter-select {
  padding: 8px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.search-input {
  width: 200px;
}

.search-btn, .reset-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
}

.search-btn {
  background-color: #3498db;
  color: white;
}

.search-btn:hover {
  background-color: #2980b9;
}

.reset-btn {
  background-color: #95a5a6;
  color: white;
}

.reset-btn:hover {
  background-color: #7f8c8d;
}

/* 订单表格样式 */
.order-table-container {
  overflow-x: auto;
}

.order-table {
  width: 100%;
  border-collapse: collapse;
  background-color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  overflow: hidden;
}

.order-table th, .order-table td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.order-table th {
  background-color: #f8f9fa;
  font-weight: 600;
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

/* 操作按钮样式 */
.view-btn, .deliver-btn {
  padding: 6px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s;
  margin-right: 10px;
}

.view-btn {
  background-color: #3498db;
  color: white;
}

.view-btn:hover {
  background-color: #2980b9;
}

.deliver-btn {
  background-color: #2ecc71;
  color: white;
}

.deliver-btn:hover {
  background-color: #27ae60;
}

/* 空数据提示 */
.empty-data {
  text-align: center;
  padding: 100px 0;
  color: #999;
  font-size: 16px;
}

/* 分页样式 */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 30px;
}

.page-btn {
  padding: 8px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background-color: #f0f0f0;
  border-color: #3498db;
  color: #3498db;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #666;
}
</style>