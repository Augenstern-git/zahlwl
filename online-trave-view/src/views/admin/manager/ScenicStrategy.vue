<template>
  <div class="app-container">
    <common-manager
      :table-data="strategyList"
      :total="total"
      :loading="loading"
      :query-params="queryParams"
      @query="getList"
      @update="handleUpdate"
      @delete="handleDelete"
      @selection-change="handleSelectionChange"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    >
      <!-- 搜索表单插槽 -->
      <template #searchForm>
        <el-form-item label="景区标题" prop="title">
          <el-input v-model="queryParams.title" placeholder="请输入景区标题" clearable @keyup.enter.native="getList" />
        </el-form-item>
        <el-form-item label="审核状态" prop="auditStatus">
          <el-select v-model="queryParams.auditStatus" placeholder="请选择审核状态" clearable @change="getList">
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核不通过" :value="2" />
          </el-select>
        </el-form-item>
      </template>

      <!-- 工具栏插槽 -->
      <template #toolbar>
        <el-button type="danger" :disabled="multiple" @click="handleBatchDelete">批量删除</el-button>
      </template>

      <!-- 表格列插槽 -->
      <template #tableColumns>
        <el-table-column label="封面图" align="center" prop="cover" width="130">
          <template slot-scope="scope">
            <div class="image-wrapper">
              <el-image 
                class="rounded-image"
                style="width: 80px; height: 60px"
                :src="formatImageUrl(scope.row.cover)"
                :preview-src-list="[formatImageUrl(scope.row.cover)]"
                v-img-error
                @error="handleImageError">
              </el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="标题" align="center" prop="title" width="180" />
        <el-table-column label="景区名称" align="center" prop="scenicName" width="150" />
        <el-table-column label="用户名称" align="center" prop="userName" width="120" />
        <el-table-column label="攻略内容" align="center" prop="content" width="100">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              @click="handleViewContent(scope.row)"
            >查看内容</el-button>
          </template>
        </el-table-column>
        <el-table-column label="审核状态" align="center" prop="auditStatus" width="120">
          <template slot-scope="scope">
            <el-tag :type="scope.row.auditStatus === 1 ? 'success' : scope.row.auditStatus === 2 ? 'danger' : 'warning'">
              {{ scope.row.auditStatus === 0 ? '待审核' : scope.row.auditStatus === 1 ? '审核通过' : '审核不通过' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="审核操作" align="center">
          <template slot-scope="scope">
            <el-button
              type="text"
              @click="handleAudit(scope.row)"
            >审核</el-button>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
      </template>
    </common-manager>

    <!-- 审核对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="审核状态" prop="auditStatus">
          <el-radio-group v-model="form.auditStatus">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核原因" prop="auditReason">
          <el-input
            type="textarea"
            v-model="form.auditReason"
            :rows="4"
            placeholder="请输入审核原因（选填）"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 查看内容对话框 -->
    <el-dialog title="攻略内容详情" :visible.sync="contentOpen" width="800px" append-to-body>
      <div v-html="content"></div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="contentOpen = false">关 闭</el-button>
      </div>
    </el-dialog>

    <!-- 编辑对话框 -->
    <el-dialog :title="title" :visible.sync="editOpen" width="800px" append-to-body>
      <el-form ref="editForm" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="景区名称" prop="scenicName">
          <el-input v-model="form.scenicName" placeholder="景区名称" :disabled="true" />
        </el-form-item>
        <el-form-item label="封面图" prop="cover">
          <el-upload
            class="avatar-uploader"
            :action="'#'"
            :http-request="handleImageUpload"
            :show-file-list="false"
            :before-upload="beforeUpload">
            <img v-if="form.cover" :src="formatImageUrl(form.cover)" class="avatar" v-img-error @error="handleImageError">
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入攻略标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <div class="editor-container">
            <div id="strategyEditor"></div>
          </div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitEditForm">确 定</el-button>
        <el-button @click="cancelEdit">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import CommonManager from '@/views/admin/components/CommonManager'
import { queryStrategy, updateStrategy, batchDeleteStrategy, auditStrategy } from "@/api/scenicStrategy";
import { Message, MessageBox } from 'element-ui'
import request from '@/utils/request'
import E from 'wangeditor'
import { initEditor } from '@/utils/editor'
import { uploadImage, getFullFileUrl } from '@/api/file'
import { formatImageUrl, handleImageError } from '@/utils/imageUtils'
import { DEFAULT_IMAGE_URL } from '@/utils/constants'

export default {
  name: "ScenicStrategy",
  components: {
    CommonManager
  },
  filters: {
    ellipsis(value) {
      if (!value) return '';
      if (value.length > 50) {
        return value.slice(0, 50) + '...';
      }
      return value;
    }
  },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 总条数
      total: 0,
      // 攻略表格数据
      strategyList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        title: undefined,
        scenicName: undefined,
        userName: undefined,
        auditStatus: undefined
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        auditStatus: [
          { required: true, message: "请选择审核状态", trigger: "change" }
        ],
        title: [
          { required: true, message: "攻略标题不能为空", trigger: "blur" }
        ],
        content: [
          { required: true, message: "攻略内容不能为空", trigger: "blur" }
        ],
        scenicId: [
          { required: true, message: "景点ID不能为空", trigger: "blur" }
        ]
      },
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 内容对话框
      contentOpen: false,
      content: '',
      // 编辑对话框
      editOpen: false,
      // 富文本编辑器实例
      editorInstance: null,
      // 表单数据
    };
  },
  created() {
    this.getList();
  },
  beforeDestroy() {
    if (this.editorInstance) {
      this.editorInstance.destroy();
      this.editorInstance = null;
    }
  },
  methods: {
    /** 查询攻略列表 */
    getList() {
      this.loading = true;
      queryStrategy(this.queryParams).then(response => {
        this.strategyList = response.data;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 每页条数改变 */
    handleSizeChange(val) {
      this.queryParams.pageSize = val;
      this.getList();
    },
    /** 当前页改变 */
    handleCurrentChange(val) {
      this.queryParams.pageNum = val;
      this.getList();
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.form = JSON.parse(JSON.stringify(row));
      this.editOpen = true;
      this.title = "修改攻略";
      this.$nextTick(() => {
        this.initEditor();
      });
    },
    /** 初始化富文本编辑器 */
    initEditor() {
      if (this.editorInstance) {
        this.editorInstance.destroy();
        this.editorInstance = null;
      }
      
      const { editor, destroy } = initEditor('#strategyEditor', {
        height: 400,
        placeholder: '请输入攻略内容',
        initialContent: this.form.content || '',
        onChange: (html) => {
          this.form.content = html;
        }
      });
      
      this.editorInstance = { editor, destroy };
    },
         /** 提交修改表单 */
     submitEditForm() {
       this.$refs["editForm"].validate(valid => {
         if (valid) {
           const data = {
             id: this.form.id,
             title: this.form.title,
             content: this.form.content,
             scenicId: this.form.scenicId, // 保留原始的scenicId
             cover: this.form.cover
           };
           
           updateStrategy(data).then(response => {
             this.$message.success("修改成功");
             this.editOpen = false;
             this.getList();
           }).catch(error => {
             this.$message.error(error.message || "修改失败");
           });
         }
        });
    },
    /** 取消编辑 */
    cancelEdit() {
      this.editOpen = false;
      if (this.editorInstance) {
        this.editorInstance.destroy();
        this.editorInstance = null;
      }
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      MessageBox.confirm('是否确认删除该攻略？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        return batchDeleteStrategy([row.id]);
      }).then(() => {
        this.getList();
        Message.success("删除成功");
      }).catch(() => {});
    },
    /** 批量删除按钮操作 */
    handleBatchDelete() {
      MessageBox.confirm('是否确认删除选中的数据项？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        return batchDeleteStrategy(this.ids);
      }).then(() => {
        this.getList();
        Message.success("删除成功");
      }).catch(() => {});
    },
    /** 审核按钮操作 */
    handleAudit(row) {
      this.form = {
        id: row.id,
        auditStatus: row.auditStatus || 1,
        auditReason: row.auditReason
      };
      this.open = true;
      this.title = "审核攻略";
    },
    /** 取消按钮 */
    cancel() {
      this.open = false;
      this.form = {
        id: undefined,
        auditStatus: undefined,
        auditReason: undefined
      };
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          // 当审核不通过时，必须提供审核原因
          if (this.form.auditStatus === 2 && !this.form.auditReason) {
            this.$message.warning("审核不通过时必须提供审核原因");
            return;
          }

          // 构建请求参数
          const params = {
            auditStatus: this.form.auditStatus,
            auditReason: this.form.auditStatus === 2 ? this.form.auditReason : ''
          };

          // 调用审核接口
          auditStrategy(this.form.id, params).then(response => {
            this.$message.success("审核成功");
            this.open = false;
            this.getList();
          }).catch(error => {
            this.$message.error(error.message || "审核失败");
          });
        }
      });
    },
    /** 查看内容按钮操作 */
    handleViewContent(row) {
      this.content = row.content;
      this.contentOpen = true;
    },
    /** 处理图片上传 */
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
    /** 上传前校验 */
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
    // 获取文件URL
    formatImageUrl(filePath) {
      return formatImageUrl(filePath);
    },
    // 处理图片加载错误
    handleImageError(event) {
      handleImageError(event);
    }
  }
};
</script>

<style scoped>
.content-preview {
  cursor: pointer;
  color: #409EFF;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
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
}
.editor-container {
  min-height: 400px;
  margin-bottom: 20px;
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
.rounded-image .el-image__inner {
  vertical-align: middle;
  display: block;
}
</style>  