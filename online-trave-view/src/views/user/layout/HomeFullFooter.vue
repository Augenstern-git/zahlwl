<template>
  <footer class="footer">
    <div class="footer-container">
      <el-row :gutter="40" class="footer-content">
        <el-col :xs="24" :sm="8">
          <h3>景区热线</h3>
          <p>旅游咨询: 0745-6855105</p>
          <p>邮 箱:&nbsp; 2567650258@qq.com</p>
        </el-col>
        <el-col :xs="24" :sm="8">
          <h3>友情链接</h3>
          <p>
            <a
              style="color: #ccc"
              href="http://www.chnzj.gov.cn/chnzj/c102437/mlzj.shtml"
              >芷江文旅</a
            >
            |
            <a style="color: #ccc" href="http://whhlyt.hunan.gov.cn/"
              >湖南文旅</a
            >
            |
            <a style="color: #ccc" href="https://zahlblog.top" target="_blank">个人博客</a>
          </p>
        </el-col>
        <el-col :xs="24" :sm="8">
          <h3>联系我们</h3>
          <p>电话: 18474520281</p>
          <p>邮箱: 2904390296@qq.com</p>
        </el-col>
      </el-row>
      <div class="footer-copy" style="color: #ccc">
        Copyright &copy; 芷岸花澜文旅系统 版权所有 &nbsp;|&nbsp;
        <a href="http://beian.miit.gov.cn/" style="color: #ccc" target="_blank"
          >湘ICP备2025130031号</a
        >
        &nbsp;|&nbsp;
        <!-- 给图片添加 vertical-align: middle 实现与文字对齐 -->
        <img
          src="@/assets/images/head-logo.png"
          width="20"
          style="vertical-align: middle"
        />
        <a
          href="http://beian.mps.gov.cn/#/query/webSearch?code=43122802000159"
          rel="noreferrer"
          style="color: #ccc"
          target="_blank"
          >湘公网安备43122802000159号</a
        >
      </div>
    </div>
  </footer>
</template>

<script>
export default {
  name: "HomeFullFooter",
  methods: {
    
  },
};
</script>

<style scoped>
/* 页脚样式 */
.footer {
  background: #333;
  color: #fff;
  padding: 20px 0;
  display: flex;
  justify-content: center;
  width: 100%;
}

.footer-container {
  width: 80%;
  max-width: 1200px;
  padding: 0 20px;
}

.footer-content {
  display: flex;
  flex-wrap: wrap;
}

.footer-content h3 {
  color: #fff;
  margin-bottom: 15px;
  font-size: 18px;
}

.footer-content p {
  color: #ccc;
  margin: 8px 0;
  line-height: 1.5;
}

.footer-content .el-col {
  padding: 0 20px;
}

.footer-copy {
  text-align: center;
  margin-top: 20px;
  color: #aaa;
  padding-top: 15px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .footer-container {
    width: 90%;
  }

  .footer-content h3 {
    margin-top: 15px;
  }

  .footer-content .el-col {
    margin-bottom: 20px;
  }
}

@media (max-width: 480px) {
  .footer-container {
    width: 95%;
    padding: 0 10px;
  }

  .footer-content h3 {
    margin-bottom: 10px;
  }

  .footer-content .el-col {
    padding: 0 10px;
  }
}
</style>
