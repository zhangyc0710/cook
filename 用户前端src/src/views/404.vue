<template>
  <div class="not-found">
    <h1>404</h1>
    <h2>页面不存在</h2>
    <p>抱歉，您访问的页面不存在或已被删除</p>
    <router-link to="/" class="back-home">返回首页</router-link>
  </div>
</template>

<script setup>
// 404页面逻辑
</script>

<style scoped>
.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 80vh;
  text-align: center;
  padding: 20px;
}

.not-found h1 {
  font-size: 8rem;
  font-weight: 700;
  color: #e74c3c;
  margin: 0;
}

.not-found h2 {
  font-size: 2rem;
  font-weight: 600;
  color: #333;
  margin: 20px 0;
}

.not-found p {
  font-size: 1.2rem;
  color: #666;
  margin: 0 0 30px;
}

.back-home {
  display: inline-block;
  padding: 12px 30px;
  background-color: #3498db;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-size: 1.1rem;
  transition: background-color 0.3s;
}

.back-home:hover {
  background-color: #2980b9;
}
</style>