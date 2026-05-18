<template>
  <div>
    <!-- 个人信息对话框 -->
    <el-dialog
      title="个人信息"
      :visible.sync="profileDialogVisible"
      width="500px"
      @close="handleProfileDialogClose"
      :close-on-click-modal="false"
    >
      <el-form
        :model="profileForm"
        label-width="80px"
        :rules="profileRules"
        ref="profileFormRef"
        size="medium"
      >
        <el-upload
          class="avatar-uploader"
          :action="'#'"
          :http-request="handleAvatarUpload"
          :show-file-list="false"
        >
          <img
            v-if="profileForm.userAvatar"
            :src="formatImageUrl(profileForm.userAvatar)"
            class="avatar"
            v-img-error
            @error="handleImageError"
          />
          <i v-else class="el-icon-plus avatar-uploader-icon"></i>
        </el-upload>

        <div class="avatar-tip">
          建议尺寸：200x200像素，支持jpg、jpeg、png、gif格式
        </div>
        <el-form-item label="账号" prop="userAccount">
          <el-input v-model="profileForm.userAccount" disabled></el-input>
        </el-form-item>
        <el-form-item label="用户名" prop="userName">
          <el-input
            v-model="profileForm.userName"
            placeholder="请输入用户昵称"
          ></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="userEmail">
          <el-input
            v-model="profileForm.userEmail"
            placeholder="请输入邮箱"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="profileDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveProfile" :loading="saveLoading"
          >确 定</el-button
        >
      </div>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog
      title="修改密码"
      :visible.sync="passwordDialogVisible"
      width="500px"
      @close="handlePasswordDialogClose"
      :close-on-click-modal="false"
    >
      <el-form
        :model="passwordForm"
        label-width="100px"
        :rules="passwordRules"
        ref="passwordFormRef"
        size="medium"
      >
        <el-form-item label="新密码" prop="newPwd">
          <el-input
            v-model="passwordForm.newPwd"
            type="password"
            show-password
            placeholder="请输入新密码"
          ></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPwd">
          <el-input
            v-model="passwordForm.confirmPwd"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="passwordDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="savePassword" :loading="saveLoading"
          >确 定</el-button
        >
      </div>
    </el-dialog>
  </div>
</template>

<script>
// 导入所需的依赖
import { mapState } from 'vuex'  // Vuex状态管理
import { updateUserProfile, updatePassword } from '@/api/user'  // 用户相关API
import { handleImageUpload } from '@/utils/fileUpload'  // 统一文件上传工具
import { formatImageUrl, handleImageError } from '@/utils/imageUtils'  // 导入图片工具
import { DEFAULT_IMAGE_URL } from '@/utils/constants'  // 导入默认图片
import CryptoJS from 'crypto-js'  // 加密库

