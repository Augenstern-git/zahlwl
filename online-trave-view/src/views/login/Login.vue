<template>
  <div class="login-container">
    <div class="login-box" :class="{ mobile: $isMobile() }">
      <div class="login-image" v-if="!$isMobile()">
        <img src="@/assets/login.png" alt="" class="login-img" />
      </div>
      <div class="login-form">
        <el-form :model="user" class="form" :rules="rules" ref="loginRef">
          <div class="form-title">欢迎登录芷岸花澜文旅系统</div>

          <!-- 登录方式切换 -->
          <div class="login-type-switch">
            <span
              :class="{ 'active-type': loginType === 'password' }"
              @click="switchLoginType('password')"
            >
              账号密码登录
            </span>
            <span
              :class="{ 'active-type': loginType === 'email' }"
              @click="switchLoginType('email')"
            >
              邮箱验证码登录
            </span>
          </div>

          <!-- 登录表单容器 - 固定高度确保两种登录方式高度一致 -->
          <div class="login-form-container">
            <!-- 账号密码登录 -->
            <div
              v-if="loginType === 'password'"
              key="password"
              class="login-form-content"
            >
              <el-form-item prop="userAccount">
                <el-input
                  prefix-icon="el-icon-user"
                  size="medium"
                  placeholder="请输入账号"
                  v-model="user.userAccount"
                ></el-input>
              </el-form-item>
              <el-form-item prop="userPwd">
                <el-input
                  prefix-icon="el-icon-lock"
                  size="medium"
                  show-password
                  placeholder="请输入密码"
                  v-model="user.userPwd"
                ></el-input>
              </el-form-item>
              <el-form-item prop="validCode" class="valid-code-row">
                <div class="valid-code-flex">
                  <el-input
                    prefix-icon="el-icon-key"
                    size="medium"
                    placeholder="请输入验证码"
                    v-model="user.validCode"
                    class="valid-code-input"
                  ></el-input>
                  <div class="valid-code-box">
                    <valid-code :value.sync="validCode"></valid-code>
                  </div>
                </div>
              </el-form-item>
            </div>

            <!-- 邮箱验证码登录 -->
            <div v-else key="email" class="login-form-content">
              <el-form-item prop="userEmail">
                <el-input
                  prefix-icon="el-icon-message"
                  size="medium"
                  placeholder="请输入邮箱"
                  v-model="user.userEmail"
                ></el-input>
              </el-form-item>
              <el-form-item prop="code">
                <div class="valid-code-container">
                  <el-input
                    prefix-icon="el-icon-key"
                    size="medium"
                    placeholder="请输入验证码"
                    v-model="user.code"
                    class="code-input"
                  ></el-input>
                  <el-button
                    type="primary"
                    size="medium"
                    class="code-button"
                    :disabled="codeButtonDisabled"
                    @click="getCode"
                    >{{ codeButtonText }}</el-button
                  >
                </div>
              </el-form-item>
              <!-- 添加占位元素以保持高度一致 -->
              <div class="placeholder-item"></div>
            </div>
          </div>

          <!-- 添加用户协议勾选 -->
          <el-form-item prop="agreeTerms">
            <el-checkbox v-model="user.agreeTerms">
              我已阅读并同意
              <span class="terms-link" @click.stop="showTerms"
                >《用户协议》</span
              >
            </el-checkbox>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="login-button"
              @click="handleLogin"
              :loading="loading"
              :disabled="!user.agreeTerms"
              >登 录</el-button
            >
          </el-form-item>

          <div class="login-options">
            <div class="forget-pwd" v-if="loginType === 'password'">
              <span
                class="forget-text"
                @click="$router.push('/forget-password')"
                >忘记密码？</span
              >
            </div>
            <div class="register-link">
              <div>
                还没有账号？请
                <span class="register-text" @click="$router.push('/register')"
                  >注册</span
                >
              </div>
            </div>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from "@/api/login";
import { sendEmailCode } from "@/api/email";
import { mapActions } from "vuex";
import ValidCode from "./components/ValidCode.vue";

