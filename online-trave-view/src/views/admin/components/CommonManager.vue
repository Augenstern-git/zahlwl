<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      class="search-form-area"
    >
      <slot name="searchForm"></slot>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="small"
          @click="handleQuery"
          >搜索</el-button
        >
  
      </el-form-item>
    </el-form>

    <!-- 操作按钮区域（自定义） -->
    <slot name="toolbar"></slot>

    <!-- 表格区域 -->
    <el-table
      v-loading="loading"
      :data="tableData"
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
      :empty-text="emptyText"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="序号" type="index" width="80" align="center" />
      <!-- 其他列插入 -->
      <slot name="tableColumns"></slot>

      <el-table-column
        label="操作"
        :width="operationColWidth"
        align="center"
        fixed="right"
      >
        <template slot-scope="scope">
          <el-button
            size="small"
            type="primary"
            icon="el-icon-edit"
            @click="$emit('update', scope.row)"
            >修改</el-button
          >
          <el-button
            size="small"
            type="danger"
            icon="el-icon-delete"
            @click="$emit('delete', scope.row)"
            >删除</el-button
          >
          <slot name="operationExtend" :row="scope.row"></slot>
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
        :page-sizes="[5,10,20,50]"
        :page-size="queryParams.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      />
    </div>

    <!-- 额外对话框插槽 -->
    <slot name="extraDialog"></slot>
  </div>
</template>

<script>
export default {
  name: "CommonManager",
  props: {
    // 表格数据
    tableData: {
      type: Array,
      default: () => [],
    },
    // 总条数
    total: {
      type: Number,
      default: 0,
    },
    // 加载状态
    loading: {
      type: Boolean,
      default: false,
    },
    // 查询参数
    queryParams: {
      type: Object,
      required: true,
    },
    // 是否显示搜索
    showSearch: {
      type: Boolean,
      default: true,
    },
    // 操作列宽度
    operationColWidth: {
      type: [String, Number],
      default: 240,
    },
    // 空数据提示文本
    emptyText: {
      type: String,
      default: "暂无数据",
    },
  },
  data() {
    return {
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
    };
  },
  methods: {
    // 搜索按钮操作
    handleQuery() {
      this.$emit("query");
    },

    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
      this.$emit("selection-change", selection);
    },
    // 每页条数改变
    handleSizeChange(val) {
      this.$emit("size-change", val);
    },
    // 当前页改变
    handleCurrentChange(val) {
      this.$emit("current-change", val);
    }
  },
};
</script>

<style scoped>
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100px;
  height: 100px;
  text-align: center;
}
.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}
.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}
.el-table {
  margin: 15px 0;
}
.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style> 