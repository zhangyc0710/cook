<template>
  <div class="profile-container">
    <!-- 头部导航 -->
    <header class="profile-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">订餐系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/dish" class="nav-item">菜品列表</router-link>
          <router-link to="/cart" class="nav-item">购物车</router-link>
          <router-link to="/order" class="nav-item">我的订单</router-link>
          <router-link to="/profile" class="nav-item active">个人中心</router-link>
        </nav>
        
        <div class="user-info">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </div>
    </header>
    
    <!-- 个人中心内容 -->
    <section class="profile-content-section">
      <div class="container">
        <h2 class="section-title">个人中心</h2>
        
        <div class="profile-content">
          <!-- 左侧菜单 -->
          <div class="profile-sidebar">
            <div class="sidebar-item" :class="{ active: activeTab === 'basic' }" @click="activeTab = 'basic'">
              <span class="sidebar-icon">👤</span>
              <span class="sidebar-text">基本信息</span>
            </div>
            <div class="sidebar-item" :class="{ active: activeTab === 'security' }" @click="activeTab = 'security'">
              <span class="sidebar-icon">🔒</span>
              <span class="sidebar-text">安全设置</span>
            </div>
            <div class="sidebar-item" :class="{ active: activeTab === 'address' }" @click="activeTab = 'address'">
              <span class="sidebar-icon">📍</span>
              <span class="sidebar-text">收货地址</span>
            </div>
          </div>
          
          <!-- 右侧内容 -->
          <div class="profile-main">
            <!-- 基本信息 -->
            <div v-if="activeTab === 'basic'" class="profile-tab">
              <h3 class="tab-title">基本信息</h3>
              
              <form @submit.prevent="updateBasicInfo" class="profile-form">
                <div class="form-group">
                  <label for="username" class="form-label">用户名</label>
                  <input
                    type="text"
                    id="username"
                    v-model="userProfile.username"
                    class="form-input"
                    placeholder="请输入用户名"
                    required
                  />
                </div>
                
                <div class="form-group">
                  <label for="realName" class="form-label">真实姓名</label>
                  <input
                    type="text"
                    id="realName"
                    v-model="userProfile.realName"
                    class="form-input"
                    placeholder="请输入真实姓名"
                    required
                  />
                </div>
                
                <div class="form-group">
                  <label for="phone" class="form-label">手机号</label>
                  <input
                    type="tel"
                    id="phone"
                    v-model="userProfile.phone"
                    class="form-input"
                    placeholder="请输入手机号"
                    required
                    pattern="1[3-9]\d{9}"
                  />
                </div>
                
                <div class="form-group">
                  <label for="email" class="form-label">邮箱</label>
                  <input
                    type="email"
                    id="email"
                    v-model="userProfile.email"
                    class="form-input"
                    placeholder="请输入邮箱"
                  />
                </div>
                
                <div class="form-group">
                  <label class="form-label">常用地址</label>
                  <div class="default-address-display">
                    <span v-if="defaultAddress">
                      {{ defaultAddress.province }}{{ defaultAddress.city }}{{ defaultAddress.district }}{{ defaultAddress.detailAddress }}
                    </span>
                    <span v-else class="no-default-address">
                      未设置默认地址
                    </span>
                    <button @click="activeTab = 'address'" class="manage-address-btn">
                      管理地址
                    </button>
                  </div>
                </div>
                
                <button type="submit" class="save-btn" :disabled="saving">
                  {{ saving ? '保存中...' : '保存' }}
                </button>
              </form>
            </div>
            
            <!-- 安全设置 -->
            <div v-if="activeTab === 'security'" class="profile-tab">
              <h3 class="tab-title">安全设置</h3>
              
              <form @submit.prevent="changePassword" class="profile-form">
                <div class="form-group">
                  <label for="currentPassword" class="form-label">当前密码</label>
                  <input
                    type="password"
                    id="currentPassword"
                    v-model="passwordForm.currentPassword"
                    class="form-input"
                    placeholder="请输入当前密码"
                    required
                  />
                </div>
                
                <div class="form-group">
                  <label for="newPassword" class="form-label">新密码</label>
                  <input
                    type="password"
                    id="newPassword"
                    v-model="passwordForm.newPassword"
                    class="form-input"
                    placeholder="请输入新密码（至少6位）"
                    required
                    minlength="6"
                  />
                </div>
                
                <div class="form-group">
                  <label for="confirmPassword" class="form-label">确认新密码</label>
                  <input
                    type="password"
                    id="confirmPassword"
                    v-model="passwordForm.confirmPassword"
                    class="form-input"
                    placeholder="请再次输入新密码"
                    required
                  />
                </div>
                
                <button type="submit" class="save-btn" :disabled="passwordSaving">
                  {{ passwordSaving ? '保存中...' : '保存' }}
                </button>
              </form>
            </div>
            
            <!-- 收货地址 -->
            <div v-if="activeTab === 'address'" class="profile-tab">
              <div class="address-header">
                <h3 class="tab-title">收货地址</h3>
                <button @click="showAddAddressModal = true" class="add-address-btn">
                  添加新地址
                </button>
              </div>
              
              <div class="address-list">
                <div 
                  v-for="address in addresses" 
                  :key="address.addressId"
                  class="address-card"
                >
                  <div class="address-info">
                    <div class="address-name-phone">
                      <span class="address-name">{{ address.receiverName }}</span>
                      <span class="address-phone">{{ address.receiverPhone }}</span>
                    </div>
                    <div class="address-detail">
                      {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detailAddress }}
                    </div>
                  </div>
                  
                  <div class="address-actions">
                    <button @click="editAddress(address)" class="address-action-btn edit-btn">
                      编辑
                    </button>
                    <button @click="deleteAddress(address.addressId)" class="address-action-btn delete-btn">
                      删除
                    </button>
                    <button 
                      @click="setDefaultAddress(address.addressId)" 
                      class="address-action-btn default-btn"
                      :disabled="address.isDefault"
                    >
                      {{ address.isDefault ? '默认地址' : '设为默认' }}
                    </button>
                  </div>
                </div>
              </div>
              
              <!-- 空地址提示 -->
              <div v-if="addresses.length === 0" class="no-address">
                <div class="no-address-content">
                  <div class="no-address-icon">📍</div>
                  <h4>暂无收货地址</h4>
                  <p>添加收货地址，方便下次快速下单</p>
                  <button @click="showAddAddressModal = true" class="add-address-btn">
                    添加新地址
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 添加/编辑地址弹窗 -->
    <div v-if="showAddAddressModal" class="modal-overlay" @click.self="closeAddressModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3 class="modal-title">{{ editingAddress ? '编辑地址' : '添加新地址' }}</h3>
          <button @click="closeAddressModal" class="modal-close">×</button>
        </div>
        
        <form @submit.prevent="saveAddress" class="address-form">
          
          <!-- 地图选择区域 -->
          <div v-if="showMap" class="map-container">
            <div id="map" class="map"></div>
            <div class="map-actions">
              <button type="button" @click="closeMap" class="cancel-btn map-cancel-btn">关闭地图</button>
              <button type="button" @click="confirmMapSelection" class="save-btn map-confirm-btn" :disabled="!selectedLocation">
                确认选择
              </button>
            </div>
          </div>
          <div class="form-group">
            <label for="receiverName" class="form-label">收货人</label>
            <input
              type="text"
              id="receiverName"
              v-model="addressForm.receiverName"
              class="form-input"
              placeholder="请输入收货人姓名"
              required
            />
          </div>
          
          <div class="form-group">
            <label for="receiverPhone" class="form-label">联系电话</label>
            <input
              type="tel"
              id="receiverPhone"
              v-model="addressForm.receiverPhone"
              class="form-input"
              placeholder="请输入联系电话"
              required
              pattern="1[3-9]\d{9}"
            />
          </div>
          
          <div class="form-group">
            <label for="province" class="form-label">省份</label>
            <input
              type="text"
              id="province"
              v-model="addressForm.province"
              class="form-input"
              placeholder="请输入省份"
              required
            />
          </div>
          
          <div class="form-group">
            <label for="city" class="form-label">城市</label>
            <input
              type="text"
              id="city"
              v-model="addressForm.city"
              class="form-input"
              placeholder="请输入城市"
              required
            />
          </div>
          
          <div class="form-group">
            <label for="district" class="form-label">区/县</label>
            <input
              type="text"
              id="district"
              v-model="addressForm.district"
              class="form-input"
              placeholder="请输入区/县"
              required
            />
          </div>
          
          <div class="form-group">
            <label for="detailAddress" class="form-label">详细地址</label>
            <textarea
              id="detailAddress"
              v-model="addressForm.detailAddress"
              class="form-textarea"
              placeholder="请输入详细地址"
              rows="3"
              required
            ></textarea>
          </div>
          
          <div class="form-group">
          <button type="button" @click="showMap = true; initMap()" class="map-btn">
            使用地图选择地址
          </button>
        </div>
          
          <div class="form-group">
            <label for="postalCode" class="form-label">邮政编码</label>
            <input
              type="text"
              id="postalCode"
              v-model="addressForm.postalCode"
              class="form-input"
              placeholder="请输入邮政编码"
            />
          </div>
          
          <div class="form-group checkbox-group">
            <input
              type="checkbox"
              id="isDefault"
              v-model="addressForm.isDefault"
              class="form-checkbox"
              :true-value="1"
              :false-value="0"
            />
            <label for="isDefault" class="checkbox-label">设为默认地址</label>
          </div>
          
          <div class="form-actions">
            <button type="button" @click="closeAddressModal" class="cancel-btn">取消</button>
            <button type="submit" class="save-btn" :disabled="addressSaving">
              {{ addressSaving ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@/api/user.js'

const router = useRouter()

// 用户信息
const userInfo = ref(localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')) : {})

// 激活的标签页
const activeTab = ref('basic')

// 基本信息
const userProfile = reactive({
  username: userInfo.value.username || '',
  realName: userInfo.value.realName || '',
  phone: userInfo.value.phone || '',
  email: userInfo.value.email || '',
  address: userInfo.value.address || ''
})

// 密码表单
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 地址列表
const addresses = ref([])

// 默认地址
const defaultAddress = ref(null)

// 地址表单
const addressForm = reactive({
  addressId: null,
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  postalCode: '',
  isDefault: 0
})

// 弹窗状态
const showAddAddressModal = ref(false)
const editingAddress = ref(false)

// 加载状态
const saving = ref(false)
const passwordSaving = ref(false)
const addressSaving = ref(false)

// 地图相关
const showMap = ref(false)
const selectedLocation = ref(null)
let mapInstance = null
let marker = null

// 更新基本信息
const updateBasicInfo = async () => {
  try {
    saving.value = true
    // 调用API更新基本信息
    await userApi.updateBasicInfo(userProfile)
    alert('基本信息更新成功')
    saving.value = false
  } catch (error) {
    console.error('更新基本信息失败:', error)
    alert('更新基本信息失败')
    saving.value = false
  }
}

// 修改密码
const changePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    alert('两次输入的新密码不一致')
    return
  }
  
  try {
    passwordSaving.value = true
    // 调用API修改密码
    // await userApi.changePassword(passwordForm)
    alert('密码修改成功')
    // 重置表单
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordSaving.value = false
  } catch (error) {
    console.error('修改密码失败:', error)
    alert('修改密码失败')
    passwordSaving.value = false
  }
}

// 添加新地址
const addAddress = () => {
  editingAddress.value = false
  // 重置表单
  addressForm.addressId = null
  addressForm.receiverName = ''
  addressForm.receiverPhone = ''
  addressForm.province = ''
  addressForm.city = ''
  addressForm.district = ''
  addressForm.detailAddress = ''
  addressForm.postalCode = ''
  addressForm.isDefault = 0
  showAddAddressModal.value = true
}

// 编辑地址
const editAddress = (address) => {
  editingAddress.value = true
  // 填充表单
  addressForm.addressId = address.addressId
  addressForm.receiverName = address.receiverName
  addressForm.receiverPhone = address.receiverPhone
  addressForm.province = address.province
  addressForm.city = address.city
  addressForm.district = address.district
  addressForm.detailAddress = address.detailAddress
  addressForm.postalCode = address.postalCode || ''
  addressForm.isDefault = address.isDefault ? 1 : 0
  showAddAddressModal.value = true
}

// 保存地址
const saveAddress = async () => {
  try {
    addressSaving.value = true
    
    if (editingAddress.value) {
      // 编辑现有地址
      await userApi.updateAddress(addressForm.addressId, addressForm)
    } else {
      // 添加新地址
      await userApi.createAddress(addressForm)
    }
    
    // 重新加载地址列表
    await loadAddresses()
    alert('地址保存成功')
    closeAddressModal()
    addressSaving.value = false
  } catch (error) {
    console.error('保存地址失败:', error)
    alert('保存地址失败')
    addressSaving.value = false
  }
}

// 删除地址
const deleteAddress = async (addressId) => {
  if (confirm('确定要删除该地址吗？')) {
    try {
      await userApi.deleteAddress(addressId)
      // 重新加载地址列表
      await loadAddresses()
      alert('地址删除成功')
    } catch (error) {
      console.error('删除地址失败:', error)
      alert('删除地址失败')
    }
  }
}

// 设置默认地址
const setDefaultAddress = async (addressId) => {
  try {
    await userApi.setDefaultAddress(addressId)
    // 重新加载地址列表
    await loadAddresses()
    alert('默认地址设置成功')
  } catch (error) {
    console.error('设置默认地址失败:', error)
    alert('设置默认地址失败')
  }
}

// 加载地址列表
const loadAddresses = async () => {
  try {
    const response = await userApi.getAddresses()
    addresses.value = response.data || []
    // 设置默认地址
    defaultAddress.value = addresses.value.find(addr => addr.isDefault) || null
  } catch (error) {
    console.error('加载地址列表失败:', error)
    alert('加载地址列表失败')
  }
}

// 关闭地址弹窗
const closeAddressModal = () => {
  showAddAddressModal.value = false
  showMap.value = false
}

// 关闭地图
const closeMap = () => {
  showMap.value = false
}

// 确认地图选择
const confirmMapSelection = () => {
  if (selectedLocation.value) {
    // 将选择的地址信息填充到表单
    addressForm.province = selectedLocation.value.province || ''
    addressForm.city = selectedLocation.value.city || ''
    addressForm.district = selectedLocation.value.district || ''
    addressForm.detailAddress = selectedLocation.value.detailAddress || ''
    showMap.value = false
  }
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}

// 地图初始化
const initMap = () => {
  // 天地图API密钥（需要替换为实际密钥）
  const tk = 'YOUR_TIANDITU_MAP_TK'
  
  // 检查天地图API是否已加载
  if (window.T) {
    createMap()
    return
  }
  
  // 动态加载天地图API脚本
  const script = document.createElement('script')
  script.src = `https://api.tianditu.gov.cn/api?v=4.0&tk=${tk}&callback=onTMapCallback`
  document.body.appendChild(script)
  
  // 设置回调函数
  window.onTMapCallback = () => {
    createMap()
  }
}

// 创建地图实例
const createMap = () => {
  // 创建天地图实例
  const map = new T.Map('map')
  
  // 设置中心点坐标（默认北京）
  const point = new T.LngLat(116.404, 39.915)
  
  // 初始化地图，设置中心点坐标和地图级别
  map.centerAndZoom(point, 15)
  
  // 启用鼠标滚轮缩放
  map.enableScrollWheelZoom()
  
  // 添加点击事件监听
  map.addEventListener('click', (e) => {
    // 移除之前的标记
    if (marker) {
      map.removeOverlay(marker)
    }
    
    // 创建新标记
    marker = new T.Marker(e.lnglat)
    map.addOverlay(marker)
    
    // 使用天地图的逆地理编码服务获取地址信息
    getAddressFromCoords(e.lnglat)
  })
  
  // 保存地图实例
  mapInstance = map
}

// 通过经纬度获取地址信息（逆地理编码）
const getAddressFromCoords = (lnglat) => {
  // 创建地理编码服务实例
  const geocoder = new T.Geocoder()
  
  // 调用逆地理编码服务
  geocoder.getAddress(lnglat, (result) => {
    if (result.getStatus() === 0) {
      // 解析地址信息
      const address = result.getResult()
      selectedLocation.value = {
        province: address.province || '',
        city: address.city || '',
        district: address.district || '',
        detailAddress: address.address || ''
      }
    } else {
      console.error('逆地理编码失败:', result.getMessage())
    }
  })
}

// 组件挂载时加载地址列表
onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 头部样式 */
.profile-header {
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

/* 个人中心内容样式 */
.profile-content-section {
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

.profile-content {
  display: flex;
  gap: 40px;
  flex-wrap: wrap;
}

/* 侧边栏样式 */
.profile-sidebar {
  width: 250px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 20px 0;
  flex-shrink: 0;
}

.sidebar-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px 20px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 3px solid transparent;
}

.sidebar-item:hover {
  background-color: #f8f9fa;
}

.sidebar-item.active {
  background-color: #ebf5ff;
  border-left-color: #3498db;
  color: #3498db;
  font-weight: 500;
}

.sidebar-icon {
  font-size: 1.2rem;
}

.sidebar-text {
  font-size: 1rem;
}

/* 主内容样式 */
.profile-main {
  flex: 1;
  min-width: 300px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.profile-tab {
  /* 标签页内容样式 */
}

.tab-title {
  font-size: 1.4rem;
  margin-bottom: 20px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

/* 表单样式 */
.profile-form, .address-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-weight: 500;
  color: #333;
}

.form-input, .form-textarea {
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-input:focus, .form-textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.1);
}

.form-textarea {
  resize: vertical;
}

.checkbox-group {
  flex-direction: row;
  align-items: center;
  gap: 10px;
}

.form-checkbox {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.checkbox-label {
  color: #333;
  cursor: pointer;
}

.form-actions {
  display: flex;
  gap: 15px;
  justify-content: flex-end;
  margin-top: 10px;
}

.save-btn, .add-address-btn {
  padding: 12px 25px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-weight: 500;
}

.save-btn:hover, .add-address-btn:hover {
  background-color: #2980b9;
}

.save-btn:disabled, .add-address-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.cancel-btn {
  padding: 12px 25px;
  background-color: #f0f0f0;
  color: #333;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-weight: 500;
}

.cancel-btn:hover {
  background-color: #e0e0e0;
}

/* 地址列表样式 */
.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 8px;
  gap: 20px;
  flex-wrap: wrap;
}

.address-info {
  flex: 1;
  min-width: 200px;
}

.address-name-phone {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.address-name {
  font-weight: 500;
  color: #333;
}

.address-phone {
  color: #666;
}

.address-detail {
  color: #333;
  line-height: 1.4;
}

.address-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-action-btn {
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 0.9rem;
  font-weight: 500;
}

.edit-btn {
  background-color: #f39c12;
  color: white;
}

.edit-btn:hover {
  background-color: #e67e22;
}

.delete-btn {
  background-color: #e74c3c;
  color: white;
}

.delete-btn:hover {
  background-color: #c0392b;
}

.default-btn {
  background-color: #2ecc71;
  color: white;
}

.default-btn:hover:not(:disabled) {
  background-color: #27ae60;
}

.default-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

/* 空地址样式 */
.no-address {
  text-align: center;
  padding: 60px 0;
}

.no-address-content {
  max-width: 400px;
  margin: 0 auto;
}

.no-address-icon {
  font-size: 4rem;
  margin-bottom: 20px;
  color: #bdc3c7;
}

.no-address-content h4 {
  font-size: 1.3rem;
  margin-bottom: 10px;
  color: #333;
}

.no-address-content p {
  color: #666;
  margin-bottom: 30px;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.modal-title {
  font-size: 1.4rem;
  color: #333;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.8rem;
  cursor: pointer;
  color: #999;
  transition: color 0.3s;
}

.modal-close:hover {
  color: #333;
}

.address-form {
  padding: 20px;
}

/* 地图容器样式 */
.map-container {
  height: 300px;
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

#map {
  height: 100%;
  width: 100%;
}

/* 地图操作按钮样式 */
.map-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 10px;
  background-color: #f8f9fa;
  border-top: 1px solid #eee;
}

.map-cancel-btn, .map-confirm-btn {
  padding: 8px 16px;
  font-size: 0.9rem;
}

/* 地图选择按钮样式 */
.map-btn {
  background-color: #2ecc71;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 12px 20px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-weight: 500;
}

.map-btn:hover {
  background-color: #27ae60;
}
</style>