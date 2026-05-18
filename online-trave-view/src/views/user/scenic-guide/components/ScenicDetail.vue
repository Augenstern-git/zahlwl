<template>
  <div class="scenic-detail-wrapper">
    <div class="scenic-detail-container">
      <!-- 上部分：景区基本信息 -->
      <div class="scenic-info">
        <div class="image-gallery">
          <!-- 主图展示区 -->
          <div class="main-image">
            <img :src="mainImage" alt="景区图片" @error="handleImageError" />
          </div>
          <!-- 缩略图列表 -->
          <div class="thumbnail-list">
            <div v-for="(pic, index) in scenicDetail.pics" :key="index" class="thumbnail-item"
              @click="changeMainImage(pic)" :class="{ active: mainImage === pic }">
              <img :src="pic" :alt="`${scenicDetail.title}图片${index + 1}`" @error="handleImageError" />
            </div>
          </div>
        </div>
        <div class="scenic-basic-info">
          <h1 class="scenic-title">{{ scenicDetail.title || '暂无标题' }}</h1>
          <div class="info-item">
            <span class="label">地　　址：</span>
            <span class="value">{{ scenicDetail.address || '暂无地址信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">开放时间：</span>
            <span class="value">{{ scenicDetail.openTime || '暂无开放时间信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">类　　型：</span>
            <span class="value">{{ scenicDetail.type || '暂无类型信息' }}</span>
          </div>
          <div class="info-item">
            <span class="label">联系电话：</span>
            <span class="value">{{ scenicDetail.contactPhone || '暂无联系电话' }}</span>
          </div>
          <div class="favorite-btn" :class="{ 'is-favorited': isFavorited }" @click="handleFavorite">
            <i :class="isFavorited ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
            <span>{{ isFavorited ? '已收藏' : '收藏' }}</span>
          </div>
        </div>
      </div>

      <!-- 下部分：详情选项卡 -->
      <div class="detail-tabs">
        <div class="tab-header">
          <div v-for="(tab, index) in tabs" :key="index" class="tab-item" :class="{ active: activeTab === tab.key }"
            @click="switchTab(tab.key)">
            {{ tab.name }}
          </div>
        </div>
        <div class="tab-content">
          <!-- 景点详情 -->
          <div v-if="activeTab === 'detail'" class="tab-pane">
            <div v-if="scenicDetail.description" class="scenic-description" v-html="scenicDetail.description"></div>
            <div v-else class="scenic-description">暂无景点详情信息</div>
            <div class="scenic-policy" v-if="scenicDetail.policy">
              <h3>游览须知</h3>
              <div v-html="scenicDetail.policy"></div>
            </div>
          </div>

          <!-- 评论 -->
          <div v-if="activeTab === 'comments'" class="tab-pane">
            <scenic-comments :scenic-id="$route.params.id"></scenic-comments>
          </div>

          <!-- 评分 -->
          <div v-if="activeTab === 'rating'" class="tab-pane">
            <scenic-rating :scenic-id="$route.params.id"></scenic-rating>
          </div>

          <!-- 票价 -->
          <div v-if="activeTab === 'tickets'" class="tab-pane">
            <scenic-tickets :scenic-id="$route.params.id" :scenic-name="scenicDetail.title"></scenic-tickets>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getScenicDetail } from '@/api/scenicArea';
import { addFavorite, cancelFavorite, checkUserFavorite } from '@/api/userFavorite';
import ScenicComments from './ScenicComments.vue';
import ScenicRating from './ScenicRating.vue';
import ScenicTickets from './ScenicTickets.vue';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'ScenicDetail',
  components: {
    ScenicComments,
    ScenicRating,
    ScenicTickets
  },
  data() {
    return {
      scenicDetail: {},
      mainImage: '',
      activeTab: 'detail',
      isFavorited: false,
      tabs: [
        { key: 'detail', name: '景点详情' },
        { key: 'comments', name: '评论' },
        { key: 'rating', name: '评分' },
        { key: 'tickets', name: '票价' }
      ],
      // 默认图片URL
      defaultImage: DEFAULT_IMAGE_URL
    };
  },
  created() {
    // 确保获取最新的用户信息
    if (this.$store.getters.isLoggedIn) {
      this.$store.dispatch('getUserInfo');
    }
    this.fetchScenicDetail();
    // 检查是否已收藏
    this.checkFavorite();
  },
  methods: {
    async fetchScenicDetail() {
      try {
        const id = this.$route.params.id;
        const response = await getScenicDetail(id);
        if (response.code === 200) {
          this.scenicDetail = response.data;
          
          // 处理主图和图片列表
          if (this.scenicDetail.pics && this.scenicDetail.pics.length > 0) {
            this.scenicDetail.pics = this.scenicDetail.pics.map(pic => this.formatImageUrl(pic));
          } else {
            this.scenicDetail.pics = [];
          }
          
          this.mainImage = this.formatImageUrl(this.scenicDetail.mainPic) || 
            (this.scenicDetail.pics && this.scenicDetail.pics.length > 0 ? 
              this.scenicDetail.pics[0] : 
              'http://www.chnzj.gov.cn/chnzj/c102445/202502/0a85737a2d8646eab1591f5c2c98dba6/images/a4a85c785fd740fe8caa00e21ef66b6a.png');
        } else {
          this.$message.error(response.msg || '获取景区详情失败');
        }
      } catch (error) {
        console.error('获取景区详情失败:', error);
      }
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
    handleImageError(event) {
      // 设置为默认图片
      event.target.src = this.defaultImage;
    },
    
    changeMainImage(pic) {
      this.mainImage = pic;
    },
    switchTab(tabKey) {
      this.activeTab = tabKey;
    },
    // 处理收藏/取消收藏
    handleFavorite() {
      // 检查用户是否登录，使用Vuex中的状态
      if (!this.$store.getters.isLoggedIn) {
        this.$message.warning('请先登录');
        this.$router.push('/login');
        return;
      }

      if (this.isFavorited) {
        // 取消收藏
        this.cancelFavorite();
      } else {
        // 添加收藏
        this.addFavorite();
      }
    },

    // 添加收藏
    addFavorite() {
      const params = {
        scenicAreaId: this.$route.params.id
      };

      addFavorite(params)
        .then(res => {
          if (res.code === 200) {
            this.isFavorited = true;
            this.$message.success('收藏成功');
          } else {
            this.$message.error(res.msg || '收藏失败');
          }
        })
        .catch(err => {
          console.error('收藏失败:', err);

        });
    },

    // 取消收藏
    cancelFavorite() {
      const params = {
        scenicAreaId: this.$route.params.id
      };

      cancelFavorite(params)
        .then(res => {
          if (res.code === 200) {
            this.isFavorited = false;
            this.$message.info('已取消收藏');
          } else {
            this.$message.error(res.msg || '取消收藏失败');
          }
        })
        .catch(err => {
          console.error('取消收藏失败:', err);
        });
    },

    // 检查是否已收藏
    checkFavorite() {
      // 使用Vuex中的登录状态
      if (!this.$store.getters.isLoggedIn) {
        this.isFavorited = false;
        return;
      }

      const params = {
        scenicAreaId: this.$route.params.id
      };

      checkUserFavorite(params)
        .then(res => {
          if (res.code === 200) {
            this.isFavorited = res.data;
          }
        })
        .catch(err => {
          console.error('检查收藏状态失败:', err);
        });
    }
  }
};
</script>

<style scoped>
.scenic-detail-wrapper {
  padding: 30px 20px;
  background-color: #f5f5f5;
  min-height: calc(100vh - 200px);
}

.scenic-detail-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px;
  background-color: #fff;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}

.scenic-info {
  display: flex;
  margin-bottom: 30px;
}

.image-gallery {
  flex: 1;
  margin-right: 20px;
}

.main-image {
  width: 100%;
  height: 350px;
  overflow: hidden;
  margin-bottom: 10px;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  white-space: nowrap;
  padding-bottom: 8px;
  width: 100%;
  scrollbar-width: thin;
  scrollbar-color: #0f9876 #f1f1f1;
  justify-content: flex-start;
}

.thumbnail-list::-webkit-scrollbar {
  height: 6px;
}

.thumbnail-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.thumbnail-list::-webkit-scrollbar-thumb {
  background: #0f9876;
  border-radius: 3px;
}

.thumbnail-item {
  width: 80px;
  height: 80px;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
}

.thumbnail-item.active {
  border: 2px solid #0f9876;
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.scenic-basic-info {
  flex: 1;
  padding: 0 20px;
}

.scenic-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0;
  margin-bottom: 20px;
}

.info-item {
  margin-bottom: 15px;
  font-size: 16px;
  display: flex;
}

.label {
  color: #666;
  width: 100px;
  flex-shrink: 0;
}

.value {
  color: #333;
}

.favorite-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background-color: #0f9876;
  color: white;
  padding: 8px 20px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  width: auto;
  min-width: 90px;
  margin-top: 20px;
  font-weight: 500;
  white-space: nowrap;
}

.favorite-btn:hover {
  background-color: #5BC0C9;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.favorite-btn.is-favorited {
  background-color: #FF9800;
}

.favorite-btn.is-favorited:hover {
  background-color: #F57C00;
}

.favorite-btn i {
  font-size: 16px;
  margin-right: 4px;
  flex-shrink: 0;
}

.favorite-btn span {
  font-size: 14px;
  line-height: 1;
}

.detail-tabs {
  margin-top: 30px;
}

.tab-header {
  display: flex;
  border-bottom: 1px solid #ddd;
  flex-wrap: wrap;
}

.tab-item {
  padding: 12px 25px;
  cursor: pointer;
  font-size: 16px;
  color: #666;
  position: relative;
  transition: all 0.3s;
}

.tab-item.active {
  color: #0f9876;
  font-weight: bold;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #0f9876;
}

.tab-content {
  padding: 20px 0;
}

.tab-pane {
  line-height: 1.8;
  overflow: hidden;
  width: 100%;
  box-sizing: border-box;
}

.scenic-description {
  margin-bottom: 30px;
  text-indent: 2em;
  color: #333;
  font-size: 16px;
  line-height: 1.8;
  padding: 0 10px;
}

/* 处理文章内容中的图片和文本 */
.scenic-description :deep(img) {
  width: 100% !important;
  height: auto !important;
  display: block;
  margin: 15px 0;
  border-radius: 0;
  box-sizing: border-box;
  object-fit: cover;
}

.scenic-description :deep(p img) {
  width: 100% !important;
  height: auto !important;
  display: block;
  margin: 15px 0;
  border-radius: 0;
  box-sizing: border-box;
  object-fit: cover;
}

.scenic-description :deep(p) {
  margin-bottom: 15px;
  line-height: 1.8;
  max-width: 100%;
  box-sizing: border-box;
}

/* 移除所有列表样式 */
.scenic-description :deep(ul),
.scenic-description :deep(ol) {
  list-style: none !important;
  padding-left: 0 !important;
  margin-left: 0 !important;
}

.scenic-description :deep(li) {
  list-style-type: none !important;
  list-style-image: none !important;
  list-style-position: outside !important;
  padding-left: 0 !important;
  margin-left: 0 !important;
  display: block !important;
}

/* 确保所有可能的列表样式都被重置 */
.scenic-description :deep(*:not(img) ul),
.scenic-description :deep(*:not(img) ol),
.scenic-description :deep(*:not(img) li) {
  list-style: none !important;
  list-style-type: none !important;
  list-style-image: none !important;
  padding-left: 0 !important;
  margin-left: 0 !important;
}

.scenic-policy h3 {
  margin-bottom: 15px;
  font-size: 18px;
  color: #333;
}

.tickets-placeholder {
  text-align: center;
  padding: 50px 0;
  color: #999;
  font-size: 16px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .scenic-detail-wrapper {
    padding: 15px 10px;
  }

  .scenic-detail-container {
    padding: 15px;
    border-radius: 6px;
  }

  .scenic-info {
    flex-direction: column;
  }

  .image-gallery {
    margin-right: 0;
    margin-bottom: 20px;
  }

  .main-image {
    height: 250px;
  }

  .thumbnail-list {
    justify-content: flex-start;
    padding-bottom: 8px;
  }

  .scenic-basic-info {
    padding: 0;
  }

  .info-item {
    flex-direction: column;
  }

  .label {
    width: 100%;
    margin-bottom: 5px;
  }

  .tab-item {
    padding: 10px 15px;
    font-size: 14px;
  }

  .tab-content {
    padding: 15px 0;
  }

  .scenic-description {
    padding: 0;
    font-size: 15px;
    text-indent: 1.5em;
  }

  .scenic-description :deep(img),
  .scenic-description :deep(p img) {
    width: 100% !important;
    height: auto !important;
    max-height: none !important;
    margin: 10px 0;
    border-radius: 0;
    object-fit: cover;
  }

  .scenic-description :deep(p) {
    margin-bottom: 12px;
    line-height: 1.6;
  }
}

@media (max-width: 480px) {
  .scenic-detail-wrapper {
    padding: 10px 5px;
  }

  .scenic-detail-container {
    padding: 12px;
    border-radius: 4px;
  }

  .main-image {
    height: 200px;
  }

  .thumbnail-item {
    width: 60px;
    height: 60px;
  }

  .scenic-title {
    font-size: 20px;
    margin-bottom: 10px;
  }

  .tab-header {
    justify-content: space-between;
  }

  .tab-item {
    padding: 8px 10px;
    font-size: 13px;
    flex: 1;
    text-align: center;
  }

  .scenic-description {
    font-size: 14px;
    text-indent: 1em;
  }

  .scenic-description :deep(img),
  .scenic-description :deep(p img) {
    width: 100% !important;
    height: auto !important;
    max-height: none !important;
    margin: 8px 0;
  }

  .scenic-description :deep(p) {
    margin-bottom: 10px;
    line-height: 1.5;
  }

  .tab-content {
    padding: 10px 0;
  }
}
</style>