<template>
  <div>
    <common-manager
      :table-data="picList"
      :total="total"
      :loading="loading"
      :query-params="queryParams"
      @query="handleQuery"
      @selection-change="handleSelectionChange"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      @update="handleUpdate"
      @delete="handleDelete"
      class="scenic-pic-manager"
    >
      <!-- 搜索表单 -->
      <template #searchForm>
        <el-form-item label="所属景区">
          <el-select v-model="queryParams.scenicAreaId" placeholder="请选择景区" clearable @change="handleQuery">
            <el-option
              v-for="item in scenicAreaOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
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
        <el-table-column label="图片" align="center" min-width="300">
          <template slot-scope="scope">
            <div class="image-container">
              <el-image
                v-for="(url, index) in scope.row.picUrl"
                :key="index"
                class="table-image"
                :src="url"
                :preview-src-list="scope.row.picUrl"
                fit="cover"
              />
              <span v-if="!scope.row.picUrl || scope.row.picUrl.length === 0" class="no-image">暂无图片</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="所属景区" align="center" prop="scenicAreaName" width="180">
          <template slot-scope="scope">
            {{ scope.row.scenicAreaName || '暂无' }}
          </template>
        </el-table-column>
        <el-table-column label="描述" align="center" prop="description">
          <template slot-scope="scope">
            {{ scope.row.description || '暂无' }}
          </template>
        </el-table-column>
      </template>
    </common-manager>

    <!-- 添加/修改对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="600px"
      append-to-body
      @close="cancel"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属景区" prop="scenicAreaId">
          <el-select v-model="form.scenicAreaId" placeholder="请选择景区" style="width: 100%" :disabled="!!form.id">
            <el-option
              v-for="item in scenicAreaOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="图片" prop="files">
          <el-upload
            class="upload-demo"
            :action="'#'"
            :http-request="handlePicUpload"
            :before-upload="validateImage"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :on-exceed="handleExceed"
            :on-error="handleUploadError"
            :on-change="handleFileChange"
            :multiple="true"
            :show-file-list="true"
            :limit="10"
            :file-list="form.fileList"
            list-type="picture-card"
            accept=".jpg,.jpeg,.png"
          >
            <i class="el-icon-plus"></i>
            <div slot="tip" class="el-upload__tip">只能上传jpg/png文件，且不超过10MB，最多可上传10张图片</div>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" placeholder="请输入描述" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 图片预览 -->
    <el-dialog :visible.sync="previewVisible" append-to-body>
      <img width="100%" :src="previewUrl" alt="预览图片">
    </el-dialog>
  </div>
</template>

<script>
import { queryScenicAreaPics, batchUploadScenicAreaPics, batchDeleteScenicAreaPics, batchUpdateScenicAreaPics } from "@/api/scenicAreaPic";
import { queryScenicAreas } from "@/api/scenicArea";
import CommonManager from '@/views/admin/components/CommonManager.vue';
import { validateImage } from '@/utils/fileUpload';

// 处理URL，确保返回完整的URL
function getFullUrl(url) {
  if (!url) return '';
  
  // 如果URL已经是完整的URL（以http://或http://开头），则直接返回
  if (url.startsWith('http://') || url.startsWith('http://')) {
    return url;
  }
  
  // 如果URL以/开头，则添加基础URL
  if (url.startsWith('/')) {
    // 根据环境获取基础URL
    const baseURL = process.env.VUE_APP_BASE_API || '';
    return `${window.location.origin}${baseURL}${url}`;
  }
  
  // 其他情况，直接返回原始URL
  return url;
}

