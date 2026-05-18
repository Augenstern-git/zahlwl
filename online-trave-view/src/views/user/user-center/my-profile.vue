<template>
  <div class="my-profile">
    <!-- 恢复页面头部标题 -->
    <page-header title="我的信息"></page-header>

    <div class="content-container">
      <div class="profile-content">
        <el-card class="profile-card">
          <div class="avatar-container">
            <div class="avatar-wrapper">
              <img
                :src="avatarUrl"
                class="user-avatar"
                :style="{
                  width: isMobile ? '80px' : '100px',
                  height: isMobile ? '80px' : '100px',
                }"
                @error="handleAvatarError"
              />
            </div>
            <el-upload
              class="avatar-uploader"
              action=""
              :http-request="uploadAvatar"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
            >
              <el-button size="small" type="primary" plain>更换头像</el-button>
            </el-upload>
            <div class="avatar-tip">
              支持jpg、jpeg、png格式，文件大小不超过10MB
            </div>
          </div>

          <el-form
            ref="profileForm"
            :model="userInfo"
            :rules="rules"
            label-width="100px"
            class="profile-form"
          >
            <el-form-item label="账号/手机号" prop="userAccount">
              <el-input v-model="userInfo.userAccount" disabled></el-input>
            </el-form-item>

            <el-form-item label="用户昵称" prop="userName">
              <el-input
                v-model="userInfo.userName"
                placeholder="请输入昵称"
              ></el-input>
            </el-form-item>

            <el-form-item label="电子邮箱" prop="userEmail">
              <el-input
                v-model="userInfo.userEmail"
                placeholder="请输入电子邮箱"
              ></el-input>
            </el-form-item>

            <el-form-item label="创建时间">
              <el-input v-model="userInfo.createTime" disabled></el-input>
            </el-form-item>

            <el-form-item>
              <div class="form-buttons">
                <el-button
                  type="primary"
                  @click="submitForm"
                  :loading="submitting"
                  >保存修改</el-button
                >
                <el-button @click="resetForm">重置</el-button>
              </div>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="security-card">
          <div slot="header" class="clearfix">
            <span>账号安全</span>
          </div>
          <div class="security-item">
            <div class="security-info">
              <div class="security-title">修改密码</div>
              <div class="security-desc">定期修改密码可以保护账号安全</div>
            </div>
            <el-button
              size="small"
              type="primary"
              plain
              @click="showChangePasswordDialog"
              >修改</el-button
            >
          </div>

          <!-- 添加退出登录选项 -->
          <div class="security-item">
            <div class="security-info">
              <div class="security-title">退出登录</div>
              <div class="security-desc">退出当前账号并返回登录页面</div>
            </div>
            <el-button size="small" type="danger" plain @click="handleLogout"
              >退出</el-button
            >
          </div>
        </el-card>
      </div>
    </div>

    <!-- 修改密码对话框 -->
    <el-dialog
      title="修改密码"
      :visible.sync="passwordDialogVisible"
      :width="isMobile ? '90%' : '500px'"
      class="password-dialog"
    >
      <el-form
        ref="passwordForm"
        :model="passwordForm"
        :rules="passwordRules"
        :label-width="isMobile ? '80px' : '100px'"
      >
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            type="password"
            v-model="passwordForm.newPassword"
            placeholder="请输入新密码"
            show-password
          ></el-input>
          <div class="password-tip">密码必须包含字母和数字，长度不少于6位</div>
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            type="password"
            v-model="passwordForm.confirmPassword"
            placeholder="请再次输入新密码"
            show-password
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="passwordDialogVisible = false" size="small"
          >取消</el-button
        >
        <el-button
          type="primary"
          @click="changePassword"
          :loading="changingPassword"
          size="small"
          >确认修改</el-button
        >
      </span>
    </el-dialog>

    <!-- 退出确认对话框 -->
    <el-dialog
      title="退出确认"
      :visible.sync="logoutDialogVisible"
      :width="isMobile ? '90%' : '400px'"
    >
      <span>确定要退出登录吗？</span>
      <span slot="footer" class="dialog-footer">
        <el-button @click="logoutDialogVisible = false" size="small"
          >取消</el-button
        >
        <el-button type="danger" @click="confirmLogout" size="small"
          >确定退出</el-button
        >
      </span>
    </el-dialog>
  </div>
</template>

<script>
import PageHeader from "@/views/user/components/PageHeader.vue";
import { uploadImage, getFullFileUrl } from "@/api/file";
import { mapActions, mapState, mapGetters } from "vuex";
import { updateUserProfile, updatePassword } from "@/api/user";
import CryptoJS from "crypto-js"; // 导入加密库
import { DEFAULT_IMAGE_URL } from '@/utils/constants';

