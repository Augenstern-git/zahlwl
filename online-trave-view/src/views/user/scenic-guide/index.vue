<template>
  <div class="scenic-guide">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区指南"></page-header>
    
    <div class="content-container">
      <div class="guide-content">
        <div class="guide-layout">
          <!-- 左侧景区分类，只在有数据时渲染 -->
          <div class="category-sidebar" v-if="categories.length > 0">
            <div 
              v-for="category in categories" 
              :key="category.id" 
              class="category-item"
              :class="{ active: activeCategoryId === category.id }"
              @click="selectCategory(category.id)"
            >
              {{ category.name }}
            </div>
          </div>
          
          <!-- 右侧景区列表 -->
          <div class="scenic-list-container">
            <div class="scenic-list" v-if="scenicList.length > 0">
              <div 
                v-for="scenic in scenicList" 
                :key="scenic.id" 
                class="scenic-card"
                @click="goToDetail(scenic.id)"
              >
                <div class="scenic-image-container">
                  <img :src="scenic.cover" :alt="scenic.name" class="scenic-image" @error="handleImageError">
                </div>
                <div class="scenic-info">
                  <h3 class="scenic-title">{{ scenic.name }}</h3>
                  <p class="scenic-time">开放时间：{{ scenic.openTime }}</p>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无景区信息" :image-size="200"></el-empty>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { queryCategories } from '@/api/scenicCategory';
import { queryScenicAreas } from '@/api/scenicArea';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'ScenicGuide',
  components: {
    PageHeader
  },
  data() {
    return {
      // 景区分类列表
      categories: [],
      // 景区信息列表
      scenicList: [],
      // 当前选中的分类ID
      activeCategoryId: null,
      // 加载状态
      loading: false,
      // 默认图片URL
      defaultImage: DEFAULT_IMAGE_URL
    }
  },
  created() {
    this.fetchCategories();
  },
  methods: {
    // 获取景区分类
    fetchCategories() {
      this.loading = true;
      queryCategories({})
        .then(res => {
          if (res.code === 200 && res.data && res.data.length > 0) {
            // 将数据逆序排列，确保热门景点排在第一位
            this.categories = [...res.data].reverse();
            // 默认选中第一个分类
            if (this.categories.length > 0) {
              this.selectCategory(this.categories[0].id);
            }
          } else {
            this.$message.warning('获取景区分类失败');
            this.categories = []; // 不设置默认分类
          }
        })
        .catch(err => {
          console.error('获取景区分类出错:', err);
          this.$message.error('获取景区分类出错');
          this.categories = []; // 不设置默认分类
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 设置默认分类数据 - 空实现，不再使用默认数据
    setDefaultCategories() {
      this.categories = [];
    },
    
    // 选择分类
    selectCategory(categoryId) {
      this.activeCategoryId = categoryId;
      this.fetchScenicList(categoryId);
    },
    
    // 获取景区列表
    fetchScenicList(categoryId) {
      this.loading = true;
      queryScenicAreas({
        categoryId: categoryId,
        status: 1 // 只获取已启用的景区
      })
        .then(res => {
          if (res.code === 200 && res.data) {
            this.scenicList = res.data.map(item => ({
              id: item.id,
              name: item.name,
              cover: this.formatImageUrl(item.cover),
              openTime: item.openTime || '暂无开放时间信息'
            }));
          } else {
            this.$message.warning('获取景区列表失败');
            this.scenicList = [];
          }
        })
        .catch(err => {
          console.error('获取景区列表出错:', err);
          this.$message.error('获取景区列表出错');
          this.scenicList = [];
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 格式化图片URL
    formatImageUrl(url) {
      if (!url) {
        return this.defaultImage;
      }
      
      // 检查URL是否包含localhost，如果包含则替换为实际的服务器地址
      if (url.includes('localhost')) {
        const baseUrl = process.env.VUE_APP_BASE_API || '';
        const apiPath = url.substring(url.indexOf('/api'));
        return baseUrl + apiPath;
      }
      
      return url;
    },
    
    // 处理图片加载错误
    handleImageError(event) {
      // 设置为默认图片
      event.target.src = this.defaultImage;
    },
    
    // 跳转到景区详情页
    goToDetail(id) {
      this.$router.push(`/user/scenic-guide/detail/${id}`);
    }
  }
}
</script>

<style scoped>
.scenic-guide {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

.guide-content {
  margin-top: 20px;
}

.guide-layout {
  display: flex;
  gap: 20px;
}

/* 左侧分类样式 */
.category-sidebar {
  width: 200px;
  flex-shrink: 0;
  border: 1px solid #eee;
  border-radius: 4px;
  overflow: hidden;
  background-color: #fff;
}

.category-item {
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 1px solid #f5f5f5;
  text-align: center;
  font-size: 16px;
}

.category-item:hover {
  background-color: #f5f5f5;
  color: #0f9876;
}

.category-item.active {
  background-color: #e1f5ee;
  color: #0f9876;
  font-weight: bold;
}

.category-item:last-child {
  border-bottom: none;
}

/* 右侧景区列表样式 */
.scenic-list-container {
  flex: 1;
}

.scenic-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.scenic-card {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  cursor: pointer;
  background-color: #fff;
}

.scenic-card:hover {
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.scenic-card:hover .scenic-image {
  transform: scale(1.15);
}

.scenic-image-container {
  height: 180px;
  overflow: hidden;
}

.scenic-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
  transform-origin: center center;
}

.scenic-info {
  padding: 15px;
}

.scenic-title {
  font-size: 16px;
  margin: 0 0 10px;
  color: #333;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.scenic-time {
  font-size: 14px;
  color: #666;
  margin: 0;
}

/* 响应式布局 */
@media (max-width: 992px) {
  .scenic-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .guide-layout {
    flex-direction: column;
  }
  
  .category-sidebar {
    width: 100%;
    margin-bottom: 20px;
  }
  
  .category-item {
    padding: 12px;
  }
}

@media (max-width: 576px) {
  .scenic-list {
    grid-template-columns: 1fr;
  }
}

/* 移除景区卡片在移动端的悬停效果 */
@media (max-width: 768px) {
  .scenic-card:hover {
    transform: none;
  }
}
</style> 