<template>
  <section class="news-section" v-if="hasData">
    <div class="section-header">
      <div class="tab-nav">
        <a
          v-for="category in categories"
          :key="category.id"
          :class="[
            'tab-item',
            activeTab === category.id.toString() ? 'active' : '',
          ]"
          @click="activeTab = category.id.toString()"
        >
          {{ category.name }}
        </a>
      </div>
      <router-link class="more-link" to="/user/scenic-info"
        >更多 <i class="el-icon-arrow-right"></i
      ></router-link>
    </div>

    <div class="news-container">
      <div
        v-for="(category, index) in categories"
        :key="index"
        v-show="activeTab === category.id.toString()"
      >
        <div class="news-list">
          <div
            v-for="(item, idx) in getCategoryItems(category.id)"
            :key="idx"
            class="news-item"
          >
            <div class="news-card" @click="handleNewsClick(item)">
              <div class="news-image">
                <img 
                  :src="placeholderImage" 
                  :data-src="item.cover"
                  :alt="item.title" 
                  class="lazy-image"
                  ref="lazyImages"
                />
              </div>
              <div class="news-content">
                <h3 class="news-title">{{ item.title }}</h3>
                <p class="news-date">{{ item.date }}</p>
                <p class="news-abstract">{{ item.abstract }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script>
import { queryInfoList } from "@/api/scenicInfo";
import { queryStrategyList } from "@/api/scenicStrategy";
import { queryCategories } from "@/api/scenicInfoCategory";
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: "NewsSection",
  data() {
    return {
      // 分类数据
      categories: [],
      // 新闻项目
      newsItems: [],
      // 攻略项目
      strategyItems: [],
      // 当前激活的新闻选项卡
      activeTab: "",
      // 是否有数据
      hasData: false,
      // 图片懒加载相关
      imageObserver: null,
      placeholderImage: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23cccccc'/%3E%3Ctext x='50%25' y='50%25' font-size='18' text-anchor='middle' alignment-baseline='middle' font-family='monospace, sans-serif' fill='%23333333'%3E加载中...%3C/text%3E%3C/svg%3E"
    };
  },
  created() {
    this.fetchCategories();
  },
  mounted() {
    this.initLazyLoading();
  },
  updated() {
    // 在DOM更新后重新初始化懒加载
    this.$nextTick(() => {
      this.initLazyLoading();
    });
  },
  beforeDestroy() {
    // 销毁观察器
    if (this.imageObserver) {
      this.imageObserver.disconnect();
    }
  },
  methods: {
    // 初始化懒加载功能
    initLazyLoading() {
      // 如果已经有观察器，先断开连接
      if (this.imageObserver) {
        this.imageObserver.disconnect();
      }
      
      // 检查浏览器是否支持 IntersectionObserver
      if ('IntersectionObserver' in window) {
        this.imageObserver = new IntersectionObserver((entries, observer) => {
          entries.forEach(entry => {
            if (entry.isIntersecting) {
              const img = entry.target;
              const src = img.dataset.src;
              
              if (src) {
                // 创建一个新的图片对象来预加载
                const newImg = new Image();
                newImg.onload = () => {
                  // 直接设置图片src，不再通过数据绑定
                  img.src = src;
                  img.classList.add('lazy-loaded');
                  
                  // 找到对应的新闻项并更新其loadedCover (保留这一步以维持数据一致性)
                  const newsItem = this.newsItems.find(item => item.cover === src);
                  if (newsItem) {
                    this.$set(newsItem, 'loadedCover', src);
                  }
                };
                newImg.onerror = () => {
                  // 加载失败时使用默认图片
                  const defaultImg = DEFAULT_IMAGE_URL;
                  img.src = defaultImg;
                  img.classList.add('lazy-error');
                  
                  const newsItem = this.newsItems.find(item => item.cover === src);
                  if (newsItem) {
                    this.$set(newsItem, 'loadedCover', defaultImg);
                  }
                };
                newImg.src = src;
                
                // 加载后取消观察
                observer.unobserve(img);
              }
            }
          });
        }, {
          root: null,
          rootMargin: '0px',
          threshold: 0.1
        });
        
        // 开始观察所有图片
        this.$nextTick(() => {
          const images = this.$refs.lazyImages;
          if (images) {
            const imageArray = Array.isArray(images) ? images : [images];
            imageArray.forEach(img => {
              if (img) {
                this.imageObserver.observe(img);
              }
            });
          }
        });
      } else {
        // 如果浏览器不支持 IntersectionObserver，直接加载所有图片
        this.newsItems.forEach(item => {
          this.$set(item, 'loadedCover', item.cover);
        });
      }
    },
    
    // 获取分类数据
    fetchCategories() {
      queryCategories({})
        .then((res) => {
          if (res.code === 200 && res.data && res.data.length > 0) {
            this.categories = res.data.reverse(); // 将数据逆序
            // 设置默认激活的选项卡
            if (this.categories.length > 0) {
              this.activeTab = this.categories[0].id.toString();
            }
            // 获取新闻和攻略数据
            this.fetchNewsData();
          } else {
            console.error("获取分类数据失败");
            this.hasData = false;
          }
        })
        .catch((err) => {
          console.error("获取分类数据失败", err);
          this.hasData = false;
        });
    },

    // 设置默认分类数据
    setDefaultCategories() {
      this.categories = [
        { id: 1, name: "最新动态" },
        { id: 16, name: "游玩攻略" },
        { id: 2, name: "景区公告" },
        { id: 13, name: "景区资讯" },
        { id: 15, name: "景区活动" },
        { id: 3, name: "商务合作" },
      ];
      if (this.categories.length > 0) {
        this.activeTab = this.categories[0].id.toString();
      }
      this.fetchNewsData();
    },

    // 获取新闻数据和攻略数据
    fetchNewsData() {
      // 获取资讯信息，包括攻略数据
      queryInfoList({
        current: 0,
        size: 20,
      })
        .then((res) => {
          if (res.code === 200 && res.data && res.data.length > 0) {
            this.newsItems = res.data.map((item) => ({
              id: item.id,
              categoryId: item.infoTypeId,
              title: item.infoTitle,
              abstract: item.infoAbstract,
              cover: this.formatImageUrl(item.cover),
              date: this.formatDate(item.createtime),
              content: item.content,
              author: item.author,
              source: item.source,
              infoStatus: item.infoStatus,
            }));
            
            // 检查是否有可显示的数据
            this.checkHasData();
          } else {
            // 如果API返回数据为空
            this.setDefaultNewsData();
          }
        })
        .catch((err) => {
          console.error("获取数据失败", err);
          this.setDefaultNewsData();
        });
    },

    // 设置默认数据
    setDefaultNewsData() {
      this.newsItems = [];
      this.hasData = false;
    },

    // 检查是否有可显示的数据
    checkHasData() {
      // 遍历所有分类，检查是否有任何一个分类有可显示的数据
      for (const category of this.categories) {
        const items = this.getCategoryItems(category.id);
        if (items.length > 0) {
          this.hasData = true;
          return;
        }
      }
      this.hasData = false;
    },

    // 根据分类ID获取对应的新闻项目
    getCategoryItems(categoryId) {
      // 将categoryId转换为数字进行比较
      const categoryIdNum = parseInt(categoryId);

      // 根据分类ID筛选数据，同时只返回状态为1(已发布)的项目
      const items = this.newsItems.filter(
        (item) => item.categoryId === categoryIdNum && item.infoStatus === 1
      );

      // 按创建时间倒序排序
      items.sort((a, b) => new Date(b.date) - new Date(a.date));

      // 返回前4条数据
      return items.slice(0, 4);
    },

    // 格式化日期
    formatDate(timestamp) {
      if (!timestamp) return "";
      const date = new Date(timestamp);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(
        2,
        "0"
      )}-${String(date.getDate()).padStart(2, "0")}`;
    },

    // 格式化图片URL
    formatImageUrl(url) {
      if (!url) {
        // 如果没有图片URL，返回默认图片
        return DEFAULT_IMAGE_URL;
      }

      // 检查URL是否包含localhost，如果包含则替换为实际的服务器地址
      if (url.includes("localhost")) {
        // 根据环境替换服务器地址
        const baseUrl = process.env.VUE_APP_BASE_API || "";
        // 提取API路径部分，移除localhost部分
        const apiPath = url.substring(url.indexOf("/api"));
        // 组合新的URL
        return baseUrl + apiPath;
      }

      return url;
    },

    // 处理新闻卡片点击事件
    handleNewsClick(item) {
      // 跳转到详情页，并传递文章ID
      this.$router.push(`/user/scenic-info/detail/${item.id}`);
    },
  },
};
</script>

<style scoped>
/* 新闻公告区域样式 */
.news-section {
  border-radius: 8px;
  padding: 20px;
  background-color: #ffffff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

/* 头部导航栏 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  /* margin-bottom: 15px; */
  border-bottom: 1px solid #eee;
  padding: 0 15px;
}

.tab-nav {
  display: flex;
  overflow-x: auto;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 8px;
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

.tab-nav::-webkit-scrollbar {
  display: none; /* Chrome, Safari and Opera */
}

.tab-item {
  padding: 8px 16px;
  font-size: 16px;
  color: #333;
  cursor: pointer;
  text-decoration: none;
  position: relative;
  margin-right: 10px;
}

.tab-item.active {
  color:  #0f9876;
  font-weight: bold;
}

.tab-item.active::after {
  content: "";
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color:  #0f9876;
}

.more-link {
  color: #999;
  font-size: 14px;
  text-decoration: none;
  display: flex;
  align-items: center;
}

/* 新闻列表容器 */
.news-container {
  margin-top: 20px;
  padding: 0 15px;
}

.news-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

/* 新闻卡片样式 - 增强层次感 */
.news-item {
  overflow: hidden;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.news-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.news-card {
  display: flex;
  background: #f8f8f8;
  overflow: hidden;
  box-shadow: 0 1px 4px 0 rgba(0, 0, 0, 0.02);
  cursor: pointer;
  height: 164px;
  transition: all 0.3s;
}

.news-image {
  width: 230px;
  min-width: 130px;
  height: 164px;
  overflow: hidden;
  position: relative;
}

.news-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  left: 0;
  top: 0;
  z-index: 1; /* 确保图片在最上层 */
}

/* 添加特定样式覆盖全局懒加载样式 */
.news-image .lazy-image {
  opacity: 1;
  filter: blur(0);
  transition: transform 0.3s ease;
}

.news-image .lazy-image.lazy-loaded {
  transform: scale(1);
}

.news-card:hover .news-image img {
  transform: none;
}

.news-content {
  padding: 10px 12px;
  display: flex;
  flex-direction: column;
  flex: 1;
  background-color: #f8f8f8;
}

.news-title {
  font-size: 14px;
  font-weight: bold;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.3;
  color: #333;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.news-date {
  font-size: 12px;
  color: #999;
  margin: 15px 0 10px 0;
}

.news-abstract {
  font-size: 12px;
  color: #666;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
  margin: 0;
  flex: 1;
}

/* 响应式调整 */
@media (max-width: 992px) {
  .news-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .news-item {
    padding: 15px;
  }

  .news-item:hover {
    transform: translateY(-3px);
  }

  .news-card {
    flex-direction: column;
    height: auto;
  }

  .news-image {
    width: 100%;
    min-width: 100%;
    height: 0;
    padding-bottom: 52%;
    position: relative;
  }

  .news-image img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .news-content {
    padding: 12px 15px;
  }

  .news-title {
    font-size: 15px;
    margin: 0;
    padding-bottom: 12px;
  }

  .news-date {
    margin: 18px 0 12px 0;
  }

  .news-abstract {
    font-size: 13px;
    -webkit-line-clamp: 2;
  }
}

@media (max-width: 480px) {
  .news-section {
    padding: 15px;
  }

  .news-list {
    gap: 15px;
  }

  .news-item {
    margin-bottom: 15px;
    padding: 12px;
  }

  .news-item:hover {
    transform: translateY(-2px);
  }

  .news-image {
    padding-bottom: 56%;
  }

  .news-content {
    padding: 10px 12px;
  }

  .tab-item {
    padding: 8px 12px;
    font-size: 14px;
  }

  .news-title {
    font-size: 14px;
    padding-bottom: 10px;
  }

  .news-date {
    margin: 15px 0 10px 0;
  }
}
</style>