<template>
  <div class="cart-container">
    <!-- 头部导航 -->
    <header class="cart-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">订餐系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/dish" class="nav-item">菜品列表</router-link>
          <router-link to="/cart" class="nav-item active">购物车</router-link>
          <router-link to="/order" class="nav-item">我的订单</router-link>
          <router-link to="/profile" class="nav-item">个人中心</router-link>
        </nav>
        
        <div class="user-info">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </div>
    </header>
    
    <!-- 购物车内容 -->
    <section class="cart-section">
      <div class="container">
        <h2 class="section-title">购物车</h2>
        
        <div v-if="cartItems && cartItems.length > 0">
          <div class="cart-table-container">
            <table class="cart-table">
              <thead>
                <tr>
                  <th>菜品信息</th>
                  <th>单价</th>
                  <th>数量</th>
                  <th>小计</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in cartItems" :key="item.id">
                  <td class="cart-item-info">
                    <div class="item-image">
                      <div class="item-placeholder">{{ item.dishName.charAt(0) }}</div>
                    </div>
                    <div class="item-details">
                      <div class="item-name">{{ item.dishName }}</div>
                      <div class="item-description">{{ item.dishDescription }}</div>
                    </div>
                  </td>
                  <td class="cart-item-price">¥{{ item.dishPrice.toFixed(2) }}</td>
                  <td class="cart-item-quantity">
                    <div class="quantity-control">
                      <button @click="updateQuantity(item.itemId, item.quantity - 1)" class="quantity-btn" :disabled="item.quantity <= 1">-</button>
                      <span class="quantity-value">{{ item.quantity }}</span>
                      <button @click="updateQuantity(item.itemId, item.quantity + 1)" class="quantity-btn">+</button>
                    </div>
                  </td>
                  <td class="cart-item-subtotal">¥{{ item.subAmount.toFixed(2) }}</td>
                  <td class="cart-item-action">
                    <button @click="deleteCartItem(item.itemId)" class="delete-btn">删除</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          
          <div class="cart-actions">
            <button @click="clearCart" class="clear-cart-btn">清空购物车</button>
            <button @click="continueShopping" class="continue-shopping-btn">继续购物</button>
          </div>
          
          <div class="cart-summary">
            <div class="summary-content">
              <div class="summary-item">
                <span class="summary-label">商品总数：</span>
                <span class="summary-value">{{ totalQuantity }} 件</span>
              </div>
              <div class="summary-item">
                <span class="summary-label">商品总价：</span>
                <span class="summary-value total-price">¥{{ totalAmount.toFixed(2) }}</span>
              </div>
              <button @click="createOrder" class="checkout-btn">去结算</button>
            </div>
          </div>
        </div>
        
        <div v-else class="empty-cart">
          <div class="empty-cart-content">
            <div class="empty-cart-icon">🛒</div>
            <h3>购物车是空的</h3>
            <p>快去添加喜欢的菜品吧</p>
            <router-link to="/dish" class="go-shopping-btn">去购物</router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cartApi } from '../../api/cart'
import { orderApi } from '../../api/order'

const router = useRouter()

// 用户信息
const userInfo = ref(localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')) : { username: '用户' })

// 购物车数据
const cartItems = ref([])
const totalAmount = ref(0)

// 获取购物车商品
  const getCartItems = async () => {
    try {
      const response = await cartApi.getCartByUserId()
      // 后端返回的是包含cartItems数组的对象，需要提取出来
      cartItems.value = response.data.cartItems || []
      // 直接使用后端计算的总金额
      totalAmount.value = response.data.totalAmount || 0
    } catch (error) {
      console.error('获取购物车失败:', error)
      alert('获取购物车失败')
    }
  }

// 更新商品数量
const updateQuantity = async (cartId, quantity) => {
  try {
    await cartApi.updateCartItemQuantity(cartId, quantity)
    // 重新获取购物车数据
    getCartItems()
  } catch (error) {
    console.error('更新数量失败:', error)
    alert('更新数量失败')
  }
}

// 删除购物车商品
const deleteCartItem = async (cartId) => {
  try {
    await cartApi.deleteCartItem(cartId)
    // 重新获取购物车数据
    getCartItems()
  } catch (error) {
    console.error('删除商品失败:', error)
    alert('删除商品失败')
  }
}

// 清空购物车
const clearCart = async () => {
  if (confirm('确定要清空购物车吗？')) {
    try {
      await cartApi.clearCart()
      // 重新获取购物车数据
      getCartItems()
    } catch (error) {
      console.error('清空购物车失败:', error)
      alert('清空购物车失败')
    }
  }
}

// 创建订单
const createOrder = async () => {
  try {
    // 构造订单项列表
    const orderItems = cartItems.value.map(item => ({
      dishId: item.dishId,
      quantity: item.quantity
    }))
    
    // 调用API创建订单，传递备注和订单项
    await orderApi.createOrder({ 
      remark: '',
      orderItems
    })
    
    // 清空购物车
    await cartApi.clearCart()
    
    // 跳转到订单列表页面
    alert('下单成功')
    router.push('/order')
  } catch (error) {
    console.error('创建订单失败:', error)
    alert('创建订单失败')
  }
}

// 继续购物
const continueShopping = () => {
  router.push('/dish')
}

// 计算商品总数
const totalQuantity = computed(() => {
  return cartItems.value.reduce((total, item) => total + item.quantity, 0)
})

// 总金额由后端计算并返回，直接使用即可

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}