export default {
  name: "Login",
  components: {
    ValidCode,
  },
  data() {
    return {
      testAccountNotifyInstance: null,
      loginType: "password", // 默认为账号密码登录
      validCode: "", // 图形验证码的值
      user: {
        userAccount: "",
        userPwd: "",
        userEmail: "",
        code: "",
        validCode: "",
        loginType: "password",
        agreeTerms: false, // 添加协议勾选状态
      },
      rules: {
        userAccount: [
          { required: true, message: "请输入账号", trigger: "blur" },
        ],
        userPwd: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, message: "密码长度不能小于6位", trigger: "blur" },
          {
            pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/,
            message: "密码必须包含字母和数字",
            trigger: "blur",
          },
        ],
        userEmail: [
          { required: true, message: "请输入邮箱", trigger: "blur" },
          {
            pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
            message: "请输入正确的邮箱格式",
            trigger: "blur",
          },
        ],
        code: [{ required: true, message: "请输入验证码", trigger: "blur" }],
        validCode: [
          { required: true, message: "请输入图形验证码", trigger: "blur" },
        ],
        agreeTerms: [
          {
            validator: (rule, value, callback) => {
              if (!value) {
                callback(new Error("请阅读并同意用户协议"));
              } else {
                callback();
              }
            },
            trigger: "change",
          },
        ],
      },
      loading: false,
      codeButtonDisabled: false,
      codeButtonText: "获取验证码",
      countdown: 60,
    };
  },
  methods: {
    ...mapActions(["loginSuccess", "getUserInfo"]),
    // 切换登录方式
    switchLoginType(type) {
      this.loginType = type;
      this.user.loginType = type;
      this.$refs.loginRef.clearValidate();
    },
    getCode() {
      // 验证邮箱格式
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      if (!emailReg.test(this.user.userEmail)) {
        this.$message.error("请输入正确的邮箱格式");
        return;
      }

      // 发送验证码请求
      sendEmailCode(this.user.userEmail)
        .then((res) => {
          if (res.code === 200) {
            this.$message.success(res.message || "验证码已发送");
            this.startCountdown();
          } else {
            this.$message.error(res.message || "发送验证码失败");
          }
        })
        .catch((err) => {
          this.$message.error("发送验证码失败，请稍后重试");
        });
    },
    startCountdown() {
      this.codeButtonDisabled = true;
      this.countdown = 60;
      this.codeButtonText = `${this.countdown}秒后重试`;
      const timer = setInterval(() => {
        this.countdown--;
        this.codeButtonText = `${this.countdown}秒后重试`;
        if (this.countdown <= 0) {
          clearInterval(timer);
          this.codeButtonDisabled = false;
          this.codeButtonText = "获取验证码";
        }
      }, 1000);
    },
    async handleLogin() {
      try {
        await this.$refs.loginRef.validate();

        // 检查是否同意用户协议
        if (!this.user.agreeTerms) {
          this.$message.warning("请阅读并同意用户协议");
          return;
        }

        this.loading = true;

        // 根据登录类型处理不同的登录逻辑
        if (this.loginType === "password") {
          // 验证图形验证码
          if (
            this.user.validCode.toLowerCase() !== this.validCode.toLowerCase()
          ) {
            this.$message.error("图形验证码错误");
            this.loading = false;
            return;
          }
        }

        const res = await login(this.user);
        if (res.code === 200) {
          await this.loginSuccess(res.data);
          await this.getUserInfo();
          this.$message.success(`欢迎${res.data.roleName}，即将进入系统...`);

          await new Promise((resolve) => setTimeout(resolve, 2000));

          // 获取重定向地址，如果有的话
          const redirectPath = this.$route.query.redirect;

          // 检查重定向路径，确保不会跳转到忘记密码页面
          if (redirectPath && !redirectPath.includes("/forget-password")) {
            // 如果有合法的重定向路径，跳转到该路径
            this.$router.push(redirectPath);
          } else {
            // 否则根据角色跳转到默认页面
            if (res.data.role === 1) {
              this.$router.push("/user");
            } else if (res.data.role === 0 || res.data.role === 2) {
              this.$router.push("/admin/home");
            }
          }
        } else {
          this.$message.error(res.message || "登录失败");
        }
      } catch (error) {
        this.$message.error("登录失败");
      } finally {
        this.loading = false;
      }
    },
    // 显示用户协议
    showTerms() {
      // 保存当前用户输入的信息到sessionStorage
      sessionStorage.setItem('loginFormData', JSON.stringify(this.user));
      // 添加来源标记，以便协议页面知道返回到哪里
      this.$router.push({
        path: "/terms",
        query: { from: 'login' }
      });
    },
  },
  created() {
    // 从sessionStorage恢复用户输入的信息
    const savedData = sessionStorage.getItem('loginFormData');
    if (savedData) {
      try {
        const parsedData = JSON.parse(savedData);
        // 合并数据，保留默认值
        this.user = { ...this.user, ...parsedData };
        // 清除存储的数据，避免影响其他页面
        sessionStorage.removeItem('loginFormData');
      } catch (e) {
        console.error('恢复登录表单数据失败:', e);
      }
    }

    this.testAccountNotifyInstance = this.$notify({
      title: "访问用户",
      message:
        "<div>账号：<b>zahltest</b></div><div>密码：<b>zahl2026</b></div>",
      dangerouslyUseHTMLString: true,
      duration: 0,
      showClose: false,
      position: "top-right",
    });
  },
  beforeDestroy() {
    if (this.testAccountNotifyInstance) {
      this.testAccountNotifyInstance.close();
      this.testAccountNotifyInstance = null;
    }
  },
};
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f9876 0%, #0f9876 100%);
}
.login-box {
  display: flex;
  background-color: white;
  width: 60%;
  border-radius: 10px;
  overflow: hidden;
  height: 500px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}
