<template>
  <div class="strategy-list">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区攻略"></page-header>
    
    <div class="content-container">
      <!-- 子页面导航 - 使用与景区概况相同的样式 -->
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
      
      <div class="list-content">
        <h2 class="page-title">精选旅游攻略</h2>
        <p class="page-description">浏览其他游客分享的旅行经验，发现更多旅游乐趣</p>
        
        <!-- 搜索区域 -->
        <div class="search-container">
          <el-input
            placeholder="搜索攻略标题"
            v-model="queryParams.title"
            clearable
            @keyup.enter.native="getList"
            class="search-input"
          >
            <el-button slot="append" icon="el-icon-search" @click="getList"></el-button>
          </el-input>
        </div>
        
        <!-- 攻略列表 -->
        <div v-loading="loading" class="strategy-cards">
          <el-empty v-if="strategyList.length === 0" description="暂无攻略数据"></el-empty>
          
          <el-card 
            v-for="item in strategyList" 
            :key="item.id" 
            class="strategy-card"
            shadow="hover"
            @click.native="goToDetail(item.id)"
          >
            <div class="strategy-cover">
              <el-image 
                :src="formatImageUrl(item.cover)" 
                fit="cover"
                class="strategy-image"
                @error="handleImageError"
              >
                <div slot="error" class="image-error">
                  <i class="el-icon-picture-outline"></i>
                </div>
              </el-image>
            </div>
            <div class="strategy-info">
              <h3 class="strategy-title">{{ item.title }}</h3>
              <div class="strategy-meta">
                <div class="author-info">
                  <el-avatar :size="24" :src="item.userAvatar">
                    <i class="el-icon-user-solid"></i>
                  </el-avatar>
                  <span class="author-name">{{ item.userName }}</span>
                </div>
                <div class="scenic-name">
                  <i class="el-icon-location"></i>
                  <span>{{ item.scenicName }}</span>
                </div>
                <div class="publish-time">
                  <i class="el-icon-time"></i>
                  <span>{{ formatDate(item.createTime) }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-container" v-if="total > 0">
          <el-pagination
            background
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="queryParams.pageNum"
            :page-sizes="[6, 12, 24, 36]"
            :page-size="queryParams.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            class="desktop-pagination"
          >
          </el-pagination>
          <!-- 移动端简化分页 -->
          <el-pagination
            @current-change="handleCurrentChange"
            :current-page="queryParams.pageNum"
            :page-size="queryParams.pageSize"
            layout="prev, pager, next"
            :total="total"
            :pager-count="5"
            class="mobile-pagination"
          >
          </el-pagination>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { queryStrategyList } from '@/api/scenicStrategy';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'StrategyList',
  components: {
    PageHeader
  },
  data() {
    return {
      // 加载状态
      loading: false,
      // 攻略列表
      strategyList: [],
      // 总条数
      total: 0,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 6,
        title: '',
        auditStatus: 1  // 只显示审核通过的攻略
      },
      // 默认图片
      defaultImage: DEFAULT_IMAGE_URL
    }
  },
  created() {
    this.getList();
  },
  methods: {
    // 获取攻略列表
    getList() {
      this.loading = true;
      queryStrategyList(this.queryParams)
        .then(response => {
          this.strategyList = response.data || [];
          this.total = response.total || 0;
        })
        .catch(error => {
          this.$message.error('获取攻略列表失败');
          console.error(error);
        })
        .finally(() => {
          this.loading = false;
        });
    },
    // 处理每页条数变化
    handleSizeChange(val) {
      this.queryParams.pageSize = val;
      this.getList();
    },
    // 处理页码变化
    handleCurrentChange(val) {
      this.queryParams.pageNum = val;
      this.getList();
    },
    // 跳转到攻略详情页
    goToDetail(id) {
      this.$router.push(`/user/scenic-strategy/detail/${id}`);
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
    // 处理图片加载错误
    handleImageError(e) {
      e.target.src = this.defaultImage;
    }
  }
}
</script>

<style scoped>
.strategy-list {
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

.list-content {
  background-color: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.page-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 15px;
  text-align: center;
}

.page-description {
  text-align: center;
  color: #666;
  margin-bottom: 30px;
}

.search-container {
  max-width: 500px;
  margin: 0 auto 30px;
}

.strategy-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.strategy-card {
  cursor: pointer;
  transition: all 0.3s;
}

.strategy-card:hover {
  transform: translateY(-5px);
}

.strategy-cover {
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
}

.strategy-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.strategy-card:hover .strategy-image {
  transform: scale(1.1);
}

.strategy-info {
  padding: 15px 0;
}

.strategy-title {
  font-size: 16px;
  color: #333;
  margin: 0 0 12px;
  line-height: 1.4;
  height: 44px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.strategy-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #666;
  font-size: 13px;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-name {
  font-weight: 500;
}

.scenic-name, .publish-time {
  display: flex;
  align-items: center;
  gap: 4px;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 24px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 桌面端和移动端分页组件的显示控制 */
.desktop-pagination {
  display: block;
}

.mobile-pagination {
  display: none;
}

/* 响应式布局 */
@media (max-width: 992px) {
  .strategy-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .content-container {
    padding: 20px 15px 30px;
  }
  
  .list-content {
    padding: 20px;
  }
  
  .strategy-cards {
    grid-template-columns: 1fr;
  }
  
  .strategy-cover {
    height: 180px;
  }
  
  .strategy-title {
    font-size: 15px;
    height: 42px;
  }
  
  .strategy-meta {
    font-size: 12px;
  }
  
  /* 移动端分页组件显示控制 */
  .desktop-pagination {
    display: none;
  }
  
  .mobile-pagination {
    display: block;
  }
}

@media (max-width: 480px) {
  /* 在小屏幕设备上隐藏分页组件 */
  .pagination-container {
    display: none;
  }
}
</style> 