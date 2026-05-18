<template>
  <div class="index">
    <div class="content-wrapper">
      <!-- 轮播图区域 -->
      <home-carousel />

      <!-- 主体内容区域 -->
      <home-content />
    </div>

    <!-- 首页使用完整版页脚 -->
    <home-full-footer />
    
    <!-- 右侧固定浮层 -->
    <floating-panel />
    
    <!-- 聊天弹窗 -->
    <chat-popup :visible="showChatPopup" @close="closeChatPopup" />
  </div>
</template>

<script>
import HomeCarousel from './HomeCarousel.vue'
import HomeContent from './HomeContent.vue'
import HomeFullFooter from './HomeFullFooter.vue'
import FloatingPanel from './components/FloatingPanel.vue'
import ChatPopup from './components/ChatPopup.vue'

export default {
  name: 'Home',
  components: {
    HomeCarousel,
    HomeContent,
    HomeFullFooter,
    FloatingPanel,
    ChatPopup
  },
  data() {
    return {
      // 是否为移动端
      isMobile: false,
      // 是否显示聊天弹窗
      showChatPopup: false
    }
  },
  activated() {
    // 使用keep-alive时，页面被激活时检测是否为移动端
    this.checkIsMobile()
  },
  created() {
    // 检测是否为移动端
    this.checkIsMobile()
    window.addEventListener('resize', this.checkIsMobile)
    
    // 监听聊天弹窗显示/隐藏事件
    this.$root.$on('toggle-chat-popup', (show) => {
      this.showChatPopup = show;
    });
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.checkIsMobile)
    // 移除事件监听
    this.$root.$off('toggle-chat-popup');
  },
  methods: {
    // 检测是否为移动端
    checkIsMobile() {
      this.isMobile = window.innerWidth <= 768
    },
    
    // 关闭聊天弹窗
    closeChatPopup() {
      this.showChatPopup = false;
    }
  }
}
</script>

<style scoped>
.index {
  width: 100%;
  position: relative;
  min-height: 100vh; /* 确保内容区域至少有一个屏幕的高度 */
}

.content-wrapper {
  margin-top: 0; /* 移除顶部边距 */
  transition: opacity 0.3s ease; /* 添加淡入淡出效果 */
}

@media (max-width: 768px) {
  .content-wrapper {
    margin-top: 0; /* 移动端不需要顶部边距 */
  }
}
</style> 