<template>
  <div>
    <common-manager
      :tableData="tableData"
      :total="total"
      :loading="loading"
      :queryParams="queryParams"
      :operationColWidth="180"
      @query="getList"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      @selection-change="handleSelectionChange"
      @update="handleUpdate"
      @delete="handleDelete"
    >
      <!-- 搜索表单 -->
      <template slot="searchForm">
        <el-form-item label="公告标题" prop="title">
          <el-input
            v-model="queryParams.title"
            placeholder="请输入公告标题"
            clearable
            size="small"
            @keyup.enter.native="getList"
          />
        </el-form-item>
      </template>

      <!-- 工具栏 -->
      <template slot="toolbar">
        <el-row :gutter="10" class="toolbar-row">
          <el-col :span="24" style="text-align: left;">
            <el-button
              type="success"
              icon="el-icon-plus"
              size="small"
              @click="handleAdd"
              >新增</el-button
            >
            <el-button
              type="danger"
              icon="el-icon-delete"
              size="small"
              :disabled="multiple"
              @click="handleBatchDelete"
              >批量删除</el-button
            >
          </el-col>
        </el-row>
      </template>

      <!-- 表格列 -->
      <template slot="tableColumns">
        <el-table-column
          prop="title"
          label="公告标题"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          prop="content"
          label="公告内容"
          align="center"
          show-overflow-tooltip
        />
        <el-table-column
          prop="createTime"
          label="创建时间"
          align="center"
          width="180"
        />
      </template>

      <!-- 额外对话框 -->
      <template slot="extraDialog">
        <!-- 添加/修改对话框 -->
        <el-dialog
          :title="dialogTitle"
          :visible.sync="dialogVisible"
          width="500px"
          @close="resetForm"
        >
          <el-form
            :model="form"
            :rules="rules"
            ref="form"
            label-width="80px"
          >
            <el-form-item label="标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入公告标题" />
            </el-form-item>
            <el-form-item label="内容" prop="content">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="6"
                placeholder="请输入公告内容"
              />
            </el-form-item>
          </el-form>
          <div slot="footer" class="dialog-footer">
            <el-button @click="dialogVisible = false">取 消</el-button>
            <el-button type="primary" @click="submitForm">确 定</el-button>
          </div>
        </el-dialog>
      </template>
    </common-manager>
  </div>
</template>

<script>
import CommonManager from '@/views/admin/components/CommonManager.vue'
import {
  queryAnnouncementList,
  addAnnouncement,
  updateAnnouncement,
  batchDeleteAnnouncement
} from '@/api/announcement'

export default {
  name: 'Announcement',
  components: {
    CommonManager
  },
  data() {
    return {
      // 遮罩层
      loading: false,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 总条数
      total: 0,
      // 表格数据
      tableData: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        title: undefined
      },
      // 表单参数
      form: {
        id: undefined,
        title: '',
        content: ''
      },
      // 表单校验
      rules: {
        title: [
          { required: true, message: '公告标题不能为空', trigger: 'blur' },
          { max: 100, message: '公告标题长度不能超过100个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '公告内容不能为空', trigger: 'blur' }
        ]
      },
      // 对话框标题
      dialogTitle: '',
      // 对话框显示
      dialogVisible: false,
      // 操作类型（0新增 1修改）
      operationType: 0
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 获取列表
    getList() {
      this.loading = true
      // 处理查询参数
      const params = {
        ...this.queryParams
      }
      
      queryAnnouncementList(params)
        .then(res => {
          this.tableData = res.data || []
          this.total = parseInt(res.total) || 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    
    // 表单重置
    resetForm() {
      this.form = {
        id: undefined,
        title: '',
        content: ''
      }
      if (this.$refs.form) {
        this.$refs.form.resetFields()
      }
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
    
    // 新增按钮操作
    handleAdd() {
      this.resetForm()
      this.dialogTitle = '添加公告'
      this.operationType = 0
      this.dialogVisible = true
    },
    
    // 修改按钮操作
    handleUpdate(row) {
      this.resetForm()
      this.dialogTitle = '修改公告'
      this.operationType = 1
      this.form = { ...row }
      this.dialogVisible = true
    },
    
    // 删除按钮操作
    handleDelete(row) {
      this.$confirm('确认删除该公告吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteAnnouncement([row.id]).then(() => {
          this.$message.success('删除成功')
          this.getList()
        })
      }).catch(() => {})
    },
    
    // 批量删除
    handleBatchDelete() {
      if (this.ids.length === 0) {
        this.$message.warning('请选择要删除的数据')
        return
      }
      
      this.$confirm(`确认删除选中的 ${this.ids.length} 条公告吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteAnnouncement(this.ids).then(() => {
          this.$message.success('批量删除成功')
          this.getList()
        })
      }).catch(() => {})
    },
    
    // 提交表单
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        
        const submitData = { ...this.form }
        
        if (this.operationType === 0) {
          // 新增
          addAnnouncement(submitData).then(() => {
            this.$message.success('新增成功')
            this.dialogVisible = false
            this.getList()
          })
        } else {
          // 修改
          updateAnnouncement(submitData).then(() => {
            this.$message.success('修改成功')
            this.dialogVisible = false
            this.getList()
          })
        }
      })
    }
  }
}
</script>

<style scoped>
.toolbar-row {
  margin-bottom: 8px;
}
</style> 