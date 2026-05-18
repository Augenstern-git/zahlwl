<template>
  <div class="scenic-container">
    <!-- 热门景点标题栏 -->
    <div class="section-header">
      <div class="banner-wrapper">
        <img src="@/assets/rmjd.png" alt="热门景点" class="banner-image" />
      </div>
      <div class="more-container">
        <router-link to="/user/scenic-guide" class="more-link"
          >更多 ></router-link
        >
      </div>
    </div>

    <!-- 景点列表展示 -->
    <div class="scenic-list">
      <el-row :gutter="20">
        <el-col
          v-for="item in scenicSpots"
          :key="item.id"
          :xs="24"
          :sm="24"
          :md="8"
        >
          <el-card
            class="scenic-card"
            shadow="hover"
            @click.native="goToDetail(item.id)"
          >
            <img
              :src="formatImageUrl(item.cover)"
              :alt="item.name"
              class="scenic-image"
              loading="lazy"
              @error="handleImageError($event)"
            />
            <div class="scenic-info">
              <h3>{{ item.name }}</h3>
              <p class="description">{{ getPlainText(item.description) }}</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
import { queryScenicAreas } from "@/api/scenicArea";
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: "ScenicGallery",
  data() {
    return {
      scenicSpots: [],
      defaultImage:
        DEFAULT_IMAGE_URL,
    };
  },
  created() {
    this.fetchHotScenicSpots();
  },
  methods: {
    fetchHotScenicSpots() {
      // 查询热门景点，筛选categoryId为1的数据
      const params = {
        pageNum: 1,
        pageSize: 3,
        categoryId: 1,
      };

      queryScenicAreas(params)
        .then((response) => {
          if (response.code === 200 && response.data) {
            // 过滤掉infoStatus为0的景点
            this.scenicSpots = (response.data || []).filter(
              (item) => item.infoStatus !== 0
            );
          } else {
            console.error("获取热门景点失败:", response.msg);
          }
        })
        .catch((error) => {
          console.error("获取热门景点出错:", error);
        });
    },
    // 从HTML描述中提取纯文本
    getPlainText(htmlString) {
      if (!htmlString) return "";
      // 创建一个临时元素来解析HTML
      const temp = document.createElement("div");
      temp.innerHTML = htmlString;
      // 获取第一段介绍文本
      const paragraphs = temp.querySelectorAll("p");
      if (paragraphs.length > 1) {
        // 跳过"介绍"标题，获取第二段文本
        return paragraphs[1].textContent;
      }
      // 如果没有找到合适的段落，返回原始文本的一部分
      return temp.textContent.substring(0, 100) + "...";
    },
    // 处理图片加载错误
    handleImageError(event) {
      event.target.src = this.defaultImage;
    },
    // 格式化图片URL
    formatImageUrl(url) {
      if (!url) {
        return this.defaultImage;
      }

      // 处理本地开发环境URL
      if (url.includes("localhost")) {
        // 获取环境变量中的API基础路径
        const baseUrl =
          process.env.VUE_APP_BASEURL || "http://localhost:8081";

        // 提取相对路径部分
        let formattedUrl = url;
        if (url.includes("/api/")) {
          const relativePath = url.split("/api/")[1];
          formattedUrl = `${baseUrl}/api/${relativePath}`;
        }

        return formattedUrl;
      }

      return url;
    },

    // 跳转到景区详情页
    goToDetail(id) {
      this.$router.push(`/user/scenic-guide/detail/${id}`);
    },
  },
};
</script>

<style scoped>
.scenic-container {
  padding: 20px 0;
  max-width: 1200px;
  margin: 0 auto;
}

.section-header {
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.banner-wrapper {
  text-align: center;
}

.banner-image {
  max-width: 80%;
  height: 120px;
  object-fit: cover;
  border-radius: 4px;
}

.more-container {
  position: absolute;
  right: 0;
  bottom: 0;
  padding: 2px 8px;
}

.more-link {
  color: #666;
  text-decoration: none;
  font-size: 14px;
}

.more-link:hover {
  color: #409eff;
}

.scenic-list {
  margin-top: 15px;
}

.el-row {
  display: flex;
  flex-wrap: wrap;
}

.el-col {
  display: flex;
  margin-bottom: 20px;
}

.scenic-card {
  width: 100%;
  transition: transform 0.3s;
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}

.el-card__body {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0 !important;
}

.scenic-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.scenic-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  flex-shrink: 0;
}

.scenic-info {
  padding: 15px;
  padding-bottom: 25px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.scenic-info h3 {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #333;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.description {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin: 0;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  flex: 1;
}

/* 移动端适配样式 */
@media screen and (max-width: 768px) {
  .banner-image {
    max-width: 95%;
    height: 80px;
  }

  .scenic-info h3 {
    font-size: 16px;
  }

  .description {
    font-size: 13px;
  }

  .scenic-image {
    height: 160px;
    width: 100%;
    object-fit: cover;
  }

  .section-header {
    padding-bottom: 5px;
    margin-bottom: 10px;
  }
}
</style> 