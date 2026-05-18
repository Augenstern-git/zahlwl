<template>
  <div>
    <common-manager
      :table-data="categoryList"
      :total="total"
      :loading="loading"
      :query-params="queryParams"
      @query="handleQuery"
      @selection-change="handleSelectionChange"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      @update="handleUpdate"
      @delete="handleDelete"
    >
      <!-- 搜索表单 -->
      <template #searchForm>
        <el-form-item label="资讯分类">
          <el-input
            v-model="queryParams.name"
            placeholder="请输入资讯分类标题"
            clearable
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
      </template>

      <!-- 工具栏 -->
      <template #toolbar>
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
              :disabled="!selectedIds.length"
              @click="handleBatchDelete"
              >批量删除</el-button
            >
          </el-col>
        </el-row>
      </template>

      <!-- 表格列 -->
      <template #tableColumns>
        <el-table-column label="资讯分类标题" prop="name" min-width="120" align="center" />
      </template>
    </common-manager>

    <!-- 添加/修改对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      append-to-body
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="资讯分类" prop="name">
          <el-input v-model="form.name" placeholder="请输入资讯分类" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { queryCategories, addCategory, updateCategory, batchDeleteCategories } from '@/api/scenicInfoCategory'
import CommonManager from '@/views/admin/components/CommonManager.vue'

export default {
  name: 'ScenicCategory',
  components: {
    CommonManager
  },
  data() {
    return {
      // 遮罩层
      loading: false,
      // 选中数组
      selectedIds: [],
      // 总条数
      total: 0,
      // 资讯列表
      categoryList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        name: ''
      },
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '添加资讯分类',
      // 表单参数
      form: {
        id: undefined,
        name: ''
      },
      // 表单校验
      rules: {
        name: [
          { required: true, message: '资讯分类不能为空', trigger: 'blur' },
          { min: 2, max: 100, message: '资讯分类长度必须在2到100个字符之间', trigger: 'blur' }
        ]
      },
      // 提交按钮loading
      submitLoading: false
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 查询资讯列表
    async getList() {
      this.loading = true
      try {
        const res = await queryCategories(this.queryParams)
        if (res.code === 200) {
          this.categoryList = res.data
          this.total = res.total
        } else {
          this.$message.error(res.msg || '获取资讯分类列表失败')
        }
      } catch (error) {
        console.error('获取资讯分类列表失败:', error)
        this.$message.error('获取资讯分类列表失败')
      } finally {
        this.loading = false
      }
    },
    // 搜索按钮操作
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    // 重置按钮操作
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        name: ''
      }
      this.getList()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.selectedIds = selection.map(item => item.id)
    },
    // 新增按钮操作
    handleAdd() {
      this.dialogTitle = '添加资讯分类'
      // Reset the form for adding
      this.form = {
        id: undefined,
        name: ''
      }
      this.dialogVisible = true
      
      // 确保在下一个DOM更新周期重置表单验证状态
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate()
        }
      })
    },
    // 修改按钮操作
    handleUpdate(row) {
      this.dialogTitle = '修改资讯分类'
      // Populate the form with row data for editing
      this.form = {
        id: row.id,
        name: row.name
      }
      this.dialogVisible = true
      
      // 确保在下一个DOM更新周期重置表单验证状态
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate()
        }
      })
    },
    // 删除按钮操作（单个删除）
    async handleDelete(row) {
      try {
        // 由于后端接口不存在，移除检查关联资讯的代码
        await this.$confirm('确认删除该分类吗？删除后将无法恢复，请确认该分类下没有关联的资讯信息。', '提示', {
          type: 'warning'
        })
        
        // 直接调用API删除单个分类
        const res = await batchDeleteCategories([row.id])
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.getList()
        } else {
          this.$message.error(res.msg || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除分类失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    // 批量删除按钮操作
    async handleBatchDelete() {
      if (!this.selectedIds.length) {
        this.$message.warning('请选择要删除的分类')
        return
      }

      try {
        // 由于后端接口不存在，移除检查关联资讯的代码
        await this.$confirm(`确认删除选中的 ${this.selectedIds.length} 条分类吗？删除后将无法恢复，请确认选中的分类下没有关联的资讯信息。`, '提示', {
          type: 'warning'
        })
        
        // 直接调用API删除批量分类
        const res = await batchDeleteCategories(this.selectedIds)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.getList()
        } else {
          this.$message.error(res.msg || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除分类失败:', error)
          this.$message.error('批量删除失败')
        }
      }
    },
    // 对话框关闭
    handleDialogClose() {
      // 重置表单
      this.form = {
        id: undefined,
        name: ''
      }
      
      // 重置表单验证
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.resetFields()
        }
      })
    },
    // 提交表单
    async submitForm() {
      try {
        // 表单验证
        if (this.$refs.formRef) {
          await this.$refs.formRef.validate()
        }
        
        this.submitLoading = true
        const api = this.form.id ? updateCategory : addCategory
        const res = await api(this.form)
        
        if (res.code === 200) {
          this.$message.success(this.form.id ? '修改成功' : '添加成功')
          this.dialogVisible = false
          this.getList()
        } else {
          this.$message.error(res.msg || (this.form.id ? '修改失败' : '添加失败'))
        }
      } catch (error) {
        console.error(this.form.id ? '修改资讯分类失败:' : '添加资讯分类失败:', error)
        this.$message.error(this.form.id ? '修改失败' : '添加失败')
      } finally {
        this.submitLoading = false
      }
    },
    // 每页条数改变
    handleSizeChange(val) {
      this.queryParams.pageSize = val
      this.getList()
    },
    // 当前页改变
    handleCurrentChange(val) {
      this.queryParams.pageNum = val
      this.getList()
    }
  }
}
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
</style> 