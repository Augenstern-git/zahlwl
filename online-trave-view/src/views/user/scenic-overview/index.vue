<template>
  <div class="scenic-overview">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区概况"></page-header>
    
    <div class="content-container">
      <!-- 子页面导航 -->
      <div class="tab-navigation">
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'intro' }" 
          @click="activeTab = 'intro'"
        >
          景区简介
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'culture' }" 
          @click="activeTab = 'culture'"
        >
          民族风俗
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'history' }" 
          @click="activeTab = 'history'"
        >
          历史人文
        </div>
      </div>
      
      <!-- 内容区域 -->
      <div class="tab-content">
        <!-- 景区简介 -->
        <scenic-intro v-if="activeTab === 'intro'" />
        
        <!-- 民族风俗 -->
        <ethnic-customs v-if="activeTab === 'culture'" />
        
        <!-- 历史人文 -->
        <historical-culture v-if="activeTab === 'history'" />
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import ScenicIntro from './components/ScenicIntro.vue';
import EthnicCustoms from './components/EthnicCustoms.vue';
import HistoricalCulture from './components/HistoricalCulture.vue';

export default {
  name: 'ScenicOverview',
  components: {
    PageHeader,
    ScenicIntro,
    EthnicCustoms,
    HistoricalCulture
  },
  data() {
    return {
      // 是否为移动端
      isMobile: false,
      // 当前激活的标签页
      activeTab: 'intro'
    }
  },
  created() {
    // 初始化根据路由参数设置当前标签页
    this.setActiveTabFromRoute();
  },
  mounted() {
    // 检测是否为移动端
    this.checkIsMobile();
    window.addEventListener('resize', this.checkIsMobile);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.checkIsMobile);
  },
  watch: {
    // 监听标签页变化，更新路由
    activeTab(newTab) {
      if (this.$route.path !== `/user/scenic-overview/${newTab}`) {
        this.$router.push(`/user/scenic-overview/${newTab}`);
      }
    },
    // 监听路由变化，更新标签页
    '$route'(to) {
      this.setActiveTabFromRoute();
    }
  },
  methods: {
    // 检测是否为移动端
    checkIsMobile() {
      this.isMobile = window.innerWidth <= 768;
    },
    // 从路由中设置当前激活的标签页
    setActiveTabFromRoute() {
      const path = this.$route.path;
      if (path.includes('/intro')) {
        this.activeTab = 'intro';
      } else if (path.includes('/culture')) {
        this.activeTab = 'culture';
      } else if (path.includes('/history')) {
        this.activeTab = 'history';
      } else {
        // 默认显示景区简介
        this.activeTab = 'intro';
      }
    }
  }
}
</script>

<style scoped>
.scenic-overview {
  width: 100%;
}
.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 标签导航样式 */
.tab-navigation {
  display: flex;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 30px;
  position: relative; /* 添加相对定位 */
}

.tab-item {
  padding: 10px 20px;
  margin-right: 10px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
  position: relative; /* 添加相对定位 */
  bottom: -1px; /* 确保下划线与导航栏下边框对齐 */
}

.tab-item:hover {
  color: #0f9876;
}

.tab-item.active {
  color: #0f9876;
  border-bottom-color: #0f9876;
}

/* 移动端样式适配 */
@media (max-width: 768px) {
  .tab-navigation {
    overflow-x: auto;
    white-space: nowrap;
    padding-bottom: 0; /* 移除底部内边距 */
    scrollbar-width: none; /* Firefox */
    -ms-overflow-style: none; /* IE and Edge */
  }
  
  .tab-navigation::-webkit-scrollbar {
    display: none; /* Chrome, Safari and Opera */
  }
  
  .tab-item {
    padding: 10px 15px;
    font-size: 14px;
    bottom: -1px; /* 确保下划线与导航栏下边框对齐 */
  }
}
</style> 