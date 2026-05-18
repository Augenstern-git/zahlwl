<template>
  <div class="forbidden-container">
    <div class="forbidden-content">
      <h1>403</h1>
      <h2>抱歉，您没有权限访问此页面</h2>
      <p>请联系管理员获取相应权限</p>
      <el-button type="primary" @click="goBack">返回上一页</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Forbidden',
  methods: {
    goBack() {
      this.$router.go(-1)
    }
  }
}
</script>

<style scoped>
.forbidden-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
}

.forbidden-content {
  text-align: center;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.forbidden-content h1 {
  font-size: 72px;
  color: #409EFF;
  margin: 0;
  line-height: 1.2;
}

.forbidden-content h2 {
  font-size: 24px;
  color: #303133;
  margin: 20px 0;
}

.forbidden-content p {
  font-size: 16px;
  color: #606266;
  margin-bottom: 30px;
}
</style> 