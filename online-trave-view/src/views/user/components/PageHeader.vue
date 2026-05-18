<template>
  <div class="page-header">
    <!-- 顶部背景图区域 -->
    <div class="banner-area" :style="bannerStyle">
      <div class="banner-text">{{ title }}</div>
      <div class="breadcrumb-container">
        <el-breadcrumb separator="›">
          <el-breadcrumb-item :to="{ path: '/user' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{ title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'PageHeader',
  props: {
    // 页面标题
    title: {
      type: String,
      required: true
    },
    // 自定义背景图
    backgroundImage: {
      type: String,
      default: require('@/assets/bg.jpg')
    },
    // 背景图显示模式：contain(完整显示)、cover(覆盖)、auto(原始大小)
    backgroundSize: {
      type: String,
      default: 'contain'
    },
    // 背景位置
    backgroundPosition: {
      type: String,
      default: 'center'
    }
  },
  data() {
    return {
      // 是否已加载图片
      imageLoaded: false,
      // 占位背景色
      placeholderColor: '#f5f5f5'
    }
  },
  computed: {
    // 根据加载状态返回实际的背景图片样式
    bannerStyle() {
      return {
        backgroundImage: `url(${this.backgroundImage})`,
        backgroundSize: 'cover',
        backgroundPosition: 'center 30%'
      }
    }
  },
  mounted() {
    // 直接加载图片，不使用懒加载
    this.loadImage()
  },
  methods: {
    // 加载图片
    loadImage() {
      // 创建一个新的Image对象来预加载图片
      const img = new Image()
      img.onload = () => {
        // 图片加载完成后，设置imageLoaded为true
        this.imageLoaded = true
      }
      img.src = this.backgroundImage
      
      // 如果图片已经缓存，onload可能不会触发，所以检查complete属性
      if (img.complete) {
        this.imageLoaded = true
      }
    }
  }
}
</script>

<style scoped>
.page-header {
  width: 100%;
}

/* 顶部背景图区域 */
.banner-area {
  width: 100%;
  height: 360px;
  background-repeat: no-repeat; /* 防止图片重复 */
  background-size: 100% 100%; /* 强制拉伸填满整个区域 */
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  margin-top: 0; /* 移除顶部间距 */
  background-color: #f5f5f5; /* 添加占位背景色 */
  transition: background-image 0.3s ease; /* 添加过渡效果 */
  overflow: hidden; /* 防止内容溢出 */
}

.banner-area::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.4); /* 半透明黑色遮罩 */
}

.banner-text {
  font-size: 48px;
  font-weight: bold;
  color: #ffffff;
  text-align: center;
  position: relative;
  z-index: 2;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
}

.breadcrumb-container {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  padding: 10px 0;
  text-align: center;
  z-index: 2;
}

.breadcrumb-container >>> .el-breadcrumb {
  font-size: 14px;
  display: inline-block;
  font-weight: normal;
  padding: 5px 15px;
}

.breadcrumb-container >>> .el-breadcrumb__separator {
  color: #fff;
}

.breadcrumb-container >>> .el-breadcrumb__inner {
  color: #fff;
  font-weight: normal;
}

.breadcrumb-container >>> .el-breadcrumb__item:last-child .el-breadcrumb__inner {
  color: #0f9876;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .banner-area {
    height: 260px;
  }
  
  .banner-text {
    font-size: 32px;
  }
}

@media (max-width: 480px) {
  .banner-area {
    height: 220px;
  }
  
  .banner-text {
    font-size: 28px;
  }
  
  .breadcrumb-container >>> .el-breadcrumb {
    font-size: 12px;
    padding: 3px 15px;
  }
}
</style> 