export default {
  name: 'UserProfile',
  // 组件属性定义
  props: {
    profileVisible: {
      type: Boolean,
      default: false
    },
    passwordVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    // 密码确认验证器
    const validateConfirmPassword = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入新密码'))
      } else if (value !== this.passwordForm.newPwd) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }

    return {
      // 对话框显示状态
      profileDialogVisible: false,
      passwordDialogVisible: false,
      // 个人信息表单数据
      profileForm: {
        id: '',
        userName: '',
        userAccount: '',
        userEmail: '',
        userAvatar: ''
      },
      // 个人信息表单验证规则
      profileRules: {
        userName: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
        ],
        userEmail: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ]
      },
      // 密码修改表单数据
      passwordForm: {
        newPwd: '',
        confirmPwd: ''
      },
      // 密码修改表单验证规则
      passwordRules: {
        newPwd: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能小于6位', trigger: 'blur' },
          { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/, message: '密码必须包含字母和数字', trigger: 'blur' }
        ],
        confirmPwd: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      saveLoading: false  // 保存按钮加载状态
    }
  },
  // 计算属性
  computed: {
    ...mapState({
      userInfo: state => state.user  // 从Vuex获取用户信息
    })
  },
  // 监听器
  watch: {
    // 监听个人信息对话框显示状态
    profileVisible(val) {
      this.profileDialogVisible = val
      if (val) {
        this.initForm()
      }
    },
    // 监听密码修改对话框显示状态
    passwordVisible(val) {
      this.passwordDialogVisible = val
      if (val) {
        this.showPasswordDialog()
      }
    },
    // 监听个人信息对话框关闭
    profileDialogVisible(val) {
      if (!val) {
        this.$emit('update:profileVisible', false)
      }
    },
    // 监听密码修改对话框关闭
    passwordDialogVisible(val) {
      if (!val) {
        this.$emit('update:passwordVisible', false)
      }
    }
  },
  methods: {
    // 初始化个人信息表单
    initForm() {
      this.profileForm = {
        id: this.userInfo.id || '',
        userName: this.userInfo.userName || '',
        userAccount: this.userInfo.userAccount || '',
        userEmail: this.userInfo.userEmail || '',
        userAvatar: this.userInfo.userAvatar || ''
      }
    },
    // 处理个人信息对话框关闭
    handleProfileDialogClose() {
      this.$refs.profileFormRef?.resetFields()
    },
    // 保存个人信息
    async saveProfile() {
      try {
        // 验证表单数据
        await this.$refs.profileFormRef.validate()
        // 设置加载状态
        this.saveLoading = true
        // 调用更新用户信息API
        const res = await updateUserProfile(this.profileForm)
        if (res.code === 200) {
          // 更新成功后，同步更新Vuex中的用户信息
          this.$store.commit('SET_USER_INFO', this.profileForm)
          // 显示成功提示
          this.$message.success('个人信息更新成功')
          // 关闭对话框
          this.profileDialogVisible = false
        } else {
          this.$message.error(res.msg || '更新失败')
        }
      } catch (error) {
        // 错误处理
        if (error.message) {
          this.$message.error(error.message)
        }
      } finally {
        // 重置加载状态
        this.saveLoading = false
      }
    },
    // 处理头像上传
    async handleAvatarUpload({ file }) {
      try {
        const imageUrl = await handleImageUpload(file);
        if (imageUrl) {
          this.profileForm.userAvatar = imageUrl;
          this.$message.success('头像上传成功');
        }
      } catch (error) {
        console.error('头像上传失败:', error);
      }
    },
    // 获取文件URL
    formatImageUrl(filePath) {
      return formatImageUrl(filePath);
    },
    // 处理图片加载错误
    handleImageError(event) {
      handleImageError(event);
    },
    // 密码修改相关方法
    // 显示密码修改对话框
    showPasswordDialog() {
      this.passwordForm = {
        newPwd: '',
        confirmPwd: ''
      }
    },
    // 处理密码修改对话框关闭
    handlePasswordDialogClose() {
      this.$refs.passwordFormRef?.resetFields()
    },
    // 密码加密方法
    encryptPassword(password) {
      const md5Password = CryptoJS.MD5(password).toString()
      return CryptoJS.AES.encrypt(md5Password, process.env.VUE_APP_AES_KEY).toString()
    },
    // 保存新密码
    async savePassword() {
      try {
        const valid = await this.$refs.passwordFormRef.validate()
        if (!valid) return

        this.saveLoading = true
        const res = await updatePassword({
          newPwd: this.passwordForm.newPwd
        })
        
        if (res.code === 200) {
          this.$message.success('密码修改成功，请重新登录')
          // 清除用户信息
          this.$store.commit('CLEAR_USER')
          // 清除本地存储
          localStorage.removeItem('online-travel-vuex')
          // 跳转到登录页
          this.$router.push('/login')
        } else {
          this.$message.error(res.msg || '密码修改失败')
        }
      } catch (error) {
        console.error('修改密码失败:', error)
        this.$message.error('修改失败，请重试')
      } finally {
        this.saveLoading = false
      }
    },
    handleCancel() {
      this.$emit('update:profileVisible', false)
    }
  }
}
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

:deep(.el-dialog) {
  border-radius: 8px;
}

:deep(.el-dialog__header) {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

:deep(.el-dialog__body) {
  padding: 30px 20px;
}

:deep(.el-dialog__footer) {
  padding: 20px;
  border-top: 1px solid #ebeef5;
}
</style> 