// 页面加载时获取购物车数据
onMounted(() => {
  getCartItems()
})
</script>

<style scoped>
.cart-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 头部样式 */
.cart-header {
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

/* 购物车内容样式 */
.cart-section {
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

/* 购物车表格样式 */
.cart-table-container {
  margin-bottom: 30px;
  overflow-x: auto;
}

.cart-table {
  width: 100%;
  border-collapse: collapse;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.cart-table th,
.cart-table td {
  padding: 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.cart-table th {
  background-color: #f8f9fa;
  font-weight: 600;
  color: #333;
}

.cart-item-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.item-image {
  width: 80px;
  height: 80px;
  background-color: #f0f0f0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-placeholder {
  font-size: 2rem;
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
  font-size: 0.9rem;
  color: #666;
  line-height: 1.4;
}

.cart-item-price {
  color: #e74c3c;
  font-weight: 500;
}

.cart-item-quantity {
  text-align: center;
}

.quantity-control {
  display: inline-flex;
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.quantity-btn {
  padding: 6px 12px;
  border: none;
  background-color: white;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 1rem;
}

.quantity-btn:hover:not(:disabled) {
  background-color: #f0f0f0;
}

.quantity-btn:disabled {
  color: #999;
  cursor: not-allowed;
}

.quantity-value {
  padding: 6px 20px;
  font-weight: 500;
  border-left: 1px solid #ddd;
  border-right: 1px solid #ddd;
}

.cart-item-subtotal {
  color: #e74c3c;
  font-weight: 600;
}

.delete-btn {
  padding: 6px 12px;
  background-color: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.delete-btn:hover {
  background-color: #c0392b;
}

/* 购物车操作按钮 */
.cart-actions {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.clear-cart-btn {
  padding: 8px 15px;
  background-color: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.clear-cart-btn:hover {
  background-color: #c0392b;
}

.continue-shopping-btn {
  padding: 8px 15px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.continue-shopping-btn:hover {
  background-color: #f0f0f0;
  border-color: #3498db;
  color: #3498db;
}

/* 购物车总结 */
.cart-summary {
  display: flex;
  justify-content: flex-end;
  margin-top: 40px;
}

.summary-content {
  background-color: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 300px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 1rem;
}

.summary-label {
  color: #666;
}

.summary-value {
  font-weight: 500;
  color: #333;
}

.total-price {
  color: #e74c3c;
  font-size: 1.3rem;
  font-weight: 600;
}

.checkout-btn {
  width: 100%;
  padding: 12px;
  background-color: #2ecc71;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 20px;
  font-weight: 500;
  font-size: 1.1rem;
  transition: background-color 0.3s;
}

.checkout-btn:hover {
  background-color: #27ae60;
}

/* 空购物车样式 */
.empty-cart {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.empty-cart-content {
  text-align: center;
}

.empty-cart-icon {
  font-size: 5rem;
  margin-bottom: 20px;
  color: #bdc3c7;
}

.empty-cart-content h3 {
  font-size: 1.5rem;
  margin-bottom: 10px;
  color: #333;
}

.empty-cart-content p {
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
</style>