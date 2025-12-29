<template>
  <div class="not-found">
    <h1 class="error-code">404</h1>
    <h2 class="error-message">页面不存在</h2>
    <p class="error-description">您访问的页面不存在或已被删除</p>
    <router-link to="/" class="back-home">返回首页</router-link>
  </div>
</template>

<script setup>
// 404页面
</script>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  text-align: center;
  padding: 20px;
}

.error-code {
  font-size: 8rem;
  font-weight: 700;
  color: #3498db;
  margin-bottom: 20px;
}

.error-message {
  font-size: 2rem;
  color: #333;
  margin-bottom: 10px;
}

.error-description {
  font-size: 1.2rem;
  color: #666;
  margin-bottom: 30px;
}

.back-home {
  background-color: #3498db;
  color: white;
  padding: 12px 30px;
  border-radius: 4px;
  text-decoration: none;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.back-home:hover {
  background-color: #2980b9;
}
</style>