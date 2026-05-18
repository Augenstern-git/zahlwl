<template>
  <div class="my-strategy">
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
      
      <div class="my-content">
        <h2 class="page-title">我发布的攻略</h2>
        <p class="page-description">查看和管理您发布的所有旅游攻略</p>
        
        <!-- 搜索和过滤区域 -->
        <div class="filter-container">
          <el-input
            placeholder="搜索攻略标题"
            v-model="queryParams.title"
            clearable
            @keyup.enter.native="getList"
            class="filter-input"
          >
            <el-button slot="append" icon="el-icon-search" @click="getList"></el-button>
          </el-input>
          
          <el-select 
            v-model="queryParams.auditStatus" 
            placeholder="审核状态" 
            clearable 
            @change="getList"
            class="filter-select"
          >
            <el-option label="全部" :value="null"></el-option>
            <el-option label="待审核" :value="0"></el-option>
            <el-option label="审核通过" :value="1"></el-option>
            <el-option label="审核不通过" :value="2"></el-option>
          </el-select>
        </div>
        
        <!-- 攻略列表 -->
        <div v-loading="loading" class="strategy-cards">
          <el-empty v-if="strategyList.length === 0" description="暂无攻略数据"></el-empty>
          
          <el-card 
            v-for="item in strategyList" 
            :key="item.id" 
            class="strategy-card"
            shadow="hover"
          >
            <div class="card-header">
              <div class="card-title">{{ item.title }}</div>
              <div class="card-status">
                <el-tag :type="getStatusType(item.auditStatus)">
                  {{ getStatusText(item.auditStatus) }}
                </el-tag>
              </div>
            </div>
            
            <div class="card-content">
              <div class="card-image">
                <el-image 
                  :src="formatImageUrl(item.cover)" 
                  fit="cover"
                  @error="handleImageError"
                >
                  <div slot="error" class="image-error">
                    <i class="el-icon-picture-outline"></i>
                  </div>
                </el-image>
              </div>
              
              <div class="card-info">
                <div class="info-item scenic-name">
                  <i class="el-icon-location"></i>
                  <span>{{ item.scenicName }}</span>
                </div>
                <div class="info-item publish-time">
                  <i class="el-icon-time"></i>
                  <span>{{ formatDate(item.createTime) }}</span>
                </div>
                <div v-if="item.auditStatus === 2" class="info-item audit-reason">
                  <i class="el-icon-warning-outline"></i>
                  <span>{{ item.auditReason || '无审核原因' }}</span>
                </div>
              </div>
            </div>
            
            <div class="card-actions">
              <el-button type="text" @click="goToDetail(item.id)">查看详情</el-button>
              <el-button 
                type="text" 
                @click="handleEdit(item)"
                :disabled="item.auditStatus === 0"
                v-tooltip="{content: '编辑后需要重新审核', placement: 'top'}"
              >编辑</el-button>
              <el-button type="text" @click="handleDelete(item)" class="danger-text">删除</el-button>
            </div>
          </el-card>
        </div>
        
        <!-- 分页 -->
        <div class="pagination-container" v-if="!isMobile">
          <el-pagination
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            :current-page="queryParams.pageNum"
            :page-sizes="[5, 10, 20, 30]"
            :page-size="queryParams.pageSize"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total">
          </el-pagination>
        </div>
      </div>
    </div>
    
    <!-- 编辑对话框 -->
    <el-dialog
      title="编辑攻略"
      :visible.sync="editDialogVisible"
      width="800px"
      :fullscreen="isMobile"
      :before-close="cancelEdit"
    >
      <div class="edit-tip">
        <el-alert
          title="提示：攻略编辑后将重新进入审核状态，审核通过后才会显示在攻略专区"
          type="warning"
          :closable="false"
          show-icon>
        </el-alert>
      </div>
      <el-form ref="editForm" :model="editForm" :rules="rules" label-width="100px">
        <el-form-item label="景区名称">
          <el-input v-model="editForm.scenicName" disabled></el-input>
        </el-form-item>
        
        <el-form-item label="攻略标题" prop="title">
          <el-input 
            v-model="editForm.title" 
            placeholder="请输入攻略标题（30字以内）" 
            maxlength="30" 
            show-word-limit
          ></el-input>
        </el-form-item>
        
        <el-form-item label="封面图片" prop="cover">
          <el-upload
            class="cover-uploader"
            :action="'#'"
            :http-request="handleCoverUpload"
            :show-file-list="false"
            :before-upload="beforeUpload"
          >
            <img v-if="editForm.cover" :src="formatImageUrl(editForm.cover)" class="cover-image" @error="handleImageError">
            <div v-else class="upload-placeholder">
              <i class="el-icon-plus"></i>
              <div class="upload-text">上传封面图片</div>
            </div>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="攻略内容" prop="content">
          <div class="editor-container">
            <div id="editStrategyEditor"></div>
          </div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancelEdit">取 消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEdit">提 交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { queryUserStrategy, queryStrategy, updateStrategy, batchDeleteStrategy } from '@/api/scenicStrategy';
