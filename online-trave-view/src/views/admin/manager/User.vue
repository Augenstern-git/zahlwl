<template>
  <!-- CommonManager组件属性和事件说明 
    :table-data="userList"      - 表格数据列表
    :total="total"              - 数据总条数，用于分页
    :loading="loading"          - 加载状态
    :query-params="queryParams" - 查询参数对象
    :form="form"                - 表单对象，用于新增和编辑
    :rules="rules"              - 表单验证规则
    :form-fields="userFields"   - 表单字段配置
    :action="currentAction"     - 当前操作类型：add或edit
    @query="handleQuery"        - 查询按钮点击事件
    @selection-change="handleSelectionChange" - 表格多选框选择变化事件
    @size-change="handleSizeChange"           - 分页每页条数变化事件
    @current-change="handleCurrentChange"     - 分页当前页变化事件
    @submit="submitForm"        - 表单提交事件
    @cancel="cancel"            - 表单取消事件
    @add="handleAdd"            - 新增按钮点击事件
    @update="handleUpdate"      - 修改按钮点击事件
    @delete="handleDelete"      - 删除按钮点击事件
  -->
  <div>
    <common-manager
      ref="commonManager"
      :table-data="userList"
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
        <el-form-item label="用户名称" prop="userName">
          <el-input v-model="queryParams.userName" placeholder="请输入用户名称" clearable size="small" @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="手机号码" prop="userAccount">
          <el-input v-model="queryParams.userAccount" placeholder="请输入手机号码" clearable size="small" @keyup.enter.native="handleQuery" />
        </el-form-item>
        <el-form-item label="角色" prop="userRole">
          <el-select v-model="queryParams.userRole" placeholder="请选择角色" clearable size="small" @change="handleQuery" @clear="handleClearRole">
            <el-option label="管理员" :value="0" />
            <el-option label="用户" :value="1" />
            <el-option label="商家" :value="2" />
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
        <el-table-column label="头像" prop="userAvatar" width="100" align="center">
          <template slot-scope="scope">
            <el-image 
              v-if="scope.row.userAvatar" 
              :src="formatImageUrl(scope.row.userAvatar)" 
              :preview-src-list="[formatImageUrl(scope.row.userAvatar)]"
              style="width: 50px; height: 50px; border-radius: 50%;"
              fit="cover"
              v-img-error
              @error="handleImageError"
            />
            <el-avatar v-else :size="50" icon="el-icon-user-solid"></el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="账号" prop="userAccount" min-width="120" align="center">
          <template slot-scope="scope">
            {{ scope.row.userAccount || '暂无' }}
          </template>
        </el-table-column>
        <el-table-column label="用户名" prop="userName" min-width="100" align="center">
          <template slot-scope="scope">
            {{ scope.row.userName || '暂无' }}
          </template>
        </el-table-column>
        <el-table-column label="邮箱" prop="userEmail" min-width="200" align="center">
          <template slot-scope="scope">
            {{ scope.row.userEmail || '暂无' }}
          </template>
        </el-table-column>
        <el-table-column label="角色" prop="userRole" width="90" align="center">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.userRole === 0" type="danger" effect="dark">管理员</el-tag>
            <el-tag v-else-if="scope.row.userRole === 1" type="success" effect="dark">用户</el-tag>
            <el-tag v-else-if="scope.row.userRole === 2" type="warning" effect="dark">商家</el-tag>
            <el-tag v-else type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="禁用登录" prop="isLogin" width="100" align="center">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.isLogin ? '当前允许登录，点击禁用' : '当前禁止登录，点击启用'" placement="top">
              <el-switch
                v-model="scope.row.isLogin"
                :active-value="false"
                :inactive-value="true"
                active-color="#ff4949"
                inactive-color="#13ce66"
                @change="handleLoginSwitch(scope.row)"
              />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="禁用评论" prop="isWord" width="100" align="center">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.isWord ? '当前禁止评论，点击启用' : '当前允许评论，点击禁用'" placement="top">
              <el-switch
                v-model="scope.row.isWord"
                :active-value="true"
                :inactive-value="false"
                active-color="#ff4949"
                inactive-color="#13ce66"
                @change="handleWordSwitch(scope.row)"
              />
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" min-width="200" align="center">
          <template slot-scope="scope">
            <span>{{ scope.row.createTime || '暂无' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="修改时间" prop="updateTime" min-width="200" align="center">
          <template slot-scope="scope">
            <span>{{ scope.row.updateTime || '暂无' }}</span>
          </template>
        </el-table-column>
      </template>
    </common-manager>

    <!-- 添加/修改对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      append-to-body
      @close="cancel"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="" class="avatar-form-item">
          <el-upload
            class="avatar-uploader"
            :action="'#'"
            :http-request="handleAvatarUpload"
            :show-file-list="false"
          >
            <img
              v-if="form.userAvatar"
              :src="formatImageUrl(form.userAvatar)"
              class="avatar"
              v-img-error
              @error="handleImageError"
            />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
          <div class="avatar-tip">
            建议尺寸：178x178像素，支持jpg、jpeg、png、gif格式
          </div>
        </el-form-item>
        <el-form-item label="账号" prop="userAccount">
          <el-input v-model="form.userAccount" placeholder="请输入手机号" :disabled="currentAction === 'edit'" />
        </el-form-item>
        <el-form-item label="用户名" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="userPwd" v-if="currentAction === 'add'">
          <el-input v-model="form.userPwd" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="userRole">
          <el-select v-model="form.userRole" placeholder="请选择角色">
            <el-option label="管理员" :value="0" />
            <el-option label="用户" :value="1" />
            <el-option label="商家" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱" prop="userEmail">
          <el-input v-model="form.userEmail" placeholder="请输入邮箱" />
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
import { queryUserList, getUserDetail, insertUser, updateUser, deleteUser, batchDeleteUsers, updateLoginStatus, updateWordStatus } from "@/api/user";
import CommonManager from '@/views/admin/components/CommonManager.vue';
import { handleImageUpload } from '@/utils/fileUpload';
import { formatImageUrl, handleImageError } from '@/utils/imageUtils';
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: "User",
  components: {
    CommonManager
  },
  data() {
    return {
      loading: true, // 遮罩层
      total: 0,  // 总条数
      userList: [],// 用户表格数据
      ids: [],  // 选中数组
      single: true,   // 非单个禁用
      multiple: true,  // 非多个禁用
      queryParams: {  // 查询参数
        pageNum: 1,
        pageSize: 5,
        userAccount: undefined,
        userName: undefined,
        userEmail: undefined,
        userRole: undefined,
      },
      // 弹窗相关
      dialogVisible: false,
      dialogTitle: '添加用户',
      submitLoading: false,
      // 表单参数
      form: {
        id: undefined,
        userAccount: undefined,
        userName: undefined,
        userPwd: undefined,
        userEmail: undefined,
        userAvatar: undefined,
        userRole: undefined,
        isLogin: false,
        isWord: false
      },
      // 表单校验
      rules: {
        userAccount: [
          { required: true, message: "账号不能为空", trigger: "blur" }
        ],
        userName: [
          { required: true, message: "用户名称不能为空", trigger: "blur" },
          { min: 2, max: 20, message: "长度在 2 到 20 个字符", trigger: "blur" }
        ],
        userPwd: [
          { required: true, message: "用户密码不能为空", trigger: "blur" },
          { min: 6, message: "密码长度不能小于6位", trigger: "blur" },
          { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/, message: "密码必须包含字母和数字", trigger: "blur" }
        ],
        userEmail: [
          { type: "email", message: "请输入正确的邮箱地址", trigger: ["blur", "change"] }
        ],
        userRole: [
          { required: true, message: "角色不能为空", trigger: "change" }
        ]
      },
      currentAction: 'add'
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询用户列表 */
    getList() {
      this.loading = true;
      const params = {
        ...this.queryParams,
        current: this.queryParams.pageNum,
        size: this.queryParams.pageSize
      };
      queryUserList(params)
        .then(response => {
          if (response.code === 200) {
            this.userList = response.data;
            this.total = response.total;
          } else {
            this.$message.error(response.msg || '获取用户列表失败');
          }
        })
        .catch(() => {
          this.$message.error('获取用户列表失败');
        })
        .finally(() => {
          this.loading = false;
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
        id: undefined,
        userAccount: undefined,
        userName: undefined,
        userPwd: undefined,
        userEmail: undefined,
        userAvatar: undefined,
        userRole: undefined,
        isLogin: false,
        isWord: false
      };
      if (this.$refs && this.$refs.form) this.$refs.form.resetFields();
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.currentAction = 'add';
      this.dialogTitle = '添加用户';
      this.reset();
      this.dialogVisible = true;
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.currentAction = 'edit';
      this.dialogTitle = '修改用户';
      this.reset();
      const id = row.id || this.ids[0];
      getUserDetail(id)
        .then(response => {
          this.form = response.data;
          this.dialogVisible = true;
        })
        .catch(() => {
          this.$message.error('获取用户详情失败');
        });
    },
    /** 提交按钮 */
    submitForm() {
      this.submitLoading = true;
      this.$refs.form.validate((valid) => {
        if (valid) {
          const action = this.form.id != null ? updateUser : insertUser;
          action(this.form)
            .then(response => {
              this.$message.success(this.form.id != null ? "修改成功" : "新增成功");
              this.dialogVisible = false;
              this.getList();
            })
            .catch(() => {
              this.$message.error(this.form.id != null ? "修改失败" : "新增失败");
            })
            .finally(() => {
              this.submitLoading = false;
            });
        } else {
          this.submitLoading = false;
        }
      });
    },
    /** 删除按钮操作 */
    async handleDelete(row) {
      // 如果传入了行数据，直接删除该行
      if (row && row.id) {
        try {
          await this.$confirm(`是否确认删除用户"${row.userName || row.userAccount}"？`, "警告", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning"
          })
          const res = await deleteUser(row.id);
          if (res.code === 200) {
            this.getList();
            this.$message.success("删除成功");
          } else {
            this.$message.error(res.msg || '删除失败');
          }
        } catch (error) {
          if (error !== 'cancel') {
            console.error('删除用户失败:', error)
          }
        }
      }
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('system/user/export', {
        ...this.queryParams
      }, `user_${new Date().getTime()}.xlsx`);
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
    handleLoginSwitch(row) {
      updateLoginStatus(row.id, row.isLogin)
        .then(() => {
          if (row.isLogin) {
            this.$message({
              message: '用户登录权限已启用',
              type: 'success'
            });
          } else {
            this.$message({
              message: '用户登录权限已禁用',
              type: 'error'
            });
          }
        })
        .catch(() => {
          // 如果失败，回滚状态
          row.isLogin = !row.isLogin;
          this.$message.error('登录状态更新失败');
        });
    },
    handleWordSwitch(row) {
      updateWordStatus(row.id, row.isWord)
        .then(() => {
          if (row.isWord) {
            this.$message({
              message: '用户评论权限已禁用',
              type: 'error'
            });
          } else {
            this.$message({
              message: '用户评论权限已启用',
              type: 'success'
            });
          }
        })
        .catch(() => {
          // 如果失败，回滚状态
          row.isWord = !row.isWord;
          this.$message.error('评论状态更新失败');
        });
    },
    handleClearRole() {
      this.queryParams.userRole = undefined;
      this.handleQuery();
    },
    async handleAvatarUpload({ file }) {
      try {
        const imageUrl = await handleImageUpload(file);
        if (imageUrl) {
          this.form.userAvatar = imageUrl;
          this.$message.success('头像上传成功');
        }
      } catch (error) {
        console.error('头像上传失败:', error);
      }
    },
    /** 批量删除按钮操作 */
    async handleBatchDelete() {
      if (!this.ids.length) {
        this.$message.warning('请选择要删除的用户')
        return
      }
      const confirmMsg = this.ids.length === 1
        ? `是否确认删除用户编号为"${this.ids[0]}"的数据项？`
        : `是否确认删除选中的${this.ids.length}个用户？`;
      try {
        await this.$confirm(confirmMsg, "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        })
        const res = await batchDeleteUsers(this.ids);
        if (res.code === 200) {
          this.getList();
          this.$message.success(this.ids.length === 1 ? "删除成功" : "批量删除成功");
        } else {
          this.$message.error(res.msg || '删除失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除用户失败:', error)
        }
      }
    },
    // 获取图片URL
    formatImageUrl(filePath) {
      return formatImageUrl(filePath);
    },
    // 处理图片加载错误
    handleImageError(event) {
      handleImageError(event);
    },
  }
};
</script>

<style scoped>
.avatar-uploader {
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.avatar-uploader:hover {
  border-color: #409eff;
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
  color: #909399;
  margin-top: 5px;
  margin-bottom: 20px;
  text-align: center;
}

.dialog-footer {
  text-align: right;
}

/* 控制表单宽度 */
.custom-form {
  width: 90%;
  max-width: 450px;
  margin: 0 auto;
}

.avatar-form-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.avatar-form-item /deep/ .el-form-item__content {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-left: 0 !important;
}
</style>