/* 移动端样式 */
.login-box.mobile {
  width: 90%;
  flex-direction: column;
  height: auto;
  padding: 20px 0;
}
.login-image {
  flex: 1.2;
  position: relative;
  overflow: hidden;
}
.login-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.login-form {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}
.form {
  width: 80%;
}
/* 移动端表单样式调整 */
.login-box.mobile .form {
  width: 90%;
}
.form-title {
  font-size: 22px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}
/* 移动端标题样式调整 */
.login-box.mobile .form-title {
  font-size: 18px;
  margin-bottom: 15px;
}

/* 登录表单容器 - 固定高度 */
.login-form-container {
  min-height: 180px;
  position: relative;
}

.login-form-content {
  width: 100%;
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
}

/* 占位元素 */
.placeholder-item {
  height: 40px;
  margin-bottom: 22px;
}

/* 验证码样式 */
.valid-code-container {
  display: flex;
  align-items: center;
  gap: 10px;
}
.valid-code-input,
.code-input {
  flex: 1;
}
.code-button {
  width: 120px;
  background: #0f9876;
  border-color: #0f9876;
}
.code-button:hover,
.code-button:focus {
  background: #0f9876;
  border-color: #0f9876;
}

.valid-code-row {
  margin-bottom: 22px;
}
.valid-code-flex {
  display: flex;
  align-items: center;
  gap: 10px;
}
.valid-code-input {
  flex: 1;
}
.valid-code-box {
  width: 120px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}
.valid-code-box > * {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

/* 登录按钮样式 */
.login-button {
  width: 100%;
  margin-top: 10px;
  background: #0f9876;
  border-color: #0f9876;
  height: 40px;
  font-size: 16px;
  border-radius: 20px;
  transition: all 0.3s;
}
.login-button:hover,
.login-button:focus {
  background: #0f9876;
  border-color: #0f9876;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(11, 139, 106, 0.3);
}

/* 登录选项样式 */
.login-options {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
}
.register-link {
  display: flex;
}
.register-text,
.forget-text {
  color: #0f9876;
  cursor: pointer;
  transition: all 0.3s;
}
.register-text:hover,
.forget-text:hover {
  color: #0f9876;
  text-decoration: underline;
}

/* 登录方式切换 */
.login-type-switch {
  display: flex;
  justify-content: space-around;
  margin-bottom: 25px;
  font-size: 15px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}
.login-type-switch span {
  cursor: pointer;
  padding: 5px 15px;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
}
.login-type-switch .active-type {
  color: #0f9876;
  border-bottom: 2px solid #0f9876;
  font-weight: 500;
}
.login-type-switch span:hover {
  color: #0f9876;
}

/* 用户协议链接样式 */
.terms-link {
  color: #0f9876;
  cursor: pointer;
  text-decoration: none;
  transition: all 0.3s;
}

.terms-link:hover {
  text-decoration: underline;
  opacity: 0.8;
}

/* 移动端响应式媒体查询 */
@media screen and (max-width: 768px) {
  .login-box {
    width: 90%;
    flex-direction: column;
    height: auto;
    padding: 20px 0;
  }
  .form {
    width: 90%;
  }
  .form-title {
    font-size: 18px;
    margin-bottom: 15px;
  }
  .code-button {
    width: 100px;
    font-size: 12px;
  }
  .login-type-switch {
    font-size: 14px;
  }
  .valid-code-box {
    width: 100px;
    height: 36px;
  }
}
</style>
