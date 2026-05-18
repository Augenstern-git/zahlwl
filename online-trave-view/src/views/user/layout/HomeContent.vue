<template>
  <div class="content-container">
    <!-- 新闻公告区域 -->
    <div class="news-section-wrapper">
      <news-section />
    </div>
    <!-- 景区展示区域 -->
    <scenic-gallery />
    <!-- 服务项目区域已移除 -->
  </div>
</template>

<script>
import NewsSection from '@/views/user/layout/components/NewsSection.vue'
import ScenicGallery from '@/views/user/layout/components/ScenicGallery.vue'

export default {
  name: 'HomeContent',
  components: {
    NewsSection,
    ScenicGallery
  }
}
</script>

<style scoped>
/* 内容区域样式 */
.content-container {
  width: 80%;
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
}

/* 新闻区域包装器 */
.news-section-wrapper {
  margin-top: 0; /* 移除与轮播图的间距 */
}

/* 服务项目区域样式已移除 */

/* 景区展示区域样式 */
.scenic-gallery {
  padding: 20px 0;
}
.scenic-gallery h2 {
  font-size: 20px;
  margin-bottom: 10px;
}
.scenic-card {
  margin-bottom: 10px;
  transition: transform 0.3s;
  cursor: pointer;
}
.scenic-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}
.scenic-image {
  width: 100%;
  display: block;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .content-container {
    width: 90%;
  }
}

@media (max-width: 480px) {
  .content-container {
    width: 95%;
    padding: 0 10px;
  }
}
</style> 