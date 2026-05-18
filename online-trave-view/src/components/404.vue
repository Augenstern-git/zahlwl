<template>
  <div class="error-page">
    <div class="content">
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在。</p>
      <el-button type="primary" @click="$router.push('/user')">返回首页</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'NotFound',
  data() {
    return {};
  },
};
</script>

<style scoped>
.error-page {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
}

.content {
  text-align: center;
}

h1 {
  font-size: 6rem;
  color: #f56c6c;
}

p {
  font-size: 1.5rem;
  margin: 20px 0;
  color: #666;
}
</style>