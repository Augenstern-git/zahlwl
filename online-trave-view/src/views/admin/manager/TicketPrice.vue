<template>
  <div>
    <common-manager
      :table-data="ticketList"
      :total="total"
      :loading="loading"
      :query-params="queryParams"
      :empty-text="'暂无'"
      @query="handleQuery"
      @selection-change="handleSelectionChange"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      @update="handleUpdate"
      @delete="handleDelete"
    >
      <!-- 搜索表单 -->
      <template #searchForm>
        <el-form-item label="所属景区">
          <el-select 
            v-model="queryParams.scenicAreaId" 
            placeholder="请选择景区" 
            clearable
            @change="handleQuery"
          >
            <el-option
              v-for="item in scenicAreaOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品标题">
          <el-input v-model="queryParams.ticketType" placeholder="请输入商品标题" clearable @keyup.enter.native="handleQuery" />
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
        <el-table-column label="景区" align="center" prop="scenicName" min-width="120" />
        <el-table-column label="封面图" align="center" width="110">
          <template slot-scope="scope">
            <div class="image-wrapper">
              <el-image 
                class="rounded-image"
                style="width: 80px; height: 50px;"
                :src="formatImageUrl(scope.row.coverImage)" 
                fit="cover"
                v-img-error
                @error="handleImageError">
                <div slot="error" class="image-slot">
                  <el-avatar :size="40" icon="el-icon-picture"></el-avatar>
                </div>
              </el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="商品标题" align="center" prop="ticketType" min-width="120" />
        <el-table-column label="价格(元)" align="center" prop="price" width="100" />
        <el-table-column label="数量" align="center" prop="quantity" width="100" />
        <el-table-column label="商品描述" align="center" prop="description" min-width="150" show-overflow-tooltip />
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
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="所属景区" prop="scenicAreaId">
          <el-select v-model="form.scenicAreaId" placeholder="请选择景区">
            <el-option
              v-for="item in scenicAreaOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品标题" prop="ticketType">
          <el-input v-model="form.ticketType" placeholder="请输入价格类型" />
        </el-form-item>
        <el-form-item label="价格(元)" prop="price">
          <el-input-number v-model="form.price" :precision="2" :step="0.1" :min="0" controls-position="right" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :precision="0" controls-position="right" style="width: 100%;" placeholder="请输入票的可用数量" />
        </el-form-item>
        <el-form-item label="封面图" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            :action="'#'"
            :http-request="handleImageUpload"
            :show-file-list="false"
            :before-upload="beforeImageUpload"
          >
            <img v-if="form.coverImage" :src="formatImageUrl(form.coverImage)" class="avatar" v-img-error @error="handleImageError" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="avatar-tip">建议尺寸：800x400像素，支持jpg、jpeg、png、gif格式</div>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" rows="4" placeholder="请输入价格描述" />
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
import { queryTicketPrices, saveTicketPrice, updateTicketPrice, batchDeleteTicketPrices } from "@/api/ticketPrice";
import { queryScenicAreas } from "@/api/scenicArea";
import CommonManager from '@/views/admin/components/CommonManager.vue';
import { uploadImage, getFullFileUrl } from '@/api/file';
import { formatImageUrl, handleImageError } from '@/utils/imageUtils'

