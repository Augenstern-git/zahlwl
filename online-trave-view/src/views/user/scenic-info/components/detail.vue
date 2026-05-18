<template>
  <div class="info-detail">
    <!-- 使用通用页面头部组件 -->
    <page-header title="景区资讯"></page-header>

    <div class="content-container">
      <!-- 文章内容区 -->
      <div class="article-container">
        <!-- 文章标题 -->
        <h1 class="article-title">{{ article.title }}</h1>

        <!-- 文章信息 -->
        <div class="article-meta">
          <span class="meta-item">
            <i class="el-icon-document"></i>
            文章来源: {{ article.source || "未知" }}
          </span>
          <span class="meta-item">
            <i class="el-icon-user"></i>
            作者: {{ article.author || "未知" }}
          </span>
          <span class="meta-item">
            <i class="el-icon-view"></i>
            阅读: {{ article.pageview || 0 }}
          </span>
          <span class="meta-item">
            <i class="el-icon-date"></i>
            发布时间: {{ article.date || "未知" }}
          </span>
        </div>

        <!-- 文章摘要 -->
        <div class="article-abstract">
          <p>{{ article.abstract }}</p>
        </div>

        <!-- 文章内容 -->
        <div class="article-content-wrapper">
          <div class="article-content" v-html="processedContent"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { queryInfoList, updatePageview } from "@/api/scenicInfo";
import PageHeader from "@/views/user/components/PageHeader.vue";
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: "InfoDetail",
  components: {
    PageHeader,
  },
  data() {
    return {
      article: {
        id: null,
        title: "",
        author: "",
        source: "",
        pageview: 0,
        date: "",
        cover: "",
        abstract: "",
        content: "",
      },
      // 默认图片URL
      defaultImage: DEFAULT_IMAGE_URL
    };
  },
  computed: {
    // 处理内容中的图片样式
    processedContent() {
      if (!this.article.content) return "";

      // 创建一个临时DOM元素来解析HTML
      const tempDiv = document.createElement("div");
      tempDiv.innerHTML = this.article.content;

      // 处理所有图片
      const images = tempDiv.querySelectorAll("img");
      images.forEach((img) => {
        img.classList.add("article-image");
        // 移除可能的内联样式
        img.removeAttribute("style");
        img.removeAttribute("width");
        img.removeAttribute("height");
        // 添加onerror属性，处理图片加载失败
        img.setAttribute("onerror", `this.src='${this.defaultImage}'`);
      });

      return tempDiv.innerHTML;
    },
  },
  created() {
    // 从路由参数获取文章ID
    const id = parseInt(this.$route.params.id);
    if (id) {
      this.fetchArticleDetail(id);
    } else {
      this.$message.error("文章ID不存在");
      this.goBack();
    }
  },
  methods: {
    // 获取文章详情
    fetchArticleDetail(id) {
      // 显示加载中
      const loading = this.$loading({
        lock: true,
        text: "加载中...",
        spinner: "el-icon-loading",
        background: "rgba(255, 255, 255, 0.7)",
      });

      // 调用API获取文章列表，然后从中找到对应ID的文章
      queryInfoList({
        current: 0,
        size: 100,
      })
        .then((res) => {
          if (res.code === 200 && res.data && res.data.length > 0) {
            // 查找对应ID的文章
            const articleData = res.data.find((item) => item.id === id);

            if (articleData) {
              // 更新浏览量
              updatePageview(id).catch((err) => {
                console.error("更新浏览量失败", err);
              });

              // 格式化数据
              this.article = {
                id: articleData.id,
                title: articleData.infoTitle,
                author: articleData.author,
                source: articleData.source,
                pageview: articleData.pageview + 1, // 立即显示+1的浏览量
                date: this.formatDate(articleData.createtime),
                cover: this.formatImageUrl(articleData.cover),
                abstract: articleData.infoAbstract,
                content: articleData.content,
              };

              // 设置页面标题
              document.title = `${this.article.title} - 景区资讯`;
            } else {
              this.$message.error("文章不存在");
              this.goBack();
            }
          } else {
            this.$message.error("获取文章详情失败");
            this.goBack();
          }
        })
        .catch((err) => {
          console.error("获取文章详情失败", err);
          this.$message.error("获取文章详情失败");
          this.goBack();
        })
        .finally(() => {
          // 关闭加载中
          loading.close();
        });
    },

    // 返回列表页
    goBack() {
      this.$router.push("/user/scenic-info");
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
        const baseUrl =
          process.env.VUE_APP_BASEURL || "http://localhost:8081";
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
  },
};
</script>

<style scoped>
.info-detail {
  width: 100%;
  background-color: #f5f5f5;
}

.content-container {
  min-height: 500px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.article-container {
  background-color: #fff;
  padding: 30px;
  border: 1px solid #e8e8e8;
  border-radius: 0;
}

.article-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 20px;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  margin-bottom: 20px;
  color: #666;
  font-size: 14px;
}

.meta-item {
  margin: 0 30px;
}

.meta-item i {
  margin-right: 5px;
}

.article-abstract {
  background-color: rgba(11, 139, 106, 0.1);
  padding: 20px 30px;
  border-radius: 0;
  margin-left: auto;
  margin-right: auto;
  max-width: 90%;
  color: #333;
  font-size: 14px;
  line-height: 1.6;
}

.article-cover {
  text-align: center;
  margin-bottom: 20px;
}

.article-cover img {
  max-width: 100%;
  height: auto;
}

.article-content-wrapper {
  padding: 40px 40px 20px;
  margin: 0 auto;
  max-width: 90%;
  background-color: #fff;
}

.article-content {
  color: #333;
  font-size: 16px;
  line-height: 1.8;
}

/* 处理文章内容中的图片 */
:deep(.article-image) {
  width: 100% !important;
  height: auto !important;
  display: block;
  margin: 15px auto;
  max-width: 100%;
}

.article-content p {
  margin-bottom: 15px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .article-container {
    padding: 15px;
  }

  .article-title {
    font-size: 20px;
  }

  .article-meta {
    flex-direction: column;
    align-items: center;
  }

  .meta-item {
    margin: 5px 0;
  }

  .article-content-wrapper {
    padding: 30px 15px 15px;
    max-width: 100%;
  }

  .article-abstract {
    max-width: 100%;
    padding: 15px 20px;
  }
}
</style> 