import { uploadImage, getFullFileUrl } from '@/api/file';
import { initEditor } from '@/utils/editor';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';
// 引入Element UI的tooltip指令
import { Tooltip } from 'element-ui';

export default {
  name: 'MyStrategy',
  components: {
    PageHeader
  },
  // 注册tooltip指令
  directives: {
    tooltip: Tooltip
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
        pageSize: 5,
        title: '',
        auditStatus: null
      },
      // 编辑对话框显示状态
      editDialogVisible: false,
      // 当前编辑的攻略
      currentStrategy: null,
      // 编辑表单
      editForm: {
        id: null,
        scenicId: null,
        scenicName: '',
        title: '',
        cover: '',
        content: ''
      },
      // 表单验证规则
      rules: {
        title: [
          { required: true, message: '请输入攻略标题', trigger: 'blur' },
          { min: 2, max: 30, message: '标题长度在 2 到 30 个字符', trigger: 'blur' }
        ],
        cover: [
          { required: true, message: '请上传封面图片', trigger: 'change' }
        ],
        content: [
          { required: true, message: '请输入攻略内容', trigger: 'blur' }
        ]
      },
      // 编辑器实例
      editorInstance: null,
      // 提交状态
      submitting: false,
      // 是否为移动设备
      isMobile: false,
      // 默认图片
      defaultImage: DEFAULT_IMAGE_URL
    }
  },
  created() {
    this.getList();
    window.addEventListener('resize', this.checkDevice);
  },
  beforeDestroy() {
    this.destroyEditor();
    window.removeEventListener('resize', this.checkDevice);
  },
  methods: {
    // 获取攻略列表
    getList() {
      this.loading = true;
      queryUserStrategy(this.queryParams)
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
    
    // 获取状态类型
    getStatusType(status) {
      switch (status) {
        case 0: return 'warning';
        case 1: return 'success';
        case 2: return 'danger';
        default: return 'info';
      }
    },
    
    // 获取状态文本
    getStatusText(status) {
      switch (status) {
        case 0: return '待审核';
        case 1: return '审核通过';
        case 2: return '审核不通过';
        default: return '未知状态';
      }
    },
    
    // 跳转到攻略详情页
    goToDetail(id) {
      this.$router.push(`/user/scenic-strategy/detail/${id}`);
    },
    
    // 编辑攻略
    handleEdit(item) {
      if (item.auditStatus === 0) {
        this.$message.warning('待审核的攻略不能编辑');
        return;
      }
      
      this.loading = true;
      queryStrategy({ id: item.id })
        .then(response => {
          if (response.data && response.data.length > 0) {
            const strategy = response.data[0];
            this.editForm = {
              id: strategy.id,
              scenicId: strategy.scenicId,
              scenicName: strategy.scenicName,
              title: strategy.title,
              cover: strategy.cover,
              content: strategy.content
            };
            
            this.editDialogVisible = true;
            this.$nextTick(() => {
              this.initEditor();
            });
          } else {
            this.$message.error('获取攻略详情失败');
          }
        })
        .catch(error => {
          this.$message.error('获取攻略详情失败');
          console.error(error);
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 初始化编辑器
    initEditor() {
      this.destroyEditor();
      
      const { editor, destroy } = initEditor('#editStrategyEditor', {
        height: 400,
        placeholder: '请输入攻略内容...',
        initialContent: this.editForm.content,
        onChange: (html) => {
          this.editForm.content = html;
        }
      });
      
      this.editorInstance = { editor, destroy };
    },
    
    // 销毁编辑器
    destroyEditor() {
      if (this.editorInstance) {
        this.editorInstance.destroy();
        this.editorInstance = null;
      }
    },
    
    // 上传封面图片前验证
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt10M = file.size / 1024 / 1024 < 10;

      if (!isImage) {
        this.$message.error('只能上传图片文件!');
        return false;
      }
      if (!isLt10M) {
        this.$message.error('图片大小不能超过 10MB!');
        return false;
      }
      return true;
    },
    
    // 处理封面上传
    async handleCoverUpload({ file }) {
      try {
        const response = await uploadImage(file);
        console.log('编辑攻略封面上传响应:', response);
        
        if (response && response.code === 200 && response.data) {
          // 直接使用返回的完整URL
          this.editForm.cover = response.data;
          console.log('设置编辑封面URL:', this.editForm.cover);
          this.$message.success('封面图片上传成功');
        } else {
          this.$message.error(response.msg || '封面图片上传失败');
        }
      } catch (error) {
        console.error('封面图片上传失败:', error);
        this.$message.error('封面图片上传失败');
      }
    },
    
    // 提交编辑
    submitEdit() {
      this.$refs.editForm.validate(valid => {
        if (valid) {
          if (!this.editForm.content || this.editForm.content === '<p><br></p>') {
            this.$message.warning('请输入攻略内容');
            return;
          }
          
          this.submitting = true;
          
          const data = {
            id: this.editForm.id,
            scenicId: this.editForm.scenicId,
            title: this.editForm.title,
            cover: this.editForm.cover,
            content: this.editForm.content,
            auditStatus: 0 // 修改后重新进入审核状态
          };
          
          console.log('提交编辑攻略数据:', JSON.stringify(data));
          
          updateStrategy(data)
            .then(response => {
              console.log('更新攻略响应:', response);
              this.$message.success('攻略更新成功，等待审核');
              this.editDialogVisible = false;
              this.destroyEditor();
              this.getList();
            })
            .catch(error => {
              console.error('更新攻略失败:', error);
              this.$message.error(error.message || '更新失败，请稍后重试');
            })
            .finally(() => {
              this.submitting = false;
            });
        }
      });
    },
    
    // 取消编辑
    cancelEdit() {
      this.editDialogVisible = false;
      this.destroyEditor();
    },
    
    // 删除攻略
    handleDelete(item) {
      this.$confirm('确定要删除该攻略吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteStrategy([item.id])
          .then(response => {
            this.$message.success('删除成功');
            this.getList();
          })
          .catch(error => {
            this.$message.error(error.message || '删除失败，请稍后重试');
          });
      }).catch(() => {});
    },
    
    // 检查设备类型
    checkDevice() {
      this.isMobile = window.innerWidth <= 768;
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
.my-strategy {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 标签导航样式 - 与景区概况页面保持一致 */
.tab-navigation {
  display: flex;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 30px;
  position: relative; /* 添加相对定位 */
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
  position: relative; /* 添加相对定位 */
  bottom: -1px; /* 确保下划线与导航栏下边框对齐 */
}

.tab-item:hover {
  color: #0f9876;
}

.tab-item.active {
  color: #0f9876;
  border-bottom-color: #0f9876;
}

.my-content {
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
  font-size: 16px;
  color: #666;
  margin-bottom: 30px;
  text-align: center;
}

.filter-container {
  display: flex;
  margin-bottom: 20px;
  gap: 15px;
}

.filter-input {
  flex: 1;
}

.filter-select {
  width: 150px;
}

.strategy-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.strategy-card {
  width: auto;
  height: 100%;
  transition: transform 0.3s;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.strategy-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #ebeef5;
  padding: 15px;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 70%;
}

.card-content {
  display: flex;
  flex-direction: column;
  padding: 15px;
}

.card-image {
  width: 100%;
  height: 180px;
  margin-right: 0;
  margin-bottom: 15px;
  border-radius: 4px;
  overflow: hidden;
}

.card-image .el-image {
  width: 100%;
  height: 100%;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-color: #f5f7fa;
  color: #909399;
  font-size: 30px;
}

.card-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.info-item {
  margin-bottom: 5px;
  font-size: 14px;
}

.info-item i {
  margin-right: 5px;
}

.info-item.scenic-name {
  color: #606266;
}

.info-item.publish-time {
  color: #909399;
}

.info-item.audit-reason {
  color: #f56c6c;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  padding: 15px;
  border-top: 1px solid #ebeef5;
  margin-top: auto;
}

.danger-text {
  color: #f56c6c;
}

.danger-text:hover {
  color: #ff7c7c;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 详情样式 */
.strategy-detail {
  padding: 10px;
}

.detail-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 20px;
}

.detail-meta {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.meta-item {
  margin: 0 15px;
  color: #606266;
  font-size: 14px;
}

.meta-item i {
  margin-right: 5px;
}

.detail-cover {
  text-align: center;
  margin-bottom: 20px;
}

.detail-cover .el-image {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
}

.detail-content {
  line-height: 1.8;
}

.audit-reason-box {
  margin-top: 20px;
  padding: 15px;
  background-color: #fef0f0;
  border-radius: 4px;
  color: #f56c6c;
}

.reason-title {
  font-weight: bold;
  margin-bottom: 10px;
}

/* 编辑表单样式 */
.cover-uploader {
  display: flex;
  justify-content: center;
}

.cover-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.cover-uploader .el-upload:hover {
  border-color: #409EFF;
}

.upload-placeholder {
  width: 300px;
  height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
}

.upload-placeholder i {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 10px;
}

.upload-text {
  color: #8c939d;
  font-size: 14px;
}

.cover-image {
  width: 300px;
  height: 200px;
  display: block;
  object-fit: cover;
}

.editor-container {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  min-height: 400px;
}

.edit-tip {
  margin-bottom: 20px;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .strategy-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .tab-navigation {
    overflow-x: auto;
    white-space: nowrap;
    padding-bottom: 0; /* 移除底部内边距 */
  }
  
  .tab-item {
    padding: 10px 15px;
    font-size: 14px;
    bottom: -1px; /* 确保下划线与导航栏下边框对齐 */
  }
  
  .my-content {
    padding: 20px;
  }
  
  .page-title {
    font-size: 20px;
  }
  
  .page-description {
    font-size: 14px;
  }
  
  .filter-container {
    flex-direction: column;
  }
  
  .filter-select {
    width: 100%;
  }
  
  .strategy-cards {
    grid-template-columns: 1fr;
  }
  
  .cover-image, .upload-placeholder {
    width: 100%;
    max-width: 300px;
  }
}
</style> 