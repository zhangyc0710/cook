<template>
  <div class="dish-management">
    <!-- 头部导航组件 -->
    <Header />
    
    
    <!-- 页面内容 -->
    <div class="page-content">
      <div class="page-header">
        <h1>菜品管理</h1>
        <button class="add-dish-btn" @click="$router.push('/dish/add')">
          <i class="icon-add">+</i> 添加菜品
        </button>
      </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <input 
        type="text" 
        v-model="searchForm.dishName" 
        placeholder="菜品名称" 
        class="search-input"
      />
      <select v-model="searchForm.categoryId" class="filter-select">
        <option value="">选择分类</option>
        <option value="1">主食</option>
        <option value="2">菜品</option>
        <option value="3">饮品</option>
      </select>
      <select v-model="searchForm.status" class="filter-select">
        <option value="">全部状态</option>
        <option value="0">下架</option>
        <option value="1">上架</option>
      </select>
      <button @click="handleSearch" class="search-btn">搜索</button>
    </div>
    
    <!-- 菜品列表 -->
    <div class="dish-list">
      <table class="dish-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>菜品名称</th>
            <th>分类</th>
            <th>价格</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="dish in dishList" :key="dish.dishId">
            <td>{{ dish.dishId }}</td>
            <td>{{ dish.dishName }}</td>
            <td>{{ dish.category }}</td>
            <td>¥{{ dish.price.toFixed(2) }}</td>
            <td>
              <span :class="['status-tag', dish.status === 1 ? 'status-on' : 'status-off']">
                {{ dish.status === 1 ? '上架' : '下架' }}
              </span>
            </td>
            <td>
              <button @click="handleEdit(dish.dishId)" class="btn-edit">编辑</button>
              <button 
                @click="handleChangeStatus(dish.dishId, dish.status)" 
                :class="['btn-status', dish.status === 1 ? 'btn-off' : 'btn-on']"
              >
                {{ dish.status === 1 ? '下架' : '上架' }}
              </button>
              <button @click="handleDelete(dish.dishId)" class="btn-delete">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <button @click="handlePageChange(1)" :disabled="page === 1">首页</button>
      <button @click="handlePageChange(page - 1)" :disabled="page === 1">上一页</button>
      <span class="page-info">第 {{ page }} / {{ totalPages }} 页</span>
      <button @click="handlePageChange(page + 1)" :disabled="page >= totalPages">下一页</button>
      <button @click="handlePageChange(totalPages)" :disabled="page >= totalPages">末页</button>
    </div>
    
    <!-- 关闭页面内容容器 -->
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { dishApi } from '../../api/dish'
import Header from '../../components/Header.vue'

const router = useRouter()

// 搜索表单
const searchForm = ref({
  dishName: '',
  categoryId: '',
  status: ''
})

// 菜品列表
const dishList = ref([])

// 分页数据
const page = ref(1)
const size = ref(10)
const total = ref(0)
const pages = ref(1)

// 计算总页数
const totalPages = computed(() => pages.value)

// 获取分类名称
const getCategoryName = (categoryId) => {
  const categories = {
    1: '主食',
    2: '菜品',
    3: '饮品'
  }
  return categories[categoryId] || '其他'
}

// 加载菜品列表
const loadDishList = async () => {
  try {
    const params = {
      pageNum: page.value,
      pageSize: size.value,
      dishName: searchForm.value.dishName,
      categoryId: searchForm.value.categoryId ? Number(searchForm.value.categoryId) : undefined,
      status: searchForm.value.status ? Number(searchForm.value.status) : undefined
    }
    
    const response = await dishApi.getDishList(params)
    dishList.value = response.data.list
    total.value = response.data.total
    pages.value = response.data.pages
  } catch (error) {
    console.error('获取菜品列表失败:', error)
    alert('获取菜品列表失败，请稍后重试')
  }
}

// 搜索处理
const handleSearch = () => {
  page.value = 1
  loadDishList()
}

// 分页处理
const handlePageChange = (newPage) => {
  if (newPage >= 1 && newPage <= totalPages.value) {
    page.value = newPage
    loadDishList()
  }
}

// 编辑菜品
const handleEdit = (dishId) => {
  router.push(`/dish/edit/${dishId}`)
}

// 改变菜品状态
const handleChangeStatus = async (dishId, currentStatus) => {
  try {
    const newStatus = currentStatus === 1 ? 0 : 1
    await dishApi.updateDishStatus(dishId, parseInt(newStatus))
    alert(`菜品已${newStatus === 1 ? '上架' : '下架'}`)
    loadDishList()
  } catch (error) {
    console.error('更新菜品状态失败:', error)
    alert('更新菜品状态失败，请稍后重试')
  }
}

// 删除菜品
const handleDelete = async (dishId) => {
  if (!confirm('确定要删除这个菜品吗？')) {
    return
  }
  
  try {
    await dishApi.deleteDish(dishId)
    alert('菜品删除成功')
    loadDishList()
  } catch (error) {
    console.error('删除菜品失败:', error)
    alert('删除菜品失败，请稍后重试')
  }
}

// 页面加载时获取菜品列表
onMounted(() => {
  // 加载菜品列表
  loadDishList()
})
</script>

<style scoped>
.dish-management {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}



/* 页面内容样式 */
.page-content {
  padding: 40px 0;
  padding-top: 120px;
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 1.5rem;
  color: #333;
}

.add-dish-btn {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.add-dish-btn:hover {
  background-color: #2980b9;
}

.icon-add {
  margin-right: 5px;
  font-style: normal;
}

.search-filter {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input, .filter-select {
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.search-input {
  width: 200px;
}

.filter-select {
  width: 120px;
}

.search-btn {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-btn:hover {
  background-color: #2980b9;
}

.dish-list {
  margin-bottom: 20px;
}

.dish-table {
  width: 100%;
  border-collapse: collapse;
}

.dish-table th, .dish-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.dish-table th {
  background-color: #f5f5f5;
  font-weight: 600;
  color: #333;
}

.status-tag {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.status-on {
  background-color: #e8f5e9;
  color: #4caf50;
}

.status-off {
  background-color: #ffebee;
  color: #f44336;
}

.btn-edit, .btn-status, .btn-delete {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.8rem;
  margin-right: 5px;
  transition: background-color 0.3s;
}

.btn-edit {
  background-color: #3498db;
  color: white;
}

.btn-edit:hover {
  background-color: #2980b9;
}

.btn-status.btn-on {
  background-color: #4caf50;
  color: white;
}

.btn-status.btn-off {
  background-color: #f44336;
  color: white;
}

.btn-delete {
  background-color: #f44336;
  color: white;
}

.btn-delete:hover {
  background-color: #d32f2f;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
}

.pagination button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background-color: white;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.pagination button:hover:not(:disabled) {
  background-color: #f5f5f5;
}

.pagination button:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.page-info {
  color: #666;
}
</style>