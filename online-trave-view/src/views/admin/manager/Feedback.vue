<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" class="search-form-area">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题关键词"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="small" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="small" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作工具栏 -->
    <el-row :gutter="10" class="toolbar-row">
      <el-col :span="24" style="text-align: left;">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="small"
          :disabled="multiple"
          @click="handleBatchDelete"
        >批量删除</el-button>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-table
      v-loading="loading"
      :data="feedbackList"
      @selection-change="handleSelectionChange"
      border
      stripe
      highlight-current-row
      :header-cell-style="{
        background: '#f5f7fa',
        color: '#606266',
        fontWeight: 'bold',
        textAlign: 'center'
      }"
      :cell-style="{ textAlign: 'center' }"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column prop="title" label="标题" min-width="180" align="center" show-overflow-tooltip />
      <el-table-column prop="content" label="内容预览" min-width="300" align="center" show-overflow-tooltip>
        <template slot-scope="scope">
          <div v-html="previewContent(scope.row.content)"></div>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
      <el-table-column label="操作" width="180" align="center" fixed="right">
        <template slot-scope="scope">
          <el-button
            size="small"
            type="primary"
            icon="el-icon-view"
            @click="handleView(scope.row)"
          >查看</el-button>
          <el-button
            size="small"
            type="danger"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div class="pagination-container">
      <el-pagination
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="queryParams.pageNum"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="queryParams.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      />
    </div>

    <!-- 查看详情对话框 -->
    <el-dialog
      title="查看意见反馈"
      :visible.sync="dialogVisible"
      width="70%"
      append-to-body
      :close-on-click-modal="false"
      :destroy-on-close="true"
      custom-class="feedback-detail-dialog"
    >
      <el-card shadow="never" class="feedback-detail-card">
        <div slot="header" class="feedback-header">
          <h3 class="feedback-title">{{ feedbackForm.title }}</h3>
          <el-tag size="small" type="info">{{ feedbackForm.createTime }}</el-tag>
        </div>
        <div class="feedback-content-container">
          <div v-html="feedbackForm.content" class="content-preview"></div>
        </div>
      </el-card>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">关 闭</el-button>
        <el-button type="primary" @click="handlePrint">打 印</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  queryFeedback,
  getFeedbackDetail,
  deleteFeedback,
  batchDeleteFeedback
} from '@/api/feedback'

export default {
  name: 'Feedback',
  data() {
    return {
      // 加载状态
      loading: false,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 总条数
      total: 0,
      // 意见反馈列表
      feedbackList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        title: undefined
      },
      // 对话框显示状态
      dialogVisible: false,
      // 表单数据
      feedbackForm: {
        id: undefined,
        title: '',
        content: '',
        createTime: ''
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 获取意见反馈列表
    getList() {
      this.loading = true
      
      // 处理查询参数
      const params = {
        ...this.queryParams
      }
      
      queryFeedback(params)
        .then(res => {
          this.feedbackList = res.data || []
          this.total = parseInt(res.total) || 0
        })
        .catch(err => {
          console.error('获取意见反馈列表失败:', err)
          this.$message.error('获取意见反馈列表失败，请稍后重试')
        })
        .finally(() => {
          this.loading = false
        })
    },
    
    // 内容预览，去除HTML标签，截取前100个字符
    previewContent(html) {
      if (!html) return ''
      const text = html.replace(/<[^>]+>/g, '')
      return text.length > 100 ? text.substring(0, 100) + '...' : text
    },
    
    // 搜索按钮操作
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    
    // 重置按钮操作
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.handleQuery()
    },
    
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = selection.length === 0
    },
    
    // 每页数量改变
    handleSizeChange(val) {
      this.queryParams.pageSize = val
      this.getList()
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.queryParams.pageNum = val
      this.getList()
    },
    
    // 查看按钮操作
    handleView(row) {
      this.dialogVisible = true
      this.loading = true
      
      getFeedbackDetail(row.id)
        .then(res => {
          this.feedbackForm = res.data || {}
        })
        .catch(err => {
          console.error('获取意见反馈详情失败:', err)
          this.$message.error('获取意见反馈详情失败，请稍后重试')
        })
        .finally(() => {
          this.loading = false
        })
    },
    
    // 删除按钮操作
    handleDelete(row) {
      this.$confirm('确认删除该意见反馈吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteFeedback(row.id)
          .then(() => {
            this.$message.success('删除成功')
            this.getList()
          })
          .catch(err => {
            console.error('删除意见反馈失败:', err)
            this.$message.error('删除意见反馈失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 批量删除
    handleBatchDelete() {
      if (this.ids.length === 0) {
        this.$message.warning('请选择要删除的数据')
        return
      }
      
      this.$confirm(`确认删除选中的 ${this.ids.length} 条意见反馈吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteFeedback(this.ids)
          .then(() => {
            this.$message.success('批量删除成功')
            this.getList()
          })
          .catch(err => {
            console.error('批量删除意见反馈失败:', err)
            this.$message.error('批量删除意见反馈失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 打印功能
    handlePrint() {
      this.$nextTick(() => {
        const printContent = document.querySelector('.feedback-content-container').innerHTML;
        const printWindow = window.open('', '_blank');
        printWindow.document.write(`
          <html>
            <head>
              <title>${this.feedbackForm.title}</title>
              <style>
                body { font-family: Arial, sans-serif; padding: 20px; }
                .print-title { font-size: 18px; font-weight: bold; margin-bottom: 10px; }
                .print-time { color: #666; margin-bottom: 20px; font-size: 14px; }
                .print-content { line-height: 1.6; }
              </style>
            </head>
            <body>
              <div class="print-title">${this.feedbackForm.title}</div>
              <div class="print-time">创建时间: ${this.feedbackForm.createTime}</div>
              <div class="print-content">${this.feedbackForm.content}</div>
            </body>
          </html>
        `);
        printWindow.document.close();
        printWindow.print();
      });
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.toolbar-row {
  margin-bottom: 15px;
}

.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}

/* 优化的样式 */
.feedback-detail-dialog .el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding: 15px 20px;
  background-color: #f5f7fa;
}

.feedback-detail-dialog .el-dialog__body {
  padding: 20px;
}

.feedback-detail-card {
  box-shadow: none !important;
  border: none !important;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feedback-title {
  margin: 0;
  font-size: 18px;
  color: #303133;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 80%;
}

.content-preview {
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  min-height: 200px;
  max-height: 500px;
  overflow-y: auto;
  background-color: #fafafa;
  line-height: 1.8;
  color: #303133;
  font-size: 14px;
}

.content-preview img {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 10px 0;
}

.content-preview p {
  margin: 10px 0;
}

.content-preview a {
  color: #409eff;
  text-decoration: none;
}

.content-preview table {
  border-collapse: collapse;
  width: 100%;
  margin: 15px 0;
}

.content-preview table, .content-preview th, .content-preview td {
  border: 1px solid #dcdfe6;
  padding: 8px;
}

.content-preview th {
  background-color: #f5f7fa;
}

.dialog-footer {
  text-align: right;
  margin-top: 20px;
}
</style> 