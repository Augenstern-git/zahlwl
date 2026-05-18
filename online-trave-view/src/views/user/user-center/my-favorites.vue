<template>
  <div class="my-favorites">
    <!-- 恢复页面头部标题 -->
    <page-header title="我的收藏"></page-header>
    
    <div class="content-container">
      <div class="favorites-content">
        <!-- 收藏列表 -->
        <div class="favorites-tabs">
          <!-- 景点收藏列表 -->
          <div v-if="scenicList.length > 0" class="scenic-list">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in scenicList" :key="item.id" class="card-col">
                <el-card class="scenic-card" shadow="hover" @click.native="goToScenicDetail(item.scenicAreaId)">
                  <div class="card-cover">
                    <el-image 
                      :src="formatImageUrl(item.cover)" 
                      fit="cover"
                      @error="handleImageError"
                    >
                      <div slot="error" class="image-slot">
                        <i class="el-icon-picture-outline"></i>
                      </div>
                    </el-image>
                  </div>
                  <div class="card-content">
                    <h3 class="card-title" :title="item.name">{{ item.name }}</h3>
                    <div class="card-info">
                      <span class="scenic-level">{{ item.level }}</span>
                      <span class="collect-time">{{ formatDate(item.collectTime) }}</span>
                    </div>
                    <div class="card-actions">
                      <el-button size="mini" type="primary" icon="el-icon-view" @click.stop="goToScenicDetail(item.scenicAreaId)">查看详情</el-button>
                      <el-button size="mini" type="danger" icon="el-icon-delete" @click.stop="cancelCollect(item)">取消收藏</el-button>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            
            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                @size-change="handleScenicSizeChange"
                @current-change="handleScenicCurrentChange"
                :current-page="scenicQueryParams.pageNum"
                :page-sizes="[8, 16, 24, 32]"
                :page-size="scenicQueryParams.pageSize"
                layout="total, sizes, prev, pager, next, jumper"
                :total="scenicTotal"
                class="desktop-pagination">
              </el-pagination>
              <!-- 移动端简化分页 -->
              <el-pagination
                @current-change="handleScenicCurrentChange"
                :current-page="scenicQueryParams.pageNum"
                :page-size="scenicQueryParams.pageSize"
                layout="prev, pager, next"
                :total="scenicTotal"
                :pager-count="5"
                class="mobile-pagination">
              </el-pagination>
            </div>
          </div>
          
          <!-- 无数据提示 -->
          <div v-else class="empty-data">
            <el-empty description="暂无收藏的景点">
              <el-button type="primary" @click="goToScenicList">去浏览景点</el-button>
            </el-empty>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 景点详情对话框 -->
    <el-dialog
      title="景点详情"
      :visible.sync="scenicDetailVisible"
      width="70%">
      <div v-if="currentScenic" class="scenic-detail">
        <h2 class="detail-title">{{ currentScenic.name }}</h2>
        <div class="detail-info">
          <span class="detail-level">等级：{{ currentScenic.level }}</span>
          <span class="detail-address">地址：{{ currentScenic.address }}</span>
        </div>
        <div class="detail-cover">
          <el-image 
            :src="formatImageUrl(currentScenic.cover)" 
            fit="cover"
            @error="handleImageError"
          ></el-image>
        </div>
        <div class="detail-content">{{ currentScenic.description }}</div>
      </div>
    </el-dialog>
    

  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { getUserFavorites, cancelFavorite } from '@/api/userFavorite';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: 'MyFavorites',
  components: {
    PageHeader
  },
  data() {
    return {
      // 景点收藏查询参数
      scenicQueryParams: {
        pageNum: 1,
        pageSize: 8
      },
      // 景点收藏列表
      scenicList: [],
      // 景点总数
      scenicTotal: 0,
      
      // 默认头像
      defaultAvatar: DEFAULT_IMAGE_URL,
      
      // 景点详情对话框
      scenicDetailVisible: false,
      // 当前景点
      currentScenic: null,
      

    }
  },
  created() {
    // 获取收藏数据
    this.getScenicList();
  },
  methods: {
    // 获取收藏景点列表
    getScenicList() {
      const params = {
        pageNum: this.scenicQueryParams.pageNum,
        pageSize: this.scenicQueryParams.pageSize
      };
      
      getUserFavorites(params)
        .then(res => {
          if (res.code === 200) {
            this.scenicList = res.data || [];
            this.scenicTotal = res.total || 0;
          } else {
            this.$message.error(res.msg || '获取收藏景区失败');
            this.scenicList = [];
            this.scenicTotal = 0;
          }
        })
        .catch(err => {
          console.error('获取收藏景区失败:', err);
          this.scenicList = [];
          this.scenicTotal = 0;
        });
    },
    

    
    // 景点分页大小变化
    handleScenicSizeChange(val) {
      this.scenicQueryParams.pageSize = val;
      this.getScenicList();
    },
    
    // 景点页码变化
    handleScenicCurrentChange(val) {
      this.scenicQueryParams.pageNum = val;
      this.getScenicList();
    },
    

    
    // 格式化日期
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    },
    
    // 格式化图片URL
    formatImageUrl(url) {
      if (!url) {
        // 如果没有图片URL，返回默认图片
        return this.defaultAvatar;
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
      e.target.src = this.defaultAvatar;
    },
    
    // 跳转到景点详情页
    goToScenicDetail(id) {
      this.$router.push(`/user/scenic-guide/detail/${id}`);
    },
    

    
    // 取消收藏
    cancelCollect(item) {
      this.$confirm('确定取消收藏该景点吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const params = {
          scenicAreaId: item.scenicAreaId
        };
        
        cancelFavorite(params)
          .then(res => {
            if (res.code === 200) {
              this.scenicList = this.scenicList.filter(scenic => scenic.id !== item.id);
              this.scenicTotal--;
              this.$message.success('取消收藏成功');
            } else {
              this.$message.error(res.msg || '取消收藏失败');
            }
          })
          .catch(err => {
            console.error('取消收藏失败:', err);
          });
      }).catch(() => {
        // 取消操作
      });
    },
    
    // 跳转到景点列表
    goToScenicList() {
      this.$router.push('/user/scenic-guide');
    },
    

  }
}
</script>

