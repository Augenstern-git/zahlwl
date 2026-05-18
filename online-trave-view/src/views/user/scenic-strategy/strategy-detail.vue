<template>
  <div class="strategy-detail">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区攻略"></page-header>
    
    <div class="content-container">
      <!-- 子页面导航 -->
      <div class="tab-navigation">
        <div 
          class="tab-item" 
          :class="{ active: $route.path === '/user/scenic-strategy/strategy-list' }" 
          @click="$router.push('/user/scenic-strategy/strategy-list')"
        >
          攻略专区
        </div>
        <div 
          class="tab-item" 
          :class="{ active: $route.path === '/user/scenic-strategy/publish-strategy' }" 
          @click="$router.push('/user/scenic-strategy/publish-strategy')"
        >
          发布攻略
        </div>
        <div 
          class="tab-item" 
          :class="{ active: $route.path === '/user/scenic-strategy/my-strategy' }" 
          @click="$router.push('/user/scenic-strategy/my-strategy')"
        >
          我的攻略
        </div>
      </div>
      
      <div v-loading="loading" class="detail-content">
        <div v-if="strategy" class="strategy-detail-card">
          <h1 class="detail-title">{{ strategy.title }}</h1>
          <div class="detail-meta">
            <div class="author-info">
              <el-avatar :size="32" :src="formatImageUrl(strategy.userAvatar)" @error="handleAvatarError">
                <i class="el-icon-user-solid"></i>
              </el-avatar>
              <span class="author-name">{{ strategy.userName }}</span>
            </div>
            <div class="scenic-name">
              <i class="el-icon-location"></i>
              <span>{{ strategy.scenicName }}</span>
            </div>
            <div class="publish-time">
              <i class="el-icon-time"></i>
              <span>{{ formatDate(strategy.createTime) }}</span>
            </div>
          </div>
          <div class="detail-body" v-html="processContent(strategy.content)"></div>
        </div>
        <el-empty v-else description="暂无攻略数据"></el-empty>
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { queryStrategy } from '@/api/scenicStrategy';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'StrategyDetail',
  components: {
    PageHeader
  },
  data() {
    return {
      loading: false,
      strategy: null,
      defaultImage: DEFAULT_IMAGE_URL
    }
  },
  created() {
    this.getStrategyDetail();
  },
  methods: {
    // 获取攻略详情
    getStrategyDetail() {
      const strategyId = this.$route.params.id;
      if (!strategyId) {
        this.$message.error('攻略ID不存在');
        this.$router.push('/user/scenic-strategy/strategy-list');
        return;
      }

      this.loading = true;
      queryStrategy({ id: strategyId })
        .then(response => {
          if (response.data && response.data.length > 0) {
            this.strategy = response.data[0];
          } else {
            this.$message.error('获取攻略详情失败');
            this.$router.push('/user/scenic-strategy/strategy-list');
          }
        })
        .catch(error => {
          console.error('获取攻略详情失败:', error);
          this.$message.error('获取攻略详情失败');
          this.$router.push('/user/scenic-strategy/strategy-list');
        })
        .finally(() => {
          this.loading = false;
        });
    },
    // 格式化日期
    formatDate(date) {
      if (!date) return '';
      if (typeof date === 'string' && date.includes(' ')) {
        return date.split(' ')[0];
      }
      return date;
    },
    
    // 格式化图片URL
    formatImageUrl(url) {
      if (!url) {
        // 如果没有图片URL，返回默认图片
        return this.defaultImage;
      }
      
      // 检查URL是否包含localhost，如果包含则替换为实际的服务器地址
      if (url.includes('localhost')) {
        // 根据环境替换服务器地址
        const baseUrl = process.env.VUE_APP_BASE_API || '';
        // 提取API路径部分，移除localhost部分
        const apiPath = url.substring(url.indexOf('/api'));
        // 组合新的URL
        return baseUrl + apiPath;
      }
      
      return url;
    },
    
    // 处理头像加载错误
    handleAvatarError(e) {
      e.target.src = this.defaultImage;
    },
    
    // 处理攻略内容，为图片添加错误处理
    processContent(content) {
      if (!content) return '';
      
      // 创建临时DOM元素解析HTML
      const tempDiv = document.createElement('div');
      tempDiv.innerHTML = content;
      
      // 处理所有图片
      const images = tempDiv.querySelectorAll('img');
      images.forEach(img => {
        // 添加onerror属性，处理图片加载失败
        img.setAttribute('onerror', `this.src='${this.defaultImage}'`);
        
        // 移除可能的内联样式
        img.removeAttribute('style');
        img.removeAttribute('width');
        img.removeAttribute('height');
      });
      
      return tempDiv.innerHTML;
    }
  }
}
</script>

<style scoped>
.strategy-detail {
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
  position: relative;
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
  position: relative;
  bottom: -1px;
}

.tab-item:hover {
  color: #0f9876;
}

.tab-item.active {
  color: #0f9876;
  border-bottom-color: #0f9876;
}

.detail-content {
  background-color: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.strategy-detail-card {
  max-width: 800px;
  margin: 0 auto;
}

.detail-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.detail-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 30px;
  color: #666;
  font-size: 14px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author-name {
  font-weight: 500;
}

.scenic-name, .publish-time {
  display: flex;
  align-items: center;
  gap: 4px;
}

.detail-body {
  line-height: 1.8;
  color: #333;
  padding: 20px 0;
}

.detail-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
  margin: 10px 0;
}

.detail-body :deep(p) {
  margin: 16px 0;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 24px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .content-container {
    padding: 20px 15px 30px;
  }
  
  .detail-content {
    padding: 20px;
  }
  
  .detail-title {
    font-size: 24px;
  }
  
  .detail-meta {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
}
</style> 