export default {
  name: "MyProfile",
  components: {
    PageHeader,
  },
  data() {
    // 确认密码验证
    const validateConfirmPassword = (rule, value, callback) => {
      if (value === "") {
        callback(new Error("请再次输入新密码"));
      } else if (value !== this.passwordForm.newPassword) {
        callback(new Error("两次输入的密码不一致"));
      } else {
        callback();
      }
    };

    return {
      // 用户信息
      userInfo: {
        // 不再需要bio字段
      },
      // 默认头像
      defaultAvatar: DEFAULT_IMAGE_URL,
      // 表单验证规则
      rules: {
        userName: [
          { required: true, message: "请输入昵称", trigger: "blur" },
          { max: 20, message: "昵称长度不能超过20个字符", trigger: "blur" },
        ],
        userEmail: [
          {
            type: "email",
            message: "请输入正确的电子邮箱地址",
            trigger: "blur",
          },
        ],
      },
      // 提交状态
      submitting: false,

      // 密码修改对话框
      passwordDialogVisible: false,
      // 密码表单
      passwordForm: {
        newPassword: "",
        confirmPassword: "",
      },
      // 密码表单验证规则
      passwordRules: {
        newPassword: [
          { required: true, message: "请输入新密码", trigger: "blur" },
          { min: 6, message: "密码长度不能少于6个字符", trigger: "blur" },
          {
            pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/,
            message: "密码必须包含字母和数字",
            trigger: "blur",
          },
        ],
        confirmPassword: [
          { required: true, message: "请再次输入新密码", trigger: "blur" },
          { validator: validateConfirmPassword, trigger: "blur" },
        ],
      },
      // 修改密码状态
      changingPassword: false,

      // 退出登录对话框
      logoutDialogVisible: false,

      // 是否为移动端
      isMobile: false,
    };
  },
  computed: {
    ...mapState({
      userData: (state) => state.user,
    }),
    ...mapGetters(["isLoggedIn"]),

    // 计算头像URL
    avatarUrl() {
      return this.userInfo.userAvatar || this.defaultAvatar;
    },

    // 获取显示用户昵称，如果没有则使用默认值
    displayUserName() {
      return (
        this.userInfo.userName || `用户${this.userInfo.userAccount?.slice(-4)}`
      );
    },
  },
  created() {
    // 从Vuex获取已有的用户信息，不再调用API
    this.initUserInfo();

    // 检测是否为移动端
    this.checkMobile();

    // 监听窗口大小变化
    window.addEventListener("resize", this.checkMobile);
  },
  beforeDestroy() {
    // 移除事件监听
    window.removeEventListener("resize", this.checkMobile);
  },
  methods: {
    ...mapActions(["logout"]),

    // 检测是否为移动端
    checkMobile() {
      this.isMobile = window.innerWidth <= 768;
    },

    // 初始化用户信息（从Vuex获取）
    initUserInfo() {
      // 直接从Vuex获取用户信息，不调用API
      const userData = this.userData;

      // 设置默认用户昵称
      let userName = userData.userName;
      if (!userName && userData.userAccount) {
        userName = `用户${userData.userAccount.slice(-4)}`;
      }

      this.userInfo = {
        ...this.userInfo,
        ...userData,
        userName: userName,
      };
    },

    // 获取最新用户信息（仅在需要时调用）
    async refreshUserInfo() {
      try {
        // 从Vuex获取用户信息
        const userData = await this.$store.dispatch("getUserInfo");

        if (userData) {
          // 将Vuex中的用户信息合并到本地userInfo
          this.userInfo = {
            ...this.userInfo,
            ...userData,
          };

          // 强制刷新视图
          this.$forceUpdate();
        }
      } catch (error) {
        console.error("刷新用户信息失败:", error);
      }
    },

    // 上传头像前的验证
    beforeAvatarUpload(file) {
      const isImage = file.type.startsWith("image/");
      const isLt10M = file.size / 1024 / 1024 < 10;

      if (!isImage) {
        this.$message.error("上传头像图片只能是图片格式!");
      }
      if (!isLt10M) {
        this.$message.error("上传头像图片大小不能超过 10MB!");
      }

      return isImage && isLt10M;
    },

    // 处理头像加载错误
    handleAvatarError(e) {
      e.target.src = this.defaultAvatar;
    },

    // 上传头像
    uploadAvatar(options) {
      const file = options.file;
      uploadImage(file)
        .then((response) => {
          console.log("上传头像响应:", response);
          if (response && response.code === 200 && response.data) {
            console.log("头像上传成功，返回数据:", response.data);

            // 直接使用返回的完整URL
            const avatarUrl = response.data;

            // 更新本地状态
            this.userInfo.userAvatar = avatarUrl;

            // 更新Vuex状态
            this.$store.commit("SET_USER_INFO", { userAvatar: avatarUrl });

            // 通知用户上传成功，并提示需要点击保存修改按钮
            this.$message({
              message: '头像上传成功，请点击"保存修改"按钮保存更改',
              type: "success",
              duration: 5000,
            });

            // 强制刷新页面上的头像显示
            this.$forceUpdate();
          } else {
            this.$message.error("头像上传失败");
          }
        })
        .catch((error) => {
          console.error("头像上传失败:", error);
          this.$message.error("头像上传失败");
        });
    },

    // 提交表单
    submitForm() {
      this.$refs.profileForm.validate((valid) => {
        if (valid) {
          this.submitting = true;

          // 如果用户没有输入昵称，使用默认昵称
          if (!this.userInfo.userName && this.userInfo.userAccount) {
            this.userInfo.userName = `用户${this.userInfo.userAccount.slice(
              -4
            )}`;
          }

          // 准备要更新的用户数据
          const userData = {
            id: this.userInfo.id,
            userName: this.userInfo.userName,
            userEmail: this.userInfo.userEmail,
            userAvatar: this.userInfo.userAvatar,
          };

          console.log("提交用户数据:", userData);

          // 调用更新用户信息API
          updateUserProfile(userData)
            .then((response) => {
              console.log("更新用户信息响应:", response);
              if (response && response.code === 200) {
                console.log("更新用户信息成功:", response);

                // 更新Vuex中的用户信息
                this.$store.commit("SET_USER_INFO", userData);

                // 修改成功后刷新用户信息
                this.refreshUserInfo();

                this.$message.success("个人信息保存成功");

                // 强制刷新页面，确保头像更新
                window.location.reload();
              } else {
                console.error("更新用户信息失败:", response);
                this.$message.error(response.msg || "个人信息保存失败");
              }
            })
            .catch((error) => {
              console.error("更新用户信息失败:", error);
              this.$message.error("个人信息保存失败");
            })
            .finally(() => {
              this.submitting = false;
            });
        } else {
          return false;
        }
      });
    },

    // 重置表单
    resetForm() {
      this.$refs.profileForm.resetFields();
      this.initUserInfo(); // 使用本地数据重置，不再调用API
    },

    // 显示修改密码对话框
    showChangePasswordDialog() {
      this.passwordDialogVisible = true;
      // 清空表单
      if (this.$refs.passwordForm) {
        this.$refs.passwordForm.resetFields();
      }
      this.passwordForm = {
        newPassword: "",
        confirmPassword: "",
      };
    },

    // 修改密码
    changePassword() {
      this.$refs.passwordForm.validate((valid) => {
        if (valid) {
          this.changingPassword = true;

          // 准备密码修改数据
          const passwordData = {
            newPwd: this.passwordForm.newPassword,
          };

          // 调用修改密码API
          updatePassword(passwordData)
            .then((response) => {
              if (response && response.code === 200) {
                this.$message.success("密码修改成功，请重新登录");

                // 清除用户信息
                this.$store.commit("CLEAR_USER");

                // 清除本地存储
                localStorage.removeItem("token");
                localStorage.removeItem("online-travel-vuex");

                // 跳转到登录页
                this.$router.push("/login");
              } else {
                this.$message.error(response.msg || "密码修改失败");
              }
            })
            .catch((error) => {
              console.error("修改密码失败:", error);
              this.$message.error("密码修改失败");
            })
            .finally(() => {
              this.changingPassword = false;
            });
        } else {
          return false;
        }
      });
    },

    // 处理退出登录
    handleLogout() {
      this.logoutDialogVisible = true;
    },

    // 确认退出登录
    confirmLogout() {
      // 调用Vuex的logout action清除用户信息
      this.logout();

      // 清除localStorage中的其他信息
      localStorage.removeItem("token");

      // 显示退出成功提示
      this.$message.success("退出登录成功");

      // 关闭对话框
      this.logoutDialogVisible = false;

      // 跳转到登录页
      this.$router.push("/login");
    },
  },
};
</script>

