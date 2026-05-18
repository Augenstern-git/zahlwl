<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" label-width="80px" class="search-form-area">
      <el-form-item label="评论内容" prop="content">
        <el-input
          v-model="queryParams.content"
          placeholder="请输入评论内容"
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

    <!-- 操作按钮区域 -->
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

    <!-- 表格区域 -->
    <el-table
      v-loading="loading"
      :data="evaluationList"
      @selection-change="handleSelectionChange"
      border
      stripe
      highlight-current-row
      :header-cell-style="{
        background: '#f5f7fa',
        color: '#606266',
        fontWeight: 'bold',
        textAlign: 'center',
      }"
      :cell-style="{ textAlign: 'center' }"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="内容" prop="content" min-width="120" align="center" />
      <el-table-column label="点赞" width="60" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.upvoteList ? scope.row.upvoteList.split(',').length : 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="contentType" label="评论类型" width="100" align="center">
        <template slot-scope="scope">
          {{ formatContentType(scope.row.contentType) }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="评论时间" width="180" align="center" />
      <el-table-column prop="replyCount" label="评论者" width="100" align="center">
        <template slot-scope="scope">
          {{ scope.row.userName }}
        </template>
      </el-table-column>
      <el-table-column prop="score" label="层级" width="80" align="center">
        <template slot-scope="scope">
          <div v-if="scope.row.scoreType === '子级'">
            <span style="color: #e6a23c;">• 子级</span>
          </div>
          <div v-else>
            <span style="color: #409eff;">• 父级</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template slot-scope="scope">
          <el-button
            size="small"
            type="danger"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页区域 -->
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
  </div>
</template>

<script>
import {
  queryEvaluations,
  batchDeleteEvaluations,
  deleteEvaluation
} from '@/api/evaluation'

export default {
  name: 'Evaluation',
  data() {
    return {
      // 遮罩层
      loading: false,
      // 选中数组
      ids: [],
      // 非多个禁用
      multiple: true,
      // 总条数
      total: 0,
      // 评价列表
      evaluationList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        content: undefined
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 格式化内容类型
    formatContentType(type) {
      const typeMap = {
        'article': '文章',
        'scenic': '景点',
        'strategy': '攻略'
      }
      return typeMap[type] || type
    },
    
    // 获取评价列表
    getList() {
      this.loading = true
      // 处理查询参数
      const params = {
        ...this.queryParams
      }
      
      queryEvaluations(params)
        .then(res => {
          // 处理响应数据，为每条记录添加评论类型显示和父子级标识
          const data = res.data || []
          this.evaluationList = data.map(item => {
            // 根据parentId判断是否为子评论
            const scoreType = item.parentId && item.parentId > 0 ? '子级' : '父级'
            return {
              ...item,
              scoreType,
              // 保留原有的点赞数据处理，但不再使用
              likesCount: item.likesCount || 0
            }
          })
          this.total = parseInt(res.total) || 0
        })
        .catch(err => {
          console.error('获取评价列表失败:', err)
          this.$message.error('获取评价列表失败，请稍后重试')
        })
        .finally(() => {
          this.loading = false
        })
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
    
    // 删除按钮操作
    handleDelete(row) {
      this.$confirm('确认删除该评价吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteEvaluation(row.id)
          .then(() => {
            this.$message.success('删除成功')
            this.getList()
          })
          .catch(err => {
            console.error('删除评价失败:', err)
            this.$message.error('删除评价失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 批量删除
    handleBatchDelete() {
      if (this.ids.length === 0) {
        this.$message.warning('请选择要删除的数据')
        return
      }
      
      this.$confirm(`确认删除选中的 ${this.ids.length} 条评价吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteEvaluations(this.ids)
          .then(() => {
            this.$message.success('批量删除成功')
            this.getList()
          })
          .catch(err => {
            console.error('批量删除评价失败:', err)
            this.$message.error('批量删除评价失败，请稍后重试')
          })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.toolbar-row {
  margin-bottom: 8px;
}
.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style> 