export default {
  name: "TicketPrice",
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
      // 门票列表
      ticketList: [],
      // 景区选项
      scenicAreaOptions: [],
      // 景区数据是否已加载
      scenicAreaLoaded: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        scenicAreaId: null,
        ticketType: null
      },
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '添加门票',
      submitLoading: false,
      // 表单参数
      form: {
        id: null,
        scenicAreaId: null,
        ticketType: '',
        price: 0,
        quantity: 0,
        description: '',
        coverImage: ''
      },
      // 表单校验
      rules: {
        scenicAreaId: [
          { required: true, message: "所属景区不能为空", trigger: "change" }
        ],
        ticketType: [
          { required: true, message: "价格类型不能为空", trigger: "blur" },
          { max: 50, message: "价格类型长度不能超过50个字符", trigger: "blur" }
        ],
        price: [
          { required: true, message: "价格不能为空", trigger: "blur" }
        ],
        quantity: [
          { required: false, type: "number", min: 0, message: "数量必须是非负整数", trigger: "blur" }
        ]
      },
      // 原始数据
      originalData: []
    };
  },
  created() {
    // 先加载景区数据，再加载列表
    this.getScenicAreaOptions().then(() => {
      this.getList();
    });
  },
  methods: {
    /** 查询门票列表 */
    async getList() {
      this.loading = true;
      try {
        const params = {
          ...this.queryParams
        };
        
        
        
        const response = await queryTicketPrices(params);
        
        
        if (response && response.code === 200) {
          // 先保存原始数据
          const rawData = response.data || [];
          this.originalData = Array.isArray(rawData) ? rawData : [];
          
          if (this.originalData.length === 0) {
            this.ticketList = [];
            this.total = 0;
            return;
          }
          
          // 如果没有景区数据，先获取景区数据
          if (this.scenicAreaOptions.length === 0) {
            await this.getScenicAreaOptions();
          }
          
          // 处理数据，添加景区名称
          this.processTicketList(this.originalData);
          
          this.total = response.total || this.originalData.length;
        } else {
          this.$message.error(response?.msg || '获取价格列表失败');
          this.ticketList = [];
          this.total = 0;
        }
      } catch (error) {
        console.error('获取价格列表失败:', error);
        this.$message.error('获取价格列表失败');
        this.ticketList = [];
        this.total = 0;
      } finally {
        this.loading = false;
      }
    },
    
    // 处理门票列表数据
    processTicketList(data) {
      
      
      if (!Array.isArray(data) || data.length === 0) {
        this.ticketList = [];
        return;
      }
      
      // 创建新数组，避免引用问题
      const processedList = data.map(item => {
        if (!item) return null;
        
        const scenicArea = this.scenicAreaOptions.find(option => option && option.id === item.scenicAreaId);
        
        
        return {
          ...item,
          scenicAreaName: scenicArea ? scenicArea.name : '未知景区',
          price: typeof item.price === 'number' ? item.price.toFixed(2) : (parseFloat(item.price) || 0).toFixed(2),
          quantity: typeof item.quantity === 'number' ? item.quantity : 0,
          description: item.description || '暂无描述',
          coverImage: item.coverImage || ''
        };
      }).filter(item => item !== null);
      
      
      this.ticketList = processedList;
    },
    
    /** 获取景区选项 */
    async getScenicAreaOptions() {
      try {
        // 如果已经加载过景区数据，则不再重复请求
        if (this.scenicAreaLoaded && this.scenicAreaOptions.length > 0) {
          return this.scenicAreaOptions;
        }
        
        const response = await queryScenicAreas({});
        
        
        if (response && response.code === 200) {
          const areas = response.data || [];
          this.scenicAreaOptions = Array.isArray(areas) ? areas : [];
          this.scenicAreaLoaded = true;
          
          
          return this.scenicAreaOptions;
        } else {
          this.$message.error(response?.msg || '获取景区列表失败');
          return [];
        }
      } catch (error) {
        console.error('获取景区列表失败:', error);
        this.$message.error('获取景区列表失败');
        return [];
      }
    },
    // 取消按钮
    cancel() {
      this.dialogVisible = false;
    },
    
    // 对话框关闭处理
    handleDialogClose() {
      // 完全重置表单数据
      this.form = {
        id: null,
        scenicAreaId: null,
        ticketType: '',
        price: 0,
        quantity: 0,
        description: '',
        coverImage: ''
      };
      
      // 确保表单验证状态被重置
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.resetFields();
        }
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
        scenicAreaId: null,
        ticketType: null
      };
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
    },
    /** 新增按钮操作 */
    async handleAdd() {
      this.dialogTitle = '添加价格';
      
      // 完全重置表单数据
      this.form = {
        id: null,
        scenicAreaId: null,
        ticketType: '',
        price: 0,
        quantity: 0,
        description: '',
        coverImage: ''
      };
      
      // 确保表单验证状态被重置
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.resetFields();
        }
      });
      
      // 在打开对话框前先加载景区数据
      if (!this.scenicAreaLoaded) {
        await this.getScenicAreaOptions();
      }
      
      this.dialogVisible = true;
    },
    // 检查表单数据与API格式是否匹配
    checkFormData() {
      // 获取表单中的所有字段
      const formFields = Object.keys(this.form);
      
      // 检查表单中是否有必填字段为空
      const emptyFields = formFields.filter(field => {
        // 排除可以为空的字段
        if (field === 'id' || field === 'description' || field === 'coverImage') {
          return false;
        }
        return this.form[field] === null || this.form[field] === '';
      });
      
      return emptyFields.length === 0;
    },
    
    /** 修改按钮操作 */
    async handleUpdate(row) {
      this.dialogTitle = '修改价格';
      
      // 完全重置表单数据
      this.form = {
        id: null,
        scenicAreaId: null,
        ticketType: '',
        price: 0,
        quantity: 0,
        description: '',
        coverImage: ''
      };
      
      // 确保表单验证状态被重置
      this.$nextTick(() => {
        if (this.$refs.form) {
          this.$refs.form.resetFields();
        }
      });
      
      // 在打开对话框前先加载景区数据
      if (!this.scenicAreaLoaded) {
        await this.getScenicAreaOptions();
      }
      
      // 确保有完整的行数据
      if (!row || !row.id) {
        this.$message.error('修改数据不完整');
        return;
      }
      
      // 直接使用当前行数据，不再从原始数据中查找
      // 设置表单数据，确保所有字段都有值
      this.$nextTick(() => {
        this.form = {
          id: row.id,
          scenicAreaId: row.scenicAreaId,
          ticketType: row.ticketType || '',
          price: parseFloat(row.price) || 0,
          quantity: typeof row.quantity === 'number' ? row.quantity : 0,
          description: row.description || '',
          coverImage: row.coverImage || ''
        };
        
        if (this.$refs.form) {
          this.$refs.form.clearValidate();
        }
      });
      
      this.dialogVisible = true;
    },
    
    /** 提交按钮 */
    async submitForm() {
      this.submitLoading = true;
      try {
        // 检查表单数据是否有效
        if (!this.checkFormData()) {
          this.$message.warning('表单数据不完整，请检查');
          this.submitLoading = false;
          return;
        }
        
        const valid = await this.$refs.form.validate();
        if (!valid) {
          this.submitLoading = false;
          return;
        }
        
        // 构建提交数据，确保字段名称与后端API匹配
        const submitData = {
          id: this.form.id,
          scenicAreaId: this.form.scenicAreaId,
          ticketType: this.form.ticketType,
          price: this.form.price,
          quantity: this.form.quantity,
          description: this.form.description || '',
          coverImage: this.form.coverImage || null
        };
        
        if (this.form.id != null) {
          try {
            const res = await updateTicketPrice(submitData);
            if (res.code === 200) {
              this.$message.success("修改成功");
              this.dialogVisible = false;
              
              // 完全重置表单数据
              this.form = {
                id: null,
                scenicAreaId: null,
                ticketType: '',
                price: 0,
                quantity: 0,
                description: '',
                coverImage: ''
              };
              
              // 立即刷新列表以显示最新数据
              await this.getList();
            } else {
              this.$message.error(res.msg || "修改失败");
            }
          } catch (error) {
            this.$message.error('修改失败: ' + (error.message || '未知错误'));
          }
        } else {
          try {
            const res = await saveTicketPrice(submitData);
            if (res.code === 200) {
              this.$message.success("新增成功");
              this.dialogVisible = false;
              
              // 完全重置表单数据
              this.form = {
                id: null,
                scenicAreaId: null,
                ticketType: '',
                price: 0,
                quantity: 0,
                description: '',
                coverImage: ''
              };
              
              // 立即刷新列表以显示最新数据
              await this.getList();
            } else {
              this.$message.error(res.msg || "新增失败");
            }
          } catch (error) {
            this.$message.error('新增失败: ' + (error.message || '未知错误'));
          }
        }
      } catch (error) {
        this.$message.error(this.form.id ? '修改失败' : '新增失败');
      } finally {
        this.submitLoading = false;
      }
    },
    /** 删除按钮操作 */
    async handleDelete(row) {
      try {
        const id = row.id;
        await this.$confirm('是否确认删除该票价？', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        // 使用批量删除接口，传递id数组
        const res = await batchDeleteTicketPrices([id]);
        if (res.code === 200) {
          this.$message.success("删除成功");
          this.getList();
        } else {
          this.$message.error(res.msg || "删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除票价失败:', error);
          this.$message.error('删除失败');
        }
      }
    },
    /** 批量删除按钮操作 */
    async handleBatchDelete() {
      if (!this.ids.length) {
        this.$message.warning('请选择要删除的票价');
        return;
      }
      
      try {
        await this.$confirm(`确认删除选中的 ${this.ids.length} 条票价吗？`, "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        });
        
        const res = await batchDeleteTicketPrices(this.ids);
        if (res.code === 200) {
          this.$message.success("批量删除成功");
          this.getList();
        } else {
          this.$message.error(res.msg || "批量删除失败");
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除票价失败:', error);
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
    // 处理图片上传
    async handleImageUpload({ file }) {
      try {
        const response = await uploadImage(file);
        if (response && response.code === 200) {
          this.form.coverImage = response.data;
          this.$message.success('图片上传成功');
        } else {
          this.$message.error(response.msg || '图片上传失败');
        }
      } catch (error) {
        console.error('图片上传失败:', error);
        this.$message.error(error.message || '图片上传失败');
      }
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
.dialog-footer {
  text-align: right;
}
.toolbar-row {
  margin-bottom: 5px;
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
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}
.avatar {
  width: 100px;
  height: 100px;
  display: block;
}
.image-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
}
.rounded-image {
  border-radius: 4px;
  overflow: hidden;
}
</style> 