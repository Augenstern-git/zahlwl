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
        <el-form-item label="分类名称">
          <el-input v-model="queryParams.name" placeholder="请输入分类名称" clearable @keyup.enter.native="handleQuery" />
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
              :disabled="!ids.length"
              @click="handleBatchDelete"
              >批量删除</el-button
            >
          </el-col>
        </el-row>
      </template>

      <!-- 表格列 -->
      <template #tableColumns>
        <el-table-column label="分类名称" align="center" prop="name" />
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
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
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
import { queryCategories, saveCategory, updateCategory, batchDeleteCategories } from "@/api/scenicCategory";
import CommonManager from '@/views/admin/components/CommonManager.vue';

export default {
  name: "Category",
  components: {
    CommonManager
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 总条数
      total: 0,
      // 景区分类表格数据
      categoryList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        name: null
      },
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '',
      submitLoading: false,
      // 表单参数
      form: {
        id: null,
        name: ''
      },
      // 表单校验
      rules: {
        name: [
          { required: true, message: "分类名称不能为空", trigger: "blur" },
          { min: 2, max: 50, message: "分类名称长度必须在2到50个字符之间", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询景区分类列表 */
    getList() {
      this.loading = true;
      const params = {
        ...this.queryParams,
        current: this.queryParams.pageNum,
        size: this.queryParams.pageSize
      };
      queryCategories(params).then(response => {
        this.categoryList = response.data;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 5,
        name: null
      };
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.dialogTitle = '添加景区分类';
      // 重置表单
      this.form = {
        id: null,
        name: ''
      };
      this.dialogVisible = true;
      
      // 确保在下一个DOM更新周期重置表单验证状态
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.dialogTitle = '修改景区分类';
      // 设置表单数据
      this.form = {
        id: row.id,
        name: row.name || ''
      };
      this.dialogVisible = true;
      
      // 确保在下一个DOM更新周期重置表单验证状态
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },
    // 对话框关闭处理
    handleDialogClose() {
      // 重置表单
      this.form = {
        id: null,
        name: ''
      };
      
      // 重置表单验证
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.resetFields();
        }
      });
    },
    /** 提交按钮 */
    async submitForm() {
      try {
        // 表单验证
        if (this.$refs.formRef) {
          await this.$refs.formRef.validate();
        }
        
        this.submitLoading = true;
        const api = this.form.id ? updateCategory : saveCategory;
        const res = await api(this.form);
        
        if (res.code === 200) {
          this.$message.success(this.form.id ? "修改成功" : "新增成功");
          this.dialogVisible = false;
          this.getList();
        } else {
          this.$message.error(res.msg || (this.form.id ? "修改失败" : "新增失败"));
        }
      } catch (error) {
        console.error(this.form.id ? '修改景区分类失败:' : '新增景区分类失败:', error);
        this.$message.error(this.form.id ? '修改失败' : '新增失败');
      } finally {
        this.submitLoading = false;
      }
    },
    /** 删除按钮操作 */
    async handleDelete(row) {
      try {
        const categoryId = row.id;
        await this.$confirm('是否确认删除该景区分类？', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        // 使用批量删除接口，传递id数组
        const res = await batchDeleteCategories([categoryId]);
        if (res.code === 200) {
          this.$message.success("删除成功");
          this.getList();
        } else {
          this.$message.error(res.msg || "删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除景区分类失败:', error);
          this.$message.error('删除失败');
        }
      }
    },
    /** 批量删除按钮操作 */
    async handleBatchDelete() {
      if (!this.ids.length) {
        this.$message.warning('请选择要删除的景区分类');
        return;
      }
      
      try {
        await this.$confirm(`确认删除选中的 ${this.ids.length} 条景区分类吗？`, "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        const res = await batchDeleteCategories(this.ids);
        if (res.code === 200) {
          this.$message.success("批量删除成功");
          this.getList();
        } else {
          this.$message.error(res.msg || "批量删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除景区分类失败:', error);
          this.$message.error('批量删除失败');
        }
      }
    },
    // 每页条数改变
    handleSizeChange(val) {
      this.queryParams.pageSize = val;
      this.getList();
    },
    // 当前页改变
    handleCurrentChange(val) {
      this.queryParams.pageNum = val;
      this.getList();
    }
  }
};
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
</style> 