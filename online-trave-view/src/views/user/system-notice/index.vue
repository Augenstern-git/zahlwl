<template>
  <div class="system-notice">
    <!-- 使用通用页面头部组件 -->
    <page-header title="系统公告"></page-header>

    <div class="content-container">
      <!-- 时间线公告列表 -->
      <div class="notice-timeline" v-loading="loading">
        <div class="block">
          <el-timeline v-if="noticeList.length > 0">
            <el-timeline-item
              v-for="notice in noticeList"
              :key="notice.id"
              :timestamp="notice.date"
              placement="top"
              :color="'#0f9876'"
            >
              <el-card class="notice-card">
                <h3 class="notice-title">{{ notice.title }}</h3>
                <div class="notice-content" v-html="notice.content"></div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          
          <!-- 分页组件 -->
          <div class="pagination-container">
            <el-pagination
              background
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[5, 10, 20, 50]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="total"
              class="desktop-pagination">
            </el-pagination>
            <!-- 移动端简化分页 -->
            <el-pagination
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-size="pageSize"
              layout="prev, pager, next"
              :total="total"
              :pager-count="5"
              class="mobile-pagination">
            </el-pagination>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty
        v-if="noticeList.length === 0 && !loading"
        description="暂无系统公告"
      ></el-empty>
    </div>
  </div>
</template>

<script>
import { queryAnnouncementList } from "@/api/announcement";
import PageHeader from "@/views/user/components/PageHeader.vue";

export default {
  name: "SystemNotice",
  components: {
    PageHeader,
  },
  data() {
    return {
      loading: false,
      noticeList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
    };
  },
  created() {
    this.fetchNoticeList();
  },
  methods: {
    // 获取公告列表
    fetchNoticeList() {
      this.loading = true;

      queryAnnouncementList({
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        orderByColumn: "createTime",
        isAsc: "desc",
      })
        .then((response) => {
          if (response && response.code === 200) {
            // 格式化公告数据
            this.noticeList = response.data.map((item) => ({
              id: item.id,
              title: item.title,
              content: item.content,
              date: this.formatDate(item.createTime),
            }));
            this.total = response.total;
          } else {
            // 失败时清空数据
            this.noticeList = [];
            this.total = 0;
            this.$message.warning("获取公告列表失败");
          }
        })
        .catch((error) => {
          console.error("获取公告列表出错:", error);
          this.$message.error("获取公告列表出错");
          this.noticeList = [];
          this.total = 0;
        })
        .finally(() => {
          this.loading = false;
        });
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

    // 每页条数变化
    handleSizeChange(size) {
      this.pageSize = size;
      this.currentPage = 1;
      this.fetchNoticeList();
    },

    // 页码变化
    handleCurrentChange(page) {
      this.currentPage = page;
      this.fetchNoticeList();
    },
  },
};
</script>

<style scoped>
.system-notice {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

.notice-timeline {
  margin-top: 20px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.notice-card {
  margin-bottom: 0;
  transition: transform 0.3s;
}

.notice-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.notice-title {
  font-size: 18px;
  margin: 0 0 15px 0;
  color: #333;
  font-weight: bold;
}

.notice-content {
  line-height: 1.6;
  color: #666;
  font-size: 14px;
  white-space: pre-wrap;
}

.pagination-container {
  text-align: center;
  margin-top: 30px;
  margin-bottom: 30px;
}

/* 移动端和桌面端分页组件的显示控制 */
.desktop-pagination {
  display: block;
}

.mobile-pagination {
  display: none;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .content-container {
    padding: 20px 15px 30px;
  }

  .notice-timeline {
    padding: 15px;
  }

  .notice-title {
    font-size: 16px;
    margin-bottom: 10px;
  }

  .notice-content {
    font-size: 13px;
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
  .content-container {
    padding: 15px 10px 20px;
  }

  .notice-timeline {
    padding: 10px;
  }

  .notice-title {
    font-size: 15px;
  }

  /* 在小屏幕设备上隐藏分页组件 */
  .pagination-container {
    display: none;
  }
}
</style> 