<template>
  <div class="carousel-container">
    <common-manager
      :tableData="carouselList"
      :total="total"
      :loading="loading"
      :queryParams="queryParams"
      :operationColWidth="180"
      :showSearch="false"
      @query="getList"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      @selection-change="handleSelectionChange"
      @update="handleUpdate"
      @delete="handleDelete"
    >
      <!-- 搜索表单 -->
      <template #searchForm>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable @change="getList">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </template>
      
      <!-- 工具栏 -->
      <template #toolbar>
        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              icon="el-icon-plus"
              size="mini"
              @click="handleAdd"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              icon="el-icon-delete"
              size="mini"
              :disabled="selectedIds.length === 0"
              @click="handleBatchDelete"
            >批量删除</el-button>
          </el-col>
          <el-col :span="4">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable @change="getList" size="mini" style="width: 120px;">
              <el-option label="全部" :value="null" />
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-col>
        </el-row>
      </template>

      <!-- 表格列 -->
      <template #tableColumns>
        <el-table-column label="图片" align="center" prop="imageUrl">
          <template slot-scope="scope">
            <el-image
              style="width: 100px; height: 60px"
              :src="formatImageUrl(scope.row.imageUrl)"
              fit="cover"
              :preview-src-list="[formatImageUrl(scope.row.imageUrl)]"
              v-img-error
              @error="handleImageError"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(scope.row)"
              active-color="#13ce66"
              inactive-color="#ff4949">
            </el-switch>
          </template>
        </el-table-column>
      </template>
    </common-manager>

    <!-- 新增/修改轮播图对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px" append-to-body>
      <el-form :model="form" :rules="rules" ref="form" label-width="80px">
        <el-form-item label="图片" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            :action="'#'"
            :http-request="handleImageUpload"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
          >
            <img v-if="form.imageUrl" :src="formatImageUrl(form.imageUrl)" class="avatar" @error="handleImageError" v-img-error />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="el-upload__tip">建议上传宽高比例为16:9的图片</div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { queryCarouselList, getCarouselDetail, saveCarousel, updateCarousel, deleteCarousel, batchDeleteCarousel } from "@/api/carousel";
import CommonManager from '@/views/admin/components/CommonManager'
import { uploadImage } from '@/api/file'
import { validateImage } from '@/utils/fileUpload'
import { formatImageUrl, handleImageError } from '@/utils/imageUtils'
import { DEFAULT_IMAGE_URL } from '@/utils/constants'

export default {
  name: 'Carousel',
  components: {
    CommonManager
  },
  data() {
    return {
      // 遮罩层
      loading: false,
      // 选中数组
      selectedIds: [],
      // 轮播图列表
      carouselList: [],
      // 总条数
      total: 0,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        status: null
      },
      // 表单参数
      form: {
        id: undefined,
        imageUrl: '',
        status: 1
      },
      // 表单校验
      rules: {
        imageUrl: [
          { required: true, message: '请上传轮播图片', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      },
      // 是否显示弹出层
      dialogVisible: false,
      // 弹出层标题
      dialogTitle: '',
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 获取轮播图列表
    getList() {
      this.loading = true
      // 转换页码，后端从0开始
      const params = {
        current: this.queryParams.pageNum - 1,
        size: this.queryParams.pageSize
      }
      
      // 添加状态查询参数
      if (this.queryParams.status !== null) {
        params.status = this.queryParams.status
      }
      
      queryCarouselList(params).then(res => {
        this.carouselList = res.data || []
        this.total = res.total || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    // 表格选择框变化
    handleSelectionChange(selection) {
      this.selectedIds = selection.map(item => item.id)
    },
    // 分页大小变化
    handleSizeChange(val) {
      this.queryParams.pageSize = val
      this.getList()
    },
    // 页码变化
    handleCurrentChange(val) {
      this.queryParams.pageNum = val
      this.getList()
    },
    // 新增按钮操作
    handleAdd() {
      this.reset()
      this.dialogTitle = '新增轮播图'
      this.dialogVisible = true
    },
    // 修改按钮操作
    handleUpdate(row) {
      this.reset()
      this.form = {
        id: row.id,
        imageUrl: row.imageUrl,
        status: row.status
      }
      this.dialogTitle = '修改轮播图'
      this.dialogVisible = true
    },
    // 删除按钮操作
    handleDelete(row) {
      this.$confirm('确认删除该轮播图吗?', '提示', {
        type: 'warning'
      }).then(() => {
        batchDeleteCarousel([row.id]).then(res => {
          this.$message.success('删除成功')
          this.getList()
        })
      }).catch(() => {})
    },
    // 批量删除
    handleBatchDelete() {
      if (this.selectedIds.length === 0) {
        this.$message.warning('请至少选择一条记录')
        return
      }
      
      this.$confirm(`确认删除选中的${this.selectedIds.length}条记录吗?`, '提示', {
        type: 'warning'
      }).then(() => {
        batchDeleteCarousel(this.selectedIds).then(res => {
          this.$message.success('删除成功')
          this.getList()
        })
      }).catch(() => {})
    },
    // 表单重置
    reset() {
      this.form = {
        id: undefined,
        imageUrl: '',
        status: 1
      }
      if (this.$refs.form) {
        this.$refs.form.resetFields()
      }
    },
    // 提交表单
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        
        if (this.form.id) {
          // 修改
          updateCarousel(this.form).then(res => {
            this.$message.success('修改成功')
            this.dialogVisible = false
            this.getList()
          })
        } else {
          // 新增
          saveCarousel(this.form).then(res => {
            this.$message.success('新增成功')
            this.dialogVisible = false
            this.getList()
          })
        }
      })
    },
    // 获取文件URL
    formatImageUrl(filePath) {
      return formatImageUrl(filePath);
    },
    // 处理图片上传
    async handleImageUpload({ file }) {
      try {
        const response = await uploadImage(file);
        if (response && response.code === 200) {
          this.form.imageUrl = response.data;
          this.$message.success('图片上传成功');
        } else {
          this.$message.error(response.msg || '图片上传失败');
        }
      } catch (error) {
        console.error('图片上传失败:', error);
        this.$message.error(error.message || '图片上传失败');
      }
    },
    // 上传前校验
    beforeImageUpload(file) {
      try {
        return validateImage(file)
      } catch (error) {
        this.$message.error(error.message)
        return false
      }
    },
    // 处理状态变更
    handleStatusChange(row) {
      const text = row.status === 1 ? '启用' : '禁用'
      this.$confirm(`确认要${text}该轮播图吗?`, '提示', {
        type: 'warning'
      }).then(() => {
        updateCarousel({
          id: row.id,
          status: row.status
        }).then(res => {
          this.$message.success(`${text}成功`)
        }).catch(() => {
          // 如果更新失败，回滚状态
          row.status = row.status === 1 ? 0 : 1
        })
      }).catch(() => {
        // 取消操作，回滚状态
        row.status = row.status === 1 ? 0 : 1
      })
    },
    // 处理图片错误
    handleImageError(event) {
      handleImageError(event);
    }
  }
}
</script>

<style scoped>
.carousel-container {
  padding: 20px;
}

.mb8 {
  margin-bottom: 8px;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 100px;
}

.avatar-uploader:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 178px;
  height: 100px;
  display: block;
}
</style> 