<style scoped>
.my-profile {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-content {
  width: 100%;
}

.profile-card {
  margin-bottom: 20px;
}

.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.avatar-wrapper {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.avatar-uploader {
  margin-top: 15px;
}

.profile-form {
  max-width: 600px;
  margin: 0 auto;
}

.security-card {
  margin-top: 20px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.security-item:last-child {
  border-bottom: none;
}

.security-info {
  flex: 1;
}

.security-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.security-desc {
  font-size: 14px;
  color: #999;
}

.form-buttons {
  display: flex;
  justify-content: flex-end;
}

.password-tip,
.username-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.avatar-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
  text-align: center;
}

/* 移动端对话框样式 */
.password-dialog /deep/ .el-dialog__body {
  padding: 15px;
}

.password-dialog /deep/ .el-dialog__header {
  padding: 15px;
}

.password-dialog /deep/ .el-dialog__footer {
  padding: 10px 15px;
}

@media (max-width: 768px) {
  .profile-form {
    padding: 0 10px;
  }

  .page-title {
    font-size: 20px;
  }

  .page-description {
    font-size: 14px;
  }

  /* 移动端头像样式 */
  .avatar-container {
    width: 100%;
    margin-bottom: 15px;
  }

  .avatar-wrapper {
    width: 80px;
    height: 80px;
  }

  .user-avatar {
    width: 100%;
    height: 100%;
  }

  /* 确保图片可以正常显示 */
  .el-avatar img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  /* 移动端表单样式 */
  .el-form-item {
    margin-bottom: 15px;
  }

  .password-tip {
    font-size: 11px;
  }

  /* 移动端对话框按钮样式 */
  .dialog-footer .el-button {
    padding: 8px 15px;
    font-size: 13px;
  }
}
</style> 