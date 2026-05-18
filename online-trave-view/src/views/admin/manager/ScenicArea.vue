<template>
  <div>
    <common-manager
      :table-data="scenicAreaList"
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
        <el-form-item label="景区名称">
          <el-input v-model="queryParams.name" placeholder="请输入景区名称" clearable @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select 
            v-model="queryParams.categoryId" 
            placeholder="请选择分类" 
            clearable
            @change="handleCategoryChange"
          >
            <el-option
              v-for="item in categoryOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select 
            v-model="queryParams.infoStatus" 
            placeholder="请选择状态" 
            clearable
            @change="handleQuery"
          >
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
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
        <el-table-column label="景区名称" align="center" prop="name" min-width="120" />
        <el-table-column prop="cover" label="封面图" width="110" align="center">
          <template slot-scope="scope">
            <div class="image-wrapper">
              <el-image
                class="rounded-image"
                style="width: 80px; height: 50px;"
                :src="formatImageUrl(scope.row.cover)"
                :preview-src-list="[formatImageUrl(scope.row.cover)]"
                fit="cover"
                v-img-error
                @error="handleImageError"
              ></el-image>
            </div>
          </template>
        </el-table-column>
         <el-table-column label="所属分类" align="center" prop="categoryName" min-width="100" />
        <el-table-column label="景区位置" align="center" prop="location" min-width="150" show-overflow-tooltip />
        <el-table-column label="类型" align="center" prop="type" min-width="100" />
        <el-table-column label="景区描述" align="center" min-width="120">
          <template slot-scope="scope">
            <el-button
              type="text"
              size="mini"
              @click="handlePreview(scope.row)"
            >预览内容</el-button>
          </template>
        </el-table-column>
        <el-table-column label="开放时间" align="center" prop="openTime" min-width="120" />
               <el-table-column label="状态" align="center" min-width="100">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.infoStatus"
              :active-value="1"
              :inactive-value="0"
              @change="handleUpdateStatus(scope.row)"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column label="联系电话" align="center" prop="contactPhone" min-width="120" />
      
        <el-table-column label="评分" align="center" prop="ratingScore" min-width="100">
          <template slot-scope="scope">
            {{ scope.row.ratingScore || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" min-width="160">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
      </template>
    </common-manager>

    <!-- 添加/修改对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="900px"
      append-to-body
      @close="cancel"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="景区名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入景区名称" />
        </el-form-item>
        <el-form-item label="景区类型" prop="type">
          <el-input v-model="form.type" placeholder="请输入景区类型" />
        </el-form-item>
        <el-form-item label="封面图" prop="cover">
          <el-upload
            class="avatar-uploader"
            :action="'#'"
            :http-request="handleImageUpload"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
          >
            <img v-if="form.cover" :src="formatImageUrl(form.cover)" class="avatar" v-img-error @error="handleImageError" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="avatar-tip">建议尺寸：800x400像素，支持jpg、jpeg、png、gif格式</div>
        </el-form-item>
        <el-form-item label="景区位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入景区位置" />
        </el-form-item>
        <el-form-item label="开放时间" prop="openTime">
          <el-input v-model="form.openTime" placeholder="请输入开放时间，格式：HH:mm-HH:mm" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option
              v-for="item in categoryOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="景区描述">
          <div id="editor" class="editor-container"></div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 预览对话框 -->
    <el-dialog
      title="景区描述预览"
      :visible.sync="previewVisible"
      width="800px"
      append-to-body
      class="preview-dialog"
    >
      <div class="preview-title">{{ previewInfo.name }}</div>
      <div class="preview-meta">
        <span>位置：{{ previewInfo.location }}</span>
        <span>开放时间：{{ previewInfo.openTime }}</span>
        <span>联系电话：{{ previewInfo.contactPhone }}</span>
      </div>
      <div class="preview-content" v-html="previewInfo.description"></div>
    </el-dialog>
  </div>
</template>

<script>
import { queryScenicAreas, saveScenicArea, updateScenicArea, batchDeleteScenicAreas, updateScenicAreaStatus } from "@/api/scenicArea";
import { queryCategories } from "@/api/scenicCategory";
import CommonManager from '@/views/admin/components/CommonManager.vue';
import { initEditor } from '@/utils/editor';
import { uploadImage, getFullFileUrl } from '@/api/file';
import { formatImageUrl, handleImageError } from '@/utils/imageUtils';

export default {
  name: "ScenicArea",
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
      // 景区列表
      scenicAreaList: [],
      // 分类选项
      categoryOptions: [],
      // 分类数据是否已加载
      categoryLoaded: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        name: null,
        categoryId: null,
        infoStatus: null
      },
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '添加景区',
      submitLoading: false,
      // 富文本编辑器相关
      editorInstance: null,
      // 表单参数
      form: {
        id: null,
        name: '',
        location: '',
        description: '',
        openTime: '',
        contactPhone: '',
        categoryId: null,
        type: '',
        cover: '',
        infoStatus: 0
      },
      // 表单初始数据
      initialFormData: {
        id: null,
        name: '',
        location: '',
        description: '',
        openTime: '',
        contactPhone: '',
        categoryId: null,
        type: '',
        cover: '',
        infoStatus: 0
      },
      // 表单校验
      rules: {
        name: [
          { required: true, message: "景区名称不能为空", trigger: "blur" },
          { min: 2, max: 50, message: "景区名称长度必须在2到50个字符之间", trigger: "blur" }
        ],
        location: [
          { required: true, message: "景区位置不能为空", trigger: "blur" },
          { max: 200, message: "景区位置长度不能超过200个字符", trigger: "blur" }
        ],
        categoryId: [
          { required: true, message: "所属分类不能为空", trigger: "change" }
        ]
      },
      // 预览对话框
      previewVisible: false,
      previewInfo: {}
    };
  },
  created() {
    // 先加载分类数据，再加载列表
    this.getCategoryOptions().then(() => {
      this.getList();
    });
  },
  beforeDestroy() {
    // 组件销毁前清理编辑器
    if (this.editorInstance) {
      this.editorInstance.destroy();
      this.editorInstance = null;
    }
  },
  methods: {
    /** 查询景区列表 */
    getList() {
      this.loading = true;
      const params = {
        ...this.queryParams,
        current: this.queryParams.pageNum,
        size: this.queryParams.pageSize
      };
      queryScenicAreas(params).then(response => {
        // 处理数据，添加分类名称
        this.scenicAreaList = response.data.map(item => {
          // 根据categoryId查找对应的分类名称
          const category = this.categoryOptions.find(c => c.id === item.categoryId);
          return {
            ...item,
            categoryName: category ? category.name : '未知分类'
          };
        });
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 获取分类选项 - 仅在需要时调用 */
    getCategoryOptions() {
      // 如果已经加载过分类数据，则不再重复加载
      if (this.categoryLoaded && this.categoryOptions.length > 0) {
        return Promise.resolve(this.categoryOptions);
      }
      
      return queryCategories({}).then(response => {
        this.categoryOptions = response.data;
        this.categoryLoaded = true;
        return this.categoryOptions;
      });
    },
    // 分类变化时自动触发查询
    handleCategoryChange() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    // 取消按钮
    cancel() {
      this.dialogVisible = false;
      this.handleDialogClose();
    },
    // 初始化富文本编辑器
    initEditor() {
      this.$nextTick(() => {
        if (this.editorInstance) {
          this.editorInstance.destroy();
          this.editorInstance = null;
        }
        
        // 使用工具方法初始化编辑器
        const { editor, destroy } = initEditor('#editor', {
          height: 400,
          placeholder: '请输入景区描述',
          initialContent: this.form.description || '',
          onChange: (html) => {
            this.form.description = html;
          }
        });
        
        this.editorInstance = { editor, destroy };
      });
    },
    // 对话框关闭处理
    handleDialogClose() {
      if (this.editorInstance) {
        try {
          this.editorInstance.destroy();
        } catch (error) {
          console.error('销毁编辑器失败:', error);
        }
        this.editorInstance = null;
      }
      this.$refs.form?.resetFields();
      this.form = { ...this.initialFormData };
    },
    // 表单重置
    reset() {
      this.form = { ...this.initialFormData };
      
      // 确保在下一个DOM更新周期重置表单验证
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.resetFields();
        }
      });
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 5,
        name: null,
        categoryId: null,
        infoStatus: null
      };
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
    },
    /** 新增按钮操作 */
    async handleAdd() {
      this.dialogTitle = '添加景区';
      // 重置表单
      this.form = { ...this.initialFormData };
      
      // 在打开对话框前先加载分类数据
      if (!this.categoryLoaded) {
        await this.getCategoryOptions();
      }
      
      this.dialogVisible = true;
      // 初始化编辑器
      this.initEditor();
    },
    /** 修改按钮操作 */
    async handleUpdate(row) {
      this.dialogTitle = '修改景区';
      
      // 在打开对话框前先加载分类数据
      if (!this.categoryLoaded) {
        await this.getCategoryOptions();
      }
      
      // 确保有完整的行数据
      if (!row || !row.id) {
        this.$message.error('获取景区数据失败');
        return;
      }
      
      // 如果传入的数据不完整，尝试从列表中获取完整数据
      let completeRow = row;
      if (!row.description) {
        const foundItem = this.scenicAreaList.find(item => item.id === row.id);
        if (foundItem) {
          completeRow = foundItem;
        }
      }
      
      // 设置表单数据
      this.form = {
        id: completeRow.id,
        name: completeRow.name || '',
        location: completeRow.location || '',
        description: completeRow.description || '',
        openTime: completeRow.openTime || '',
        contactPhone: completeRow.contactPhone || '',
        categoryId: completeRow.categoryId || null,
        type: completeRow.type || '',
        cover: completeRow.cover || '',
        infoStatus: completeRow.infoStatus !== undefined ? completeRow.infoStatus : 0
      };
      
      this.dialogVisible = true;
      // 初始化编辑器
      this.$nextTick(() => {
        this.initEditor();
      });
    },
    /** 提交按钮 */
    async submitForm() {
      // 先获取编辑器内容
      if (this.editorInstance && this.editorInstance.editor) {
        try {
          this.form.description = this.editorInstance.editor.txt.html();
        } catch (error) {
          console.error('获取编辑器内容失败:', error);
          this.$message.warning('获取编辑器内容失败，请重试');
          return;
        }
      }
      
      this.submitLoading = true;
      try {
        const valid = await this.$refs.form.validate();
        if (!valid) {
          this.submitLoading = false;
          return;
        }
        
        // 检查描述是否为空
        if (!this.form.description || this.form.description === '<p><br></p>') {
          this.$message.warning('请输入景区描述');
          this.submitLoading = false;
          return;
        }
        
        // 准备提交数据
        const submitData = this.form.id ? this.form : { ...this.form, id: undefined };
        
        if (this.form.id != null) {
          const res = await updateScenicArea(submitData);
          if (res.code === 200) {
            this.$message.success("修改成功");
            this.dialogVisible = false;
            this.getList();
          } else {
            this.$message.error(res.msg || "修改失败");
          }
        } else {
          const res = await saveScenicArea(submitData);
          if (res.code === 200) {
            this.$message.success("新增成功");
            this.dialogVisible = false;
            this.getList();
          } else {
            this.$message.error(res.msg || "新增失败");
          }
        }
      } catch (error) {
        console.error(this.form.id ? '修改景区失败:' : '新增景区失败:', error);
        this.$message.error(this.form.id ? '修改失败' : '新增失败');
      } finally {
        this.submitLoading = false;
      }
    },
    /** 删除按钮操作 */
    async handleDelete(row) {
      try {
        const id = row.id;
        await this.$confirm('是否确认删除该景区？', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        // 使用批量删除接口，传递id数组
        const res = await batchDeleteScenicAreas([id]);
        if (res.code === 200) {
          this.$message.success("删除成功");
          this.getList();
        } else {
          this.$message.error(res.msg || "删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除景区失败:', error);
          this.$message.error('删除失败');
        }
      }
    },
    /** 批量删除按钮操作 */
    async handleBatchDelete() {
      if (!this.ids.length) {
        this.$message.warning('请选择要删除的景区');
        return;
      }
      
      try {
        await this.$confirm(`确认删除选中的 ${this.ids.length} 条景区吗？`, "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        const res = await batchDeleteScenicAreas(this.ids);
        if (res.code === 200) {
          this.$message.success("批量删除成功");
          this.getList();
        } else {
          this.$message.error(res.msg || "批量删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除景区失败:', error);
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
    },
    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return '';
      
      const date = new Date(dateString);
      if (isNaN(date.getTime())) return dateString;
      
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      const seconds = String(date.getSeconds()).padStart(2, '0');
      
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    },
    // 处理图片上传
    async handleImageUpload({ file }) {
      try {
        const response = await uploadImage(file);
        if (response && response.code === 200) {
          this.form.cover = response.data;
          this.$message.success('图片上传成功');
        } else {
          this.$message.error(response.msg || '图片上传失败');
        }
      } catch (error) {
        console.error('图片上传失败:', error);
        this.$message.error(error.message || '图片上传失败');
      }
    },
    // 预览内容
    handlePreview(row) {
      this.previewInfo = row;
      this.previewVisible = true;
    },
    // 更新景区状态
    async handleUpdateStatus(row) {
      try {
        const res = await updateScenicAreaStatus(row.id, row.infoStatus);
        if (res.code === 200) {
          this.$message.success(row.infoStatus === 1 ? '发布成功' : '已取消发布');
          // 刷新数据，确保状态更新
          this.getList();
        } else {
          // 操作失败，恢复原状态
          row.infoStatus = row.infoStatus === 1 ? 0 : 1;
          this.$message.error(res.msg || '操作失败');
        }
      } catch (error) {
        // 发生错误，恢复原状态
        row.infoStatus = row.infoStatus === 1 ? 0 : 1;
        console.error('更新景区状态失败:', error);
        
        // 检查是否是后端API未实现的错误
        if (error.response && error.response.status === 500 && 
            error.response.data && error.response.data.message && 
            error.response.data.message.includes('not found')) {
          this.$message.error('状态更新功能暂未实现，请联系后端开发人员');
        } else {
          this.$message.error('状态更新失败，请稍后重试');
        }
      }
    },
    // 获取文件URL
    formatImageUrl(filePath) {
      return formatImageUrl(filePath);
    },
    // 处理图片错误
    handleImageError(event) {
      handleImageError(event);
    },
    // 图片上传前的校验
    beforeImageUpload(file) {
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
    }
  }
};
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
.toolbar-row {
  margin-bottom: 10px;
}
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  text-align: center;
}
.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
}
.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}
.editor-container {
  min-height: 400px;
  margin-bottom: 20px;
}
.preview-dialog .preview-title {
  font-size: 22px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 15px;
}
.preview-dialog .preview-meta {
  display: flex;
  justify-content: center;
  color: #666;
  font-size: 14px;
  margin-bottom: 20px;
}
.preview-dialog .preview-meta span {
  margin: 0 10px;
}
.preview-dialog .preview-content {
  line-height: 1.8;
}
.image-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 5px 0;
}
.rounded-image {
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}
.rounded-image:hover {
  transform: scale(1.05);
}
</style> 