<template>
  <footer class="footer">
    <div class="footer-copy" style="color:#ccc">
      Copyright &copy; 芷岸花澜文旅系统  |  <a href="http://beian.miit.gov.cn/" style="color: #ccc;" target="_blank">湘ICP备2025130031号</a>
    </div>
  </footer>
</template>

<script>
export default {
  name: "HomeFooter",
};
</script>

<style scoped>
/* 页脚样式 */
.footer {
  background: #333;
  color: #fff;
  padding: 15px 0;
  display: flex;
  justify-content: center;
  width: 100%;
  margin-top: 20px;
}

.footer-copy {
  text-align: center;
  color: #aaa;
  font-size: 14px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .footer {
    padding: 12px 0;
  }

  .footer-copy {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .footer {
    padding: 10px 0;
  }

  .footer-copy {
    font-size: 12px;
  }
}
</style>