export default {
  name: "ScenicAreaPic",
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
      // 照片列表
      picList: [],
      // 景区选项
      scenicAreaOptions: [],
      // 景区数据是否已加载
      scenicAreaLoaded: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        scenicAreaId: null
      },
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '添加照片',
      submitLoading: false,
      // 表单参数
      form: {
        id: null,
        scenicAreaId: null,
        description: '',
        files: [],
        fileList: [],
        originalPicUrl: []
      },
      // 表单校验
      rules: {
        scenicAreaId: [
          { required: true, message: "所属景区不能为空", trigger: "change" }
        ],
        files: [
          { 
            validator: (rule, value, callback) => {
              // 如果是修改操作，检查fileList是否有图片
              if (this.form.id) {
                // 修改操作：检查fileList中是否有图片
                if (this.form.fileList && this.form.fileList.length > 0) {
                  callback(); // 有图片，验证通过
                  return;
                }
              } else {
                // 新增操作：检查files数组是否有文件
                if (this.form.files && this.form.files.length > 0) {
                  callback(); // 有文件，验证通过
                  return;
                }
              }
              // 没有图片或文件，验证失败
              callback(new Error("请选择要上传的图片"));
            }, 
            trigger: "change" 
          }
        ]
      },
      // 图片预览相关
      previewVisible: false,
      previewUrl: '',
      // 上传状态
      uploadStatus: {
        success: 0,
        fail: 0,
        total: 0
      }
    };
  },
  created() {
    this.getScenicAreaOptions().then(() => {
    this.getList();
    });
  },
  methods: {
    /** 查询照片列表 */
    getList() {
      this.loading = true;
      const params = {
        ...this.queryParams,
        current: this.queryParams.pageNum,
        size: this.queryParams.pageSize
      };
      queryScenicAreaPics(params).then(response => {
        if (response.code === 200) {
          // 检查数据结构，适配直接返回数组的情况
          const records = Array.isArray(response.data) ? response.data : 
                         (response.data && response.data.records ? response.data.records : []);
          
          // 处理记录
          this.picList = records.map(item => {
            // 处理picUrl，确保是数组
            let picUrl = this.parsePicUrl(item.picUrl);
            
            // 添加景区名称
            const scenicArea = this.scenicAreaOptions.find(option => option.id === item.scenicAreaId);
            return {
              ...item,
              picUrl: picUrl,
              scenicAreaName: scenicArea ? scenicArea.name : '未知景区'
            };
          });
          
          // 适配不同的总数返回格式
          this.total = response.total || 
                      (response.data && response.data.total ? response.data.total : records.length);
        } else {
          this.$message.error(response.message || '获取照片列表失败');
          this.picList = [];
          this.total = 0;
        }
        this.loading = false;
      });
    },
    
    /** 解析图片URL，确保返回数组 */
    parsePicUrl(picUrl) {
      if (!picUrl) return [];
      
      try {
        // 如果是字符串，尝试解析成JSON
        if (typeof picUrl === 'string') {
          try {
            const parsed = JSON.parse(picUrl);
            return Array.isArray(parsed) ? parsed : [picUrl];
          } catch (e) {
            return [picUrl];
          }
        } 
        // 如果已经是数组，直接使用
        else if (Array.isArray(picUrl)) {
          return picUrl;
        }
      } catch (e) {
        // 出错返回空数组
      }
      
      return [];
    },
    /** 图片校验 */
    validateImage(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png';
      const isLt10M = file.size / 1024 / 1024 < 10;

      if (!isImage) {
        this.$message.error('上传图片只能是 JPG 或 PNG 格式!');
        return false;
      }
      if (!isLt10M) {
        this.$message.error('上传图片大小不能超过 10MB!');
        return false;
      }
      return true;
    },
    /** 获取景区选项 */
    getScenicAreaOptions() {
      if (this.scenicAreaLoaded && this.scenicAreaOptions.length > 0) {
        return Promise.resolve(this.scenicAreaOptions);
      }
      
      return queryScenicAreas({}).then(response => {
        if (response.code === 200) {
          this.scenicAreaOptions = response.data || [];
          this.scenicAreaLoaded = true;
          
          if (this.picList && this.picList.length > 0) {
            this.picList = this.picList.map(item => {
              const scenicArea = this.scenicAreaOptions.find(option => option.id === item.scenicAreaId);
              return {
                ...item,
                scenicAreaName: scenicArea ? scenicArea.name : '未知景区'
              };
            });
          }
          
          return this.scenicAreaOptions;
        } else {
          this.$message.error(response.message || '获取景区列表失败');
          return [];
        }
      });
    },
    // 取消按钮
    cancel() {
      this.dialogVisible = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        scenicAreaId: null,
        description: '',
        files: [],
        fileList: [],
        originalPicUrl: []
      };
        if (this.$refs.form) {
          this.$refs.form.resetFields();
        }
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
        scenicAreaId: null
      };
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
    },
    /** 新增按钮操作 */
    async handleAdd() {
      this.dialogTitle = '添加照片';
      this.reset();
      
      if (!this.scenicAreaLoaded) {
        await this.getScenicAreaOptions();
      }
      
      this.dialogVisible = true;
    },
    /** 修改按钮操作 */
    async handleUpdate(row) {
      this.dialogTitle = '修改照片';
      this.reset();
      
      if (!this.scenicAreaLoaded) {
        await this.getScenicAreaOptions();
      }
      
      // 解析图片URL
      const picUrl = this.parsePicUrl(row.picUrl);
      
      // 准备文件列表用于回显
      const fileList = picUrl.map((url, index) => ({
        name: `图片${index + 1}`,
        url: url,
        uid: `existing-${index}`,
        status: 'success',
        isExisting: true // 标记为已存在的图片
      }));
      
      this.form = {
        id: row.id,
        scenicAreaId: row.scenicAreaId,
        description: row.description || '',
        picUrl: picUrl,
        files: [], // 新上传的文件，初始为空
        fileList: fileList,
        originalPicUrl: [...picUrl] // 保存原始图片URL
      };

      this.$nextTick(() => {
        this.dialogVisible = true;
      });
    },
    /** 提交按钮 */
    async submitForm() {
      this.submitLoading = true;
      try {
        const valid = await this.$refs.form.validate();
        if (!valid) {
          this.submitLoading = false;
          return;
        }
        
        if (this.form.id != null) {
          // 修改操作
          await this.handleUpdateSubmit();
        } else {
          // 新增操作
          await this.handleAddSubmit();
        }
      } catch (error) {
        this.$message.error(this.form.id ? '修改失败' : '新增失败');
      } finally {
        this.submitLoading = false;
      }
    },
    
    /** 处理修改提交 */
    async handleUpdateSubmit() {
      try {
        // 处理图片URL数据
        // 1. 收集已有的图片（未被删除的）
        const existingImages = this.form.fileList
          .filter(file => file.isExisting)
          .map(file => file.url);
        
        // 2. 处理新上传的文件
        const newFiles = this.getNewFiles();
        let newUrls = [];
        
        if (newFiles.length > 0) {
          // 显示上传进度提示
          const loadingInstance = this.$loading({
            lock: true,
            text: `正在上传新图片 (0/${newFiles.length})`,
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          });
          
          try {
            // 上传新文件
            const formData = this.createFormData(newFiles);
            const uploadResponse = await batchUploadScenicAreaPics(formData);
            loadingInstance.close();
            
            if (uploadResponse.code === 200) {
              // 获取新上传的图片URL
              newUrls = this.extractUploadedUrls(uploadResponse, newFiles);
            } else {
              this.$message.error(uploadResponse.message || "上传新图片失败");
              return;
            }
          } catch (error) {
            loadingInstance.close();
            this.$message.error("上传新图片过程中发生错误: " + (error.message || '未知错误'));
            return;
          }
        }
        
        // 合并已有图片和新上传的图片URL
        const picUrl = [...existingImages, ...newUrls];
        
        // 构建更新数据
        const updateData = {
          id: this.form.id,
          scenicAreaId: this.form.scenicAreaId,
          picUrl: picUrl,
          description: this.form.description
        };
        
        // 发送更新请求
        const res = await batchUpdateScenicAreaPics([updateData]);
        
        if (res.code === 200) {
          this.$message.success("修改成功");
          this.dialogVisible = false;
          this.getList();
        } else {
          this.$message.error(res.message || "修改失败");
        }
      } catch (error) {
        this.$message.error('修改失败: ' + (error.message || '未知错误'));
      }
    },
    
    /** 处理新增提交 */
    async handleAddSubmit() {
      if (!this.form.files || this.form.files.length === 0) {
        this.$message.warning("请选择要上传的图片");
        return;
      }

      // 重置上传状态
      this.uploadStatus = {
        success: 0,
        fail: 0,
        total: this.form.files.length
      };

      // 显示上传进度提示
      const loadingInstance = this.$loading({
        lock: true,
        text: `正在上传图片 (0/${this.uploadStatus.total})`,
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      });

      try {
        // 创建并发送表单数据
        const formData = this.createFormData(this.form.files);
        const response = await batchUploadScenicAreaPics(formData);
        
        loadingInstance.close();
        
        if (response.code === 200) {
          // 计算上传成功的数量
          const successCount = Array.isArray(response.data) ? response.data.length : 
            (response.data ? 1 : 0);
          
          this.uploadStatus.success = successCount;
          this.dialogVisible = false;
          this.getList();
        } else {
          this.uploadStatus.fail = this.uploadStatus.total;
          this.$message.error(response.message || "上传失败");
        }
      } catch (error) {
        loadingInstance.close();
        this.$message.error("上传过程中发生错误: " + (error.message || '未知错误'));
        this.uploadStatus.fail = this.uploadStatus.total;
      }
    },
    
    /** 获取新上传的文件 */
    getNewFiles() {
      // 从files数组中收集
      const filesFromFilesArray = this.form.files.filter(file => {
        if (!file || file.isExisting) return false;
        return file instanceof File || (file.raw && file.raw instanceof File);
      }).map(file => file instanceof File ? file : file.raw);
        
      // 从fileList数组中收集
      const filesFromFileList = this.form.fileList
        .filter(file => !file.isExisting && file.raw && file.raw instanceof File)
        .map(file => file.raw);
        
      // 合并文件并去重
      const allFiles = [...filesFromFilesArray, ...filesFromFileList];
      const uniqueFiles = new Map();
      
      allFiles.forEach(file => {
        if (file instanceof File) {
          const key = `${file.name}-${file.size}-${file.lastModified || ''}`;
          uniqueFiles.set(key, file);
        }
      });
      
      return Array.from(uniqueFiles.values());
    },
    
    /** 创建表单数据 */
    createFormData(files) {
      const formData = new FormData();
      
      // 添加文件
      files.forEach(file => {
        formData.append('files', file);
      });
      
      // 添加其他参数
      formData.append('scenicAreaId', this.form.scenicAreaId);
      if (this.form.description) {
        formData.append('description', this.form.description);
      }
      
      return formData;
    },
    
    /** 从响应中提取上传的URL */
    extractUploadedUrls(response, files) {
      let urls = [];
      if (response.data && response.data.urls && response.data.urls.length > 0) {
        urls = response.data.urls.map(getFullUrl);
      } else if (Array.isArray(response.data)) {
        response.data.forEach(item => {
          if (item && typeof item === 'object') {
            if (item.picUrl) {
              if (Array.isArray(item.picUrl)) {
                urls = [...urls, ...item.picUrl.map(getFullUrl)];
              } else {
                urls.push(getFullUrl(item.picUrl));
              }
            } else if (item.url) {
              urls.push(getFullUrl(item.url));
            }
          } else if (typeof item === 'string') {
            urls.push(getFullUrl(item));
          }
        });
      } else if (response.picUrl) {
        if (Array.isArray(response.picUrl)) {
          urls = [...response.picUrl.map(getFullUrl)];
        } else {
          urls.push(getFullUrl(response.picUrl));
        }
      }
      if (urls.length === 0 && files.length > 0) {
        files.forEach(file => {
          const tempUrl = `temp_${Date.now()}_${file.name}`;
          urls.push(tempUrl);
        });
      }
      return urls;
    },
    /** 删除按钮操作 */
    async handleDelete(row) {
      try {
        const id = row.id;
        await this.$confirm('是否确认删除该照片？', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        const res = await batchDeleteScenicAreaPics([id]);
        if (res.code === 200) {
          this.$message.success("删除成功");
          this.getList();
        } else {
          this.$message.error(res.message || "删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败');
        }
      }
    },
    /** 批量删除按钮操作 */
    async handleBatchDelete() {
      if (!this.ids.length) {
        this.$message.warning('请选择要删除的照片');
        return;
      }
      
      try {
        await this.$confirm(`确认删除选中的 ${this.ids.length} 张照片吗？`, "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        // 确保ids是纯数字数组
        const idArray = this.ids.map(id => Number(id));
        const res = await batchDeleteScenicAreaPics(idArray);
        if (res.code === 200) {
          this.$message.success("批量删除成功");
          this.getList();
        } else {
          this.$message.error(res.message || "批量删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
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
    /** 处理文件超出限制 */
    handleExceed(files, fileList) {
      this.$message.warning(`当前限制选择 10 个文件，本次选择了 ${files.length} 个文件，共选择了 ${files.length + fileList.length} 个文件`);
    },
    /** 处理图片上传 */
    async handlePicUpload({ file, onSuccess, onError }) {
      try {
        // 检查文件类型和大小
        if (!this.validateImage(file)) {
          onError('文件格式或大小不符合要求');
          return false;
        }
        
        // 为上传的文件创建临时URL以便预览
        if (!file.url) {
          file.url = URL.createObjectURL(file);
        }
        
        // 将文件添加到files数组
        if (!this.form.files) {
          this.form.files = [];
        }
        
        // 标记为新上传的文件
        file.isNew = true;
        
        // 添加当前文件到files数组 - 确保保存原始文件对象
        this.form.files.push(file);
        
        // 如果是修改模式，也需要将文件添加到fileList中以便显示
        if (this.form.id) {
          // 检查是否已经在fileList中
          const existInFileList = this.form.fileList.some(f => 
            f.uid === file.uid || (f.name === file.name && f.size === file.size)
          );
          
          if (!existInFileList) {
            // 添加到fileList，但标记为非已有图片
            const fileListItem = {
              name: file.name,
              size: file.size,
              type: file.type,
              uid: file.uid || Date.now() + Math.random().toString(36).substring(2, 10),
              url: file.url,
              raw: file, // 保存原始文件对象
              status: 'success',
              isExisting: false,
              isNew: true
            };
            this.form.fileList.push(fileListItem);
          }
        }
        
        // 更新上传状态
        this.uploadStatus.total = this.form.files.length;
        
        // 调用成功回调，这将更新文件状态为success
        onSuccess();
        return true;
      } catch (error) {
        this.$message.error('处理图片失败');
        onError(error);
        return false;
      }
    },
    /** 处理图片预览 */
    handlePreview(file) {
      this.previewUrl = file.url || file.response;
      this.previewVisible = true;
    },
    /** 处理图片移除 */
    handleRemove(file, fileList) {
      // 更新文件列表
      this.form.fileList = fileList;
      
      // 如果是修改操作中的已有图片
      if (file.isExisting) {
        // 不需要从files数组中移除，因为已有图片不在files数组中
      } else {
        // 如果是新上传的图片，从files数组中移除
        if (file.uid || file.name) {
          this.form.files = this.form.files.filter(item => {
            // 如果item有uid属性，直接比较uid
            if (file.uid && item.uid) {
              return item.uid !== file.uid;
            }
            // 否则尝试通过名称和大小比较
            return !(item.name === file.name && item.size === file.size);
          });
        }
      }
    },
    /** 处理图片上传错误 */
    handleUploadError(error, file, fileList) {
      this.$message.error(`图片 ${file.name} 上传失败: ${error.message || '未知错误'}`);
      this.uploadStatus.fail++;
    },
    /** 处理文件变化 */
    handleFileChange(file, fileList) {
      // 更新表单中的文件列表
      this.form.fileList = fileList;
      
      // 当文件状态为'success'时，表示文件已经通过handlePicUpload处理完成
      if (file.status === 'success' || file.status === 'ready') {
        // 如果是修改模式，确保新文件被正确标记
        if (this.form.id && file.raw) {
          // 标记为新文件
          const fileIndex = fileList.findIndex(f => 
            f.uid === file.uid || (f.name === file.name && f.size === file.size)
          );
          
          if (fileIndex !== -1) {
            fileList[fileIndex].isNew = true;
            fileList[fileIndex].isExisting = false;
          }
          
          // 确保文件也被添加到files数组中
          const existInFiles = this.form.files.some(f => 
            f.uid === file.uid || (f.name === file.name && f.size === file.size)
          );
          
          if (!existInFiles && file.raw) {
            const newFile = file.raw;
            newFile.isNew = true;
            newFile.isExisting = false; // 明确标记为非已有图片
            this.form.files.push(newFile);
          }
        }
        
        // 重新计算有效的文件数量
        const validFiles = fileList
          .filter(f => f.status === 'success' || f.status === 'ready')
          .map(f => f.raw || f);
      }
    },
    // 处理图片上传
    async handleImageUpload({ file }) {
      try {
        const relativePath = await uploadImage(file);
        this.form.imageUrl = getFullFileUrl(relativePath);
        this.$message.success('图片上传成功');
      } catch (error) {
        console.error('图片上传失败:', error);
        this.$message.error(error.message || '图片上传失败');
      }
    },
    // 获取文件URL
    getFileUrl(relativePath) {
      return getFullFileUrl(relativePath);
    }
  }
};
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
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
.toolbar-row {
  margin-bottom: 10px;
}
.upload-demo {
  width: 100%;
}
.el-upload__tip {
  line-height: 1.2;
  padding-top: 5px;
}
.el-upload--picture-card {
  width: 120px;
  height: 120px;
  line-height: 120px;
}
.el-upload-list--picture-card .el-upload-list__item {
  width: 120px;
  height: 120px;
}
.el-upload-list--picture-card .el-upload-list__item-thumbnail {
  object-fit: cover;
}
/* 图片容器样式 */
.image-container {
  display: flex;
  flex-wrap: nowrap;
  overflow-x: auto;
  padding: 5px 0;
  align-items: center;
  scrollbar-width: thin;
  -ms-overflow-style: none; /* IE and Edge */
  min-height: 90px;
}
.image-container::-webkit-scrollbar {
  height: 6px;
}
.image-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}
.image-container::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 3px;
}
.image-container::-webkit-scrollbar-thumb:hover {
  background: #555;
}

/* 表格中的图片样式 */
.table-image {
  width: 80px;
  height: 80px;
  margin: 0 5px;
  flex-shrink: 0;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}
.table-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
  cursor: pointer;
}
.no-image {
  color: #909399;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 80px;
}

/* 表格整体布局样式 */
.scenic-pic-manager {
  width: 100%;
  overflow-x: hidden;
}
.scenic-pic-manager /deep/ .el-table {
  width: 100%;
  table-layout: fixed;
}
.scenic-pic-manager /deep/ .el-table__body-wrapper {
  overflow-x: hidden;
}
.scenic-pic-manager /deep/ .el-table .cell {
  white-space: nowrap;
  overflow: visible;
}
</style> 