<template>
  <div class="forget-password-container">
    <div class="forget-password-box" :class="{ 'mobile': $isMobile() }">
      <div class="forget-password-form">
        <el-form :model="formData" class="form" :rules="rules" ref="forgetPasswordRef">
          <div class="form-title">找回密码</div>
          
          <el-steps :active="currentStep" simple style="margin-bottom: 20px;">
            <el-step title="验证邮箱" icon="el-icon-message"></el-step>
            <el-step title="设置新密码" icon="el-icon-lock"></el-step>
            <el-step title="完成" icon="el-icon-success"></el-step>
          </el-steps>
          
          <!-- 第一步：验证邮箱 -->
          <div v-if="currentStep === 0">
            <el-form-item prop="email">
              <el-input
                prefix-icon="el-icon-message"
                size="medium"
                placeholder="请输入邮箱"
                v-model="formData.email"
              ></el-input>
            </el-form-item>
            <el-form-item prop="code">
              <div class="code-container">
                <el-input
                  prefix-icon="el-icon-key"
                  size="medium"
                  placeholder="请输入验证码"
                  v-model="formData.code"
                  class="code-input"
                ></el-input>
                <el-button
                  type="primary"
                  size="medium"
                  class="code-button"
                  :disabled="codeButtonDisabled"
                  @click="getCode"
                >{{ codeButtonText }}</el-button>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="next-button" @click="verifyEmail" :loading="loading">下一步</el-button>
            </el-form-item>
          </div>
          
          <!-- 第二步：设置新密码 -->
          <div v-else-if="currentStep === 1">
            <el-form-item prop="password">
              <el-input
                prefix-icon="el-icon-lock"
                size="medium"
                show-password
                placeholder="请输入新密码"
                v-model="formData.password"
              ></el-input>
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                prefix-icon="el-icon-lock"
                size="medium"
                show-password
                placeholder="请确认新密码"
                v-model="formData.confirmPassword"
              ></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="next-button" @click="resetPassword" :loading="loading">确认修改</el-button>
            </el-form-item>
          </div>
          
          <!-- 第三步：完成 -->
          <div v-else class="success-step">
            <i class="el-icon-success success-icon"></i>
            <div class="success-text">密码重置成功</div>
            <el-button type="primary" class="login-button" @click="goToLogin">返回登录</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { sendEmailCode } from "@/api/email";
import { resetPassword } from "@/api/user";

export default {
  name: "ForgetPassword",
  data() {
    // 确认密码验证
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.formData.password) {
        callback(new Error('两次输入的密码不一致'));
      } else {
        callback();
      }
    };
    
    // 邮箱格式校验
    const validateEmail = (rule, value, callback) => {
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      if (!value) return callback(new Error('请输入邮箱'));
      if (!emailReg.test(value)) return callback(new Error('请输入正确的邮箱格式'));
      callback();
    };
    
    return {
      currentStep: 0,
      formData: {
        email: "",
        code: "",
        password: "",
        confirmPassword: ""
      },
      rules: {
        email: [
          { required: true, message: "请输入邮箱", trigger: "blur" },
          { validator: validateEmail, trigger: "blur" }
        ],
        code: [
          { required: true, message: "请输入验证码", trigger: "blur" }
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, message: "密码长度不能小于6位", trigger: "blur" },
          { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/, message: "密码必须包含字母和数字", trigger: "blur" }
        ],
        confirmPassword: [
          { required: true, message: "请确认密码", trigger: "blur" },
          { validator: validateConfirmPassword, trigger: "blur" }
        ]
      },
      codeButtonDisabled: false,
      codeButtonText: "获取验证码",
      countdown: 60,
      loading: false
    };
  },
  methods: {
    getCode() {
      // 验证邮箱格式
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      if (!emailReg.test(this.formData.email)) {
        this.$message.error("请输入正确的邮箱格式");
        return;
      }
      
      // 发送验证码请求
      sendEmailCode(this.formData.email).then(res => {
        if (res.code === 200) {
          this.$message.success(res.message || "验证码已发送");
          this.startCountdown();
        } else {
          this.$message.error(res.message || "发送验证码失败");
        }
      }).catch(err => {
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
    async verifyEmail() {
      try {
        this.loading = true;
        // 验证表单
        await this.$refs.forgetPasswordRef.validateField(['email', 'code']);
        
        // 这里简单验证一下就进入下一步，实际中可能需要调用API验证验证码是否正确
        setTimeout(() => {
          this.currentStep = 1;
          this.loading = false;
        }, 800);
      } catch (error) {
        this.$message.error("请填写正确的信息");
        this.loading = false;
      }
    },
    async resetPassword() {
      try {
        this.loading = true;
        // 验证表单
        await this.$refs.forgetPasswordRef.validateField(['password', 'confirmPassword']);
        
        // 构建重置密码请求参数
        const params = {
          userEmail: this.formData.email,
          code: this.formData.code,
          userPwd: this.formData.password
        };
        
        // 调用重置密码API
        const res = await resetPassword(params);
        
        if (res.code === 200) {
          this.currentStep = 2;
          this.$message.success(res.message || '密码重置成功');
        } else {
          this.$message.error(res.message || '密码重置失败');
        }
      } catch (error) {
        console.error('重置密码出错:', error);
        this.$message.error(error.response?.data?.message || '请填写正确的信息');
      } finally {
        this.loading = false;
      }
    },
    goToLogin() {
      this.$router.replace({ path: '/login', query: {} });
    }
  }
};
</script>

<style scoped>
.forget-password-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f9876 0%, #0f9876 100%);
}
.forget-password-box {
  display: flex;
  background-color: white;
  width: 40%;
  border-radius: 10px;
  padding: 30px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}
/* 移动端样式 */
.forget-password-box.mobile {
  width: 90%;
  padding: 20px;
}
.forget-password-form {
  width: 100%;
}
.form {
  width: 100%;
}
.form-title {
  font-size: 20px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 20px;
  color: #0f9876;
}
.code-container {
  display: flex;
  align-items: center;
}
.code-input {
  width: 60%;
  margin-right: 10px;
}
.code-button {
  width: 35%;
  background: #0f9876;
  border-color: #0f9876;
}
.code-button:hover, .code-button:focus {
  background: #0f9876;
  border-color: #0f9876;
}
.next-button, .login-button {
  width: 100%;
  background: #0f9876;
  border-color: #0f9876;
}
.next-button:hover, .login-button:hover, 
.next-button:focus, .login-button:focus {
  background: #0f9876;
  border-color: #0f9876;
}
.back-to-login {
  text-align: center;
  margin-top: 15px;
}
.back-text {
  color:#0f9876;
  cursor: pointer;
}
.back-text:hover {
  color:#0f9876;
  text-decoration: underline;
}
.success-step {
  text-align: center;
  padding: 20px 0;
}
.success-icon {
  font-size: 48px;
  color: #0f9876;
}
.success-text {
  margin: 15px 0 20px;
  font-size: 16px;
}

/* 移动端响应式媒体查询 */
@media screen and (max-width: 768px) {
  .forget-password-box {
    width: 90%;
    padding: 15px;
  }
  .form-title {
    font-size: 18px;
    margin-bottom: 15px;
  }
  .code-button {
    font-size: 12px;
  }
}
</style> 