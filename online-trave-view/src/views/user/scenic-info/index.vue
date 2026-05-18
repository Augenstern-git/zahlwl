<template>
  <div class="scenic-info">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区资讯"></page-header>

    <div class="content-container">
      <section class="news-section">
        <div class="section-header" v-if="categories.length > 0">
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
        </div>

        <div class="news-container">
          <!-- 有分类数据时显示对应内容 -->
          <template v-if="categories.length > 0">
            <div
              v-for="(category, index) in categories"
              :key="index"
              v-show="activeTab === category.id.toString()"
            >
              <div class="news-list" v-if="hasCategoryData(category.id)">
                <div
                  v-for="(item, idx) in getCategoryItems(category.id)"
                  :key="idx"
                  class="news-item"
                >
                  <div class="news-card" @click="handleNewsClick(item)">
                    <div class="news-image">
                      <img :src="item.cover" :alt="item.title" @error="handleImageError" />
                    </div>
                    <div class="news-content">
                      <h3 class="news-title">{{ item.title }}</h3>
                      <p class="news-date">{{ item.date }}</p>
                      <p class="news-abstract">{{ item.abstract }}</p>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="暂无资讯信息" :image-size="200"></el-empty>
            </div>
          </template>
          
          <!-- 没有任何分类数据时显示空页面 -->
          <el-empty v-if="categories.length === 0" description="暂无资讯信息" :image-size="200"></el-empty>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import { queryInfoList } from "@/api/scenicInfo";
import { queryCategories } from "@/api/scenicInfoCategory";
import PageHeader from '@/views/user/components/PageHeader.vue';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'ScenicInfo',
  components: {
    PageHeader
  },
  data() {
    return {
      // 分类数据
      categories: [],
      // 新闻项目
      newsItems: [],
      // 当前激活的新闻选项卡
      activeTab: "",
      // 默认图片URL
      defaultImage: DEFAULT_IMAGE_URL
    };
  },
  created() {
    this.fetchCategories();
  },
  methods: {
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
            this.categories = []; // 不设置默认分类数据
          }
        })
        .catch((err) => {
          console.error("获取分类数据失败", err);
          this.categories = []; // 不设置默认分类数据
        });
    },

    // 获取新闻数据
    fetchNewsData() {
      // 获取资讯信息
      queryInfoList({
        current: 0,
        size: 100, // 获取更多数据，不限制为4条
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
          } else {
            // 如果API返回数据为空
            this.newsItems = [];
          }
        })
        .catch((err) => {
          console.error("获取数据失败", err);
          this.newsItems = [];
        });
    },

    // 检查分类是否有数据
    hasCategoryData(categoryId) {
      const items = this.getCategoryItems(categoryId);
      return items.length > 0;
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

      // 返回所有数据，不限制数量
      return items;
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
        return this.defaultImage;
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

    // 处理图片加载错误
    handleImageError(event) {
      // 设置为默认图片
      event.target.src = this.defaultImage;
    },

    // 处理新闻卡片点击事件
    handleNewsClick(item) {
      // 跳转到详情页，并传递文章ID
      this.$router.push(`/user/scenic-info/detail/${item.id}`);
    },

    // 设置默认分类数据 - 空实现，以防其他地方调用
    setDefaultCategories() {
      this.categories = [];
      this.activeTab = "";
    },

    // 设置默认数据 - 空实现，以防其他地方调用
    setDefaultNewsData() {
      this.newsItems = [];
    },
  },
}
</script>

<style scoped>
.scenic-info {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 新闻公告区域样式 */
.news-section {
  padding: 20px;
  background-color: #ffffff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

/* 头部导航栏 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #eee;
  padding: 0 15px;
}

.tab-nav {
  display: flex;
  overflow-x: auto;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 8px;
  width: 100%;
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
  color: #0f9876;
  font-weight: bold;
}

.tab-item.active::after {
  content: "";
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #0f9876;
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