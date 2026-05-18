<template>
  <div>
    <common-manager
      :table-data="infoList"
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
        <el-form-item label="资讯标题">
          <el-input
            v-model="queryParams.infoTitle"
            placeholder="请输入资讯标题"
            clearable
            @keyup.enter.native="handleQuery"
          />
        </el-form-item>
        <el-form-item label="资讯分类">
          <el-select 
            v-model="queryParams.infoTypeId" 
            placeholder="请选择资讯分类" 
            clearable
            @change="handleQuery"
          >
            <el-option
              v-for="item in categoryOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select 
            v-model="queryParams.infoStatus" 
            placeholder="请选择发布状态" 
            clearable
            @change="handleQuery"
          >
            <el-option label="已发布" :value="1" />
            <el-option label="未发布" :value="0" />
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
              :disabled="!selectedIds.length"
              @click="handleBatchDelete"
              >批量删除</el-button
            >
          </el-col>
        </el-row>
      </template>

      <!-- 表格列 -->
      <template #tableColumns>
        <el-table-column prop="cover" label="封面图" width="110" align="center">
          <template slot-scope="scope">
            <div class="image-wrapper">
              <el-image
                class="rounded-image"
                style="width: 80px; height: 50px;"
                :src="getImageUrl(scope.row.cover)"
                :preview-src-list="[getImageUrl(scope.row.cover)]"
                fit="cover"
              >
                <div slot="error" class="image-slot">
                  <el-avatar :size="40" icon="el-icon-picture"></el-avatar>
                </div>
              </el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="infoTitle" label="标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="infoAbstract" label="摘要" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="content" label="资讯内容" min-width="120">
          <template slot-scope="scope">
            <el-button
              type="text"
              size="mini"
              @click="handlePreview(scope.row)"
            >预览内容</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="source" label="来源" width="120"></el-table-column>
        <el-table-column prop="infoStatus" label="发布状态" width="100">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.infoStatus"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(scope.row)"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120"></el-table-column>
        <el-table-column prop="pageview" label="阅读量" width="100">
          <template slot-scope="scope">
            {{ scope.row.pageview || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="createtime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createtime) }}
          </template>
        </el-table-column>
      </template>
    </common-manager>

    <!-- 添加/修改对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="800px"
      append-to-body
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
      >
        <el-form-item label="资讯标题" prop="infoTitle">
          <el-input v-model="form.infoTitle" placeholder="请输入资讯标题" />
        </el-form-item>
        <el-form-item label="资讯分类" prop="infoTypeId">
          <el-select v-model="form.infoTypeId" placeholder="请选择资讯分类" style="width: 100%">
            <el-option
              v-for="item in categoryOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图" prop="cover">
          <el-upload
            class="avatar-uploader"
            :action="'#'"
            :http-request="handleImageUpload"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
          >
            <img v-if="form.cover" :src="getFileUrl(form.cover)" class="avatar" @error="handleImageError" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="avatar-tip">建议尺寸：800x400像素，支持jpg、jpeg、png、gif格式</div>
        </el-form-item>
        <el-form-item label="摘要" prop="infoAbstract">
          <el-input
            v-model="form.infoAbstract"
            type="textarea"
            :rows="3"
            placeholder="请输入摘要"
          />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="来源" prop="source">
          <el-input v-model="form.source" placeholder="请输入来源" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <div id="editor" class="editor-container"></div>
        </el-form-item>
        <el-form-item label="发布状态" prop="infoStatus" v-if="form.id">
          <el-radio-group v-model="form.infoStatus">
            <el-radio :label="1">发布</el-radio>
            <el-radio :label="0">草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 预览对话框 -->
    <el-dialog
      title="资讯内容预览"
      :visible.sync="previewVisible"
      width="800px"
      append-to-body
      class="preview-dialog"
    >
      <div class="preview-title">{{ previewInfo.infoTitle }}</div>
      <div class="preview-meta">
        <span>作者：{{ previewInfo.author || '未知' }}</span>
        <span>来源：{{ previewInfo.source || '未知' }}</span>
        <span>时间：{{ formatDate(previewInfo.createtime) }}</span>
      </div>
      <div class="preview-content" v-html="previewInfo.content"></div>
    </el-dialog>
  </div>
</template>

<script>
import { queryInfoList, addInfo, updateInfo, updateInfoStatus, batchDeleteInfo } from '@/api/scenicInfo'
import { queryCategories } from '@/api/scenicInfoCategory'
import { uploadImage, getFullFileUrl } from '@/api/file'
import { validateImage, handleImageUpload } from '@/utils/fileUpload'
import E from 'wangeditor'
import CommonManager from '@/views/admin/components/CommonManager.vue'

export default {
  name: 'ScenicInfo',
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
      infoList: [],
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '新增资讯',
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        infoTitle: '',
        infoTypeId: '',
        infoStatus: ''
      },
      // 分类选项
      categoryOptions: [],
      // 表单参数
      form: {
        id: undefined,
        infoTitle: '',
        infoTypeId: '',
        cover: '',
        infoAbstract: '',
        content: '',
        author: '',
        source: '',
        infoStatus: 0,
        pageview: 0
      },
      // 表单初始数据
      initialFormData: {
        id: undefined,
        infoTitle: '',
        infoTypeId: '',
        cover: '',
        infoAbstract: '',
        content: '',
        author: '',
        source: '',
        infoStatus: 0,
        pageview: 0
      },
      // 表单校验
      rules: {
        infoTitle: [
          { required: true, message: '资讯标题不能为空', trigger: 'blur' },
          { min: 2, max: 100, message: '资讯标题长度必须在2到100个字符之间', trigger: 'blur' }
        ],
        infoTypeId: [
          { required: true, message: '请选择资讯分类', trigger: 'change' }
        ],
        cover: [
          { required: true, message: '封面图不能为空', trigger: 'change' }
        ],
        infoAbstract: [
          { required: true, message: '资讯摘要不能为空', trigger: 'blur' },
          { max: 500, message: '资讯摘要长度不能超过500个字符', trigger: 'blur' }
        ],
        author: [
          { required: true, message: '作者不能为空', trigger: 'blur' }
        ]
      },
      // 富文本编辑器实例
      editor: null,
      // 提交按钮loading
      submitLoading: false,
      // 预览对话框
      previewVisible: false,
      previewInfo: {}
    }
  },
  created() {
    this.getList()
    this.getCategoryOptions()
  },
  beforeDestroy() {
    // 组件销毁前清理编辑器
    if (this.editor) {
      try {
        this.editor.destroy()
      } catch (error) {
        console.error('销毁编辑器失败:', error)
      }
      this.editor = null
    }
  },
  methods: {
    // 查询资讯列表
    async getList() {
      this.loading = true
      try {
        const params = {
          ...this.queryParams,
          current: this.queryParams.pageNum,
          size: this.queryParams.pageSize
        };
        const res = await queryInfoList(params)
        if (res.code === 200) {
          // 对列表进行倒序排序
          this.infoList = res.data.sort((a, b) => {
            return new Date(b.createtime) - new Date(a.createtime)
          })
          // 设置总条数
          this.total = res.total || res.data.length
        } else {
          this.$message.error(res.msg || '获取资讯列表失败')
        }
      } catch (error) {
        console.error('获取资讯列表失败:', error)
        this.$message.error('获取资讯列表失败')
      } finally {
        this.loading = false
      }
    },
    // 获取分类选项
    async getCategoryOptions() {
      try {
        const res = await queryCategories({ pageSize: 100 })
        if (res.code === 200) {
          this.categoryOptions = res.data
        } else {
          this.$message.error(res.msg || '获取分类列表失败')
        }
      } catch (error) {
        console.error('获取分类列表失败:', error)
        this.$message.error('获取分类列表失败')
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
        pageSize: 5,
        infoTitle: '',
        infoTypeId: '',
        infoStatus: ''
      }
      this.getList()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.selectedIds = selection.map(item => item.id)
    },
    // 富文本编辑器初始化
    setRichText() {
      this.$nextTick(() => {
        if (this.editor) {
          this.editor.destroy()
          this.editor = null
        }
        
        // 确保DOM元素存在
        const editorElem = document.querySelector('#editor')
        if (!editorElem) {
          console.error('找不到编辑器DOM元素')
          return
        }
        
        this.editor = new E('#editor')
        this.editor.config.height = 400
        this.editor.config.placeholder = '请输入资讯内容'
        this.editor.config.zIndex = 1
        
        // 移除默认的占位图片配置
        this.editor.config.placeholderImg = ''
        
        this.editor.config.uploadImgServer = '/api/online-travel-sys/v1.0/file/editor/image'
        this.editor.config.uploadFileName = 'file'
        this.editor.config.uploadImgHeaders = {
          token: this.$store.state.user.token
        }

        this.editor.config.uploadVideoServer = '/api/online-travel-sys/v1.0/file/editor/video'
        this.editor.config.uploadVideoName = 'file'
        this.editor.config.uploadVideoHeaders = {
          token: this.$store.state.user.token
        }
        
        // 添加自定义视频上传处理
        const _this = this // 保存Vue组件实例的引用
        this.editor.config.customUploadVideo = function(resultFiles, insertVideoFn) {
          // resultFiles 是 input 中选中的文件列表
          // insertVideoFn 是用来插入视频的函数
          if (resultFiles.length === 0) {
            return
          }
          const file = resultFiles[0]
          const formData = new FormData()
          formData.append('file', file)
          
          // 发送请求
          fetch('/api/online-travel-sys/v1.0/file/editor/video', {
            method: 'POST',
            body: formData,
            headers: {
              token: _this.$store.state.user.token
            }
          })
          .then(res => res.json())
          .then(res => {
            if (res.errno === 0 && res.data && Array.isArray(res.data) && res.data.length > 0) {
              // 从返回结构中提取视频URL
              const videoUrl = res.data[0].url
              if (videoUrl) {
                insertVideoFn(videoUrl)
              } else {
                console.error('视频上传响应格式错误:', res)
              }
            } else {
              console.error('视频上传失败:', res)
            }
          })
          .catch(err => {
            console.error('视频上传出错:', err)
          })
        }

        try {
          this.editor.create()
          // 设置初始内容
          if (this.form.content) {
            this.editor.txt.html(this.form.content)
          }
          // 监听内容变化
          this.editor.config.onchange = (html) => {
            this.form.content = html
          }
        } catch (error) {
          console.error('初始化编辑器失败:', error)
          this.$message.error('初始化编辑器失败')
        }
      })
    },
    // 新增按钮操作
    handleAdd() {
      this.dialogTitle = '新增资讯'
      this.form = { ...this.initialFormData }
      this.dialogVisible = true
      this.setRichText()
    },
    // 修改按钮操作
    handleUpdate(row) {
      this.dialogTitle = '修改资讯'
      this.form = {
        id: row.id,
        cover: row.cover || '',
        infoTitle: row.infoTitle,
        infoAbstract: row.infoAbstract,
        author: row.author,
        source: row.source,
        content: row.content,
        infoStatus: row.infoStatus,
        infoTypeId: row.infoTypeId,
        pageview: row.pageview || 0
      }
      this.dialogVisible = true
      this.setRichText()
    },
    // 删除按钮操作
    async handleDelete(row) {
      try {
        await this.$confirm('确认删除该资讯吗？', '提示', {
          type: 'warning'
        })
        await this.batchDelete([row.id])
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除资讯失败:', error)
        }
      }
    },
    // 批量删除按钮操作
    async handleBatchDelete() {
      if (!this.selectedIds.length) {
        this.$message.warning('请选择要删除的资讯')
        return
      }
      try {
        await this.$confirm(`确认删除选中的 ${this.selectedIds.length} 条资讯吗？`, '提示', {
          type: 'warning'
        })
        await this.batchDelete(this.selectedIds)
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除资讯失败:', error)
        }
      }
    },
    // 执行批量删除
    async batchDelete(ids) {
      try {
        const res = await batchDeleteInfo(ids)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.getList()
        } else {
          this.$message.error(res.msg || '删除失败')
        }
      } catch (error) {
        console.error('删除资讯失败:', error)
        this.$message.error('删除失败')
      }
    },
    // 对话框关闭
    handleDialogClose() {
      if (this.editor) {
        try {
          this.editor.destroy()
        } catch (error) {
          console.error('销毁编辑器失败:', error)
        }
        this.editor = null
      }
      this.$refs.formRef?.resetFields()
      this.form = { ...this.initialFormData }
    },
    // 获取图片URL
    getImageUrl(filePath) {
      return filePath || ''
    },
    // 获取文件URL
    getFileUrl(filePath) {
      return filePath || '';
    },
    // 头像上传前的校验
    beforeImageUpload(file) {
      try {
        return validateImage(file)
      } catch (error) {
        this.$message.error(error.message)
        return false
      }
    },
    // 处理头像上传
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
    // 处理头像加载错误
    handleImageError() {
      console.error('封面图加载失败')
      this.form.cover = ''
    },
    // 提交表单
    async submitForm() {
      try {
        // Get editor content before validation
        if (this.editor) {
          try {
            this.form.content = this.editor.txt.html()
          } catch (error) {
            console.error('获取编辑器内容失败:', error)
            this.$message.warning('获取编辑器内容失败，请重试')
            return
          }
        }
        
        // Validate form
        const valid = await this.$refs.formRef.validate()
        if (!valid) return

        // Validate content
        if (!this.form.content || this.form.content === '<p><br></p>') {
          this.$message.warning('请输入文章内容')
          return
        }

        this.submitLoading = true
        const api = this.form.id ? updateInfo : addInfo
        
        // 确保pageview字段有值
        if (this.form.pageview === undefined || this.form.pageview === null) {
          this.form.pageview = 0
        }
        
        // Remove id field for new entries
        const submitData = this.form.id ? this.form : { ...this.form, id: undefined }
        const res = await api(submitData)
        
        if (res.code === 200) {
          this.$message.success(this.form.id ? '修改成功' : '添加成功')
          this.dialogVisible = false
          this.getList()
        } else {
          this.$message.error(res.msg || (this.form.id ? '修改失败' : '添加失败'))
        }
      } catch (error) {
        console.error(this.form.id ? '修改资讯失败:' : '添加资讯失败:', error)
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
    },
    // 处理状态变更
    async handleStatusChange(row) {
      try {
        const res = await updateInfoStatus(row.id, row.infoStatus)
        if (res.code === 200) {
          this.$message.success(row.infoStatus === 1 ? '发布成功' : '已取消发布')
        } else {
          row.infoStatus = row.infoStatus === 1 ? 0 : 1 // 恢复原状态
          this.$message.error(res.msg || '操作失败')
        }
      } catch (error) {
        row.infoStatus = row.infoStatus === 1 ? 0 : 1 // 恢复原状态
        console.error('更新状态失败:', error)
        this.$message.error('操作失败')
      }
    },
    // 预览内容
    handlePreview(row) {
      this.previewInfo = row
      this.previewVisible = true
    },
    // 格式化日期
    formatDate(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      return date.toLocaleString()
    }
  }
}
</script>

<style scoped>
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
.avatar-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}
.editor-container {
  min-height: 400px;
  margin-bottom: 20px;
}
.dialog-footer {
  text-align: right;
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
  overflow-y: auto;
  max-height: 60vh; /* 限制最大高度 */
}

/* 限制预览内容中的图片大小 */
.preview-dialog .preview-content img {
  max-width: 100% !important;
  height: auto !important;
  display: block;
  margin: 10px auto;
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
  border-radius: 8px;
}
</style>

<style>
/* 覆盖Element UI表格样式 */
.image-column {
  padding: 0 !important;
  overflow: visible !important;
}

.el-table__body td.image-column .cell {
  overflow: visible !important;
  white-space: normal !important;
  text-overflow: clip !important;
}

/* 预览弹窗内容样式 */
.preview-dialog .el-dialog__body {
  padding: 20px;
  max-height: 70vh;
  overflow-y: auto;
}

/* 限制预览内容中的图片大小 */
.preview-dialog .preview-content img {
  max-width: 100% !important;
  height: auto !important;
}
</style> 