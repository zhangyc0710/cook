<template>
  <div class="dish-edit">
    <!-- 头部导航 -->
    <header class="order-header">
      <div class="header-content">
        <div class="logo">
          <router-link to="/">商家管理系统</router-link>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item active">菜品管理</router-link>
          <router-link to="/order" class="nav-item">订单管理</router-link>
        </nav>
        
        <div class="user-info">
          <span class="welcome-text">欢迎，{{ userInfo.username }}</span>
          <button @click="handleLogout" class="logout-btn">退出登录</button>
        </div>
      </div>
    </header>
    
    <div class="page-header">
      <h1>{{ isEditing ? '编辑菜品' : '添加菜品' }}</h1>
      <button class="back-btn" @click="$router.push('/')">返回列表</button>
    </div>
    
    <!-- 菜品表单 -->
    <form @submit.prevent="handleSubmit" class="dish-form">
      <div class="form-group">
        <label for="dishName" class="form-label">菜品名称 <span class="required">*</span></label>
        <input
          type="text"
          id="dishName"
          v-model="dishForm.dishName"
          class="form-input"
          placeholder="请输入菜品名称"
          required
        />
      </div>
      
      <div class="form-group">
        <label for="categoryId" class="form-label">分类 <span class="required">*</span></label>
        <select v-model="dishForm.categoryId" id="categoryId" class="form-select" required>
          <option value="">选择分类</option>
          <option value="1">主食</option>
          <option value="2">菜品</option>
          <option value="3">饮品</option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="price" class="form-label">价格（元） <span class="required">*</span></label>
        <input
          type="number"
          id="price"
          v-model.number="dishForm.price"
          class="form-input"
          placeholder="请输入价格"
          step="0.01"
          min="0"
          required
        />
      </div>
      
      <div class="form-group">
        <label for="stock" class="form-label">库存 <span class="required">*</span></label>
        <input
          type="number"
          id="stock"
          v-model.number="dishForm.stock"
          class="form-input"
          placeholder="请输入库存"
          min="0"
          required
        />
      </div>
      
      <div class="form-group">
        <label for="description" class="form-label">描述</label>
        <textarea
          id="description"
          v-model="dishForm.description"
          class="form-textarea"
          placeholder="请输入菜品描述"
          rows="4"
        ></textarea>
      </div>
      
      <div class="form-group">
        <label for="imageUrl" class="form-label">图片URL</label>
        <input
          type="text"
          id="imageUrl"
          v-model="dishForm.imageUrl"
          class="form-input"
          placeholder="请输入图片URL"
        />
      </div>
      
      <div class="form-actions">
        <button type="reset" class="btn-cancel" @click="$router.push('/')">取消</button>
        <button type="submit" class="btn-submit" :disabled="loading">
          {{ loading ? '保存中...' : '保存' }}
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { dishApi } from '../../api/dish'

const router = useRouter()
const route = useRoute()

// 加载状态
const loading = ref(false)

// 用户信息
const userInfo = ref({ username: '' })

// 获取用户信息
const getUserInfo = () => {
  const user = localStorage.getItem('userInfo')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}

// 是否编辑模式
const isEditing = computed(() => !!route.params.id)

// 菜品表单
const dishForm = reactive({
  dishId: undefined,
  dishName: '',
  categoryId: '',
  price: null,
  stock: null,
  description: '',
  imageUrl: '',
  status: 1 // 默认上架状态
})

// 加载菜品详情
const loadDishDetail = async () => {
  try {
    loading.value = true
    const response = await dishApi.getDishDetail(route.params.id)
    
    // 填充表单数据
    const dish = response.data
    dishForm.dishId = dish.dishId
    dishForm.dishName = dish.dishName
    dishForm.categoryId = dish.categoryId
    dishForm.price = dish.price
    // 后端API返回的数据中可能没有stock字段，根据实际情况处理
    dishForm.stock = dish.stock || 0
    dishForm.description = dish.description || ''
    dishForm.imageUrl = dish.imgUrl || dish.imageUrl || ''
    // 确保status字段存在
    dishForm.status = dish.status || 1
  } catch (error) {
    console.error('获取菜品详情失败:', error)
    alert('获取菜品详情失败，请稍后重试')
    router.push('/')
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    loading.value = true
    
    // 验证表单
    if (!dishForm.dishName || !dishForm.categoryId || dishForm.price === null || dishForm.stock === null) {
      alert('请填写所有必填字段')
      return
    }
    
    // 获取商家ID（实际项目中应该从登录用户信息中获取）
    const merchantId = 1 // 假设商家ID为1，实际项目中应该从localStorage获取
    
    const formData = {
      ...dishForm,
      merchantId
    }
    
    // 根据模式调用不同的API
    if (isEditing.value) {
      // 编辑模式
      await dishApi.updateDish(formData)
      alert('菜品更新成功')
    } else {
      // 添加模式
      await dishApi.addDish(formData)
      alert('菜品添加成功')
    }
    
    // 返回列表页
    router.push('/')
  } catch (error) {
    console.error('保存菜品失败:', error)
    alert(error.message || '保存失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 编辑模式下加载菜品详情
onMounted(() => {
  // 获取用户信息
  getUserInfo()
  
  if (isEditing.value) {
    loadDishDetail()
  }
})
</script>

<style scoped>
.dish-edit {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 1.5rem;
  color: #333;
}

.back-btn {
  background-color: #95a5a6;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.back-btn:hover {
  background-color: #7f8c8d;
}

.dish-form {
  max-width: 600px;
  margin: 0 auto;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
}

.required {
  color: #e74c3c;
}

.form-input, .form-select, .form-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  transition: border-color 0.3s;
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 2px rgba(52, 152, 219, 0.1);
}

.form-textarea {
  resize: vertical;
  min-height: 100px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 30px;
  justify-content: flex-end;
}

.btn-cancel, .btn-submit {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
}

.btn-cancel:hover {
  background-color: #7f8c8d;
}

.btn-submit {
  background-color: #3498db;
  color: white;
}

.btn-submit:hover {
  background-color: #2980b9;
}

.btn-submit:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}
</style>