<style scoped>
.my-favorites {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

.favorites-content {
  margin-top: 20px;
}

.favorites-tabs {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.card-col {
  margin-bottom: 20px;
}

.scenic-card,
.strategy-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: all 0.3s;
}

.scenic-card:hover,
.strategy-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.card-cover {
  height: 160px;
  overflow: hidden;
}

.card-cover .el-image {
  width: 100%;
  height: 100%;
}

.card-content {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.card-title {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
  margin-bottom: 10px;
}

.card-user {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.user-name {
  margin-left: 10px;
  font-size: 14px;
  color: #606266;
}

.card-actions {
  margin-top: auto;
  display: flex;
  justify-content: space-between;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 移动端和桌面端分页组件的显示控制 */
.desktop-pagination {
  display: block;
}

.mobile-pagination {
  display: none;
}

.empty-data {
  margin-top: 50px;
  text-align: center;
}

/* 详情对话框样式 */
.scenic-detail,
.strategy-detail {
  padding: 0 20px;
}

.detail-title {
  font-size: 22px;
  color: #333;
  margin-bottom: 15px;
  text-align: center;
}

.detail-info {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #909399;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.detail-cover {
  margin-bottom: 20px;
  text-align: center;
}

.detail-cover .el-image {
  max-width: 100%;
  max-height: 400px;
}

.detail-content {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  white-space: pre-wrap;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .favorites-tabs {
    padding: 15px;
  }
  
  .card-actions {
    flex-direction: column;
  }
  
  .card-actions .el-button {
    margin-bottom: 10px;
    margin-left: 0;
  }
  
  .detail-info {
    flex-direction: column;
  }
  
  .detail-info span {
    margin-bottom: 5px;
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