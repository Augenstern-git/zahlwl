<template>
  <div class="register-container">
    <!-- 注册页面主容器 -->
    <div class="register-box" :class="{ 'mobile': $isMobile() }">
      <!-- 左侧图片区域，在移动端不显示 -->
      <div class="register-image" v-if="!$isMobile()">
        <img src="@/assets/register.png" alt="" class="register-img">
      </div>
      <!-- 右侧表单区域 -->
      <div class="register-form">
        <!-- 注册表单，使用 el-form 组件，绑定表单数据和验证规则 -->
        <el-form :model="user" class="form" :rules="rules" ref="registerRef">
          <div class="form-title">欢迎注册芷岸花澜文旅系统</div>
          <!-- 账号输入框 -->
          <el-form-item prop="userAccount">
            <el-input prefix-icon="el-icon-user" size="medium" placeholder="请输入账号"
              v-model="user.userAccount"></el-input>
          </el-form-item>
          <!-- 密码输入框 -->
          <el-form-item prop="userPwd">
            <el-input prefix-icon="el-icon-lock" size="medium" show-password placeholder="请输入密码"
              v-model="user.userPwd"></el-input>
          </el-form-item>
          <!-- 确认密码输入框 -->
          <el-form-item prop="confirmPass">
            <el-input prefix-icon="el-icon-lock" size="medium" show-password placeholder="请确认密码"
              v-model="user.confirmPass"></el-input>
          </el-form-item>
          <!-- 邮箱输入框 -->
          <el-form-item prop="userEmail">
            <el-input prefix-icon="el-icon-message" size="medium" placeholder="请输入邮箱"
              v-model="user.userEmail"></el-input>
          </el-form-item>
          <!-- 邮箱验证码输入框 -->
          <el-form-item prop="code">
            <div class="code-container">
              <el-input 
                prefix-icon="el-icon-key" 
                size="medium" 
                placeholder="请输入验证码" 
                v-model="user.code"
                class="code-input"></el-input>
              <el-button 
                type="primary" 
                size="medium" 
                class="code-button" 
                :disabled="codeButtonDisabled"
                @click="getCode">{{ codeButtonText }}</el-button>
            </div>
          </el-form-item>
          <!-- 用户角色选择 -->
          <el-form-item prop="userRole">
            <el-radio-group v-model="user.userRole" @change="handleRoleChange">
              <el-radio :label="1" tabindex="0">普通用户</el-radio>
              <el-radio :label="2" tabindex="0">商家</el-radio>
            </el-radio-group>
          </el-form-item>
          <!-- 注册按钮 -->
          <el-form-item>
            <el-button type="primary" class="register-button" @click="register" :loading="loading">注 册</el-button>
          </el-form-item>
          <!-- 登录链接 -->
          <div class="login-options">
            <div class="login-link">
              <div>
                已经有账号了？请
                <span class="login-text" @click="$router.push('/login')">登录</span>
              </div>
            </div>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { register } from '@/api/register';
import { sendEmailCode } from "@/api/email";

export default {
  name: "Register",
  data() {
    // 密码确认校验
    const validatePassword = (rule, value, callback) => {
      if (!value) return callback(new Error('请确认密码'))
      if (value !== this.user.userPwd) return callback(new Error('两次输入的密码不一致'))
      callback()
    }
    // 账号校验
    const validateAccount = (rule, value, callback) => {
      if (!value) return callback(new Error('请输入账号'))
      callback()
    }
    // 邮箱格式校验
    const validateEmail = (rule, value, callback) => {
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
      if (!value) return callback(new Error('请输入邮箱'))
      if (!emailReg.test(value)) return callback(new Error('请输入正确的邮箱格式'))
      callback()
    }
    return {
      user: {
        userAccount: '',
        userPwd: '',
        confirmPass: '',
        userName: '',
        userRole: 1,
        userEmail: '',
        code: ''
      },
      rules: {
        userAccount: [
          { required: true, message: '请输入账号', trigger: 'blur' },
          { validator: validateAccount, trigger: 'blur' }
        ],
        userPwd: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能小于6位', trigger: 'blur' },
          { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/, message: '密码必须包含字母和数字', trigger: 'blur' }
        ],
        confirmPass: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validatePassword, trigger: 'blur' }
        ],
        userEmail: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { validator: validateEmail, trigger: 'blur' }
        ],
        code: [
          { required: true, message: '请输入验证码', trigger: 'blur' }
        ],
        userRole: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      },
      isComponentMounted: true,
      codeButtonDisabled: false,
      codeButtonText: "获取验证码",
      countdown: 60,
      loading: false
    }
  },
  beforeDestroy() {
    this.isComponentMounted = false
  },
  methods: {
    handleRoleChange(value) {
      if (!this.isComponentMounted) return
      this.user.userRole = value
      this.$refs.registerRef?.validateField('userRole')
    },
    getCode() {
      // 验证邮箱格式
      const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      if (!emailReg.test(this.user.userEmail)) {
        this.$message.error("请输入正确的邮箱格式");
        return;
      }
      
      // 发送验证码请求
      sendEmailCode(this.user.userEmail).then(res => {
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
    async register() {
      if (!this.isComponentMounted) return
      try {
        this.loading = true;
        const valid = await this.$refs.registerRef?.validate()
        if (!valid || !this.isComponentMounted) {
          this.loading = false;
          return;
        }
        
        // 设置用户名为账号
        this.user.userName = this.user.userAccount;
        
        const response = await register(this.user)
        if (!this.isComponentMounted) {
          this.loading = false;
          return;
        }
        
        this.$message.success('账号注册成功，即将跳转到登录页面')
        this.$nextTick(() => {
          if (this.isComponentMounted) {
            setTimeout(() => {
              this.$router.push('/login')
            }, 2000)
          }
        })
      } catch (error) {
        if (!this.isComponentMounted) return
        if (error === false) {
          this.$message.warning('请完善表单信息')
        } else if (error.response) {
          const errorMsg = error.response.data?.message
          if (errorMsg && errorMsg.includes('已注册')) {
            this.$message.error('该账号已被注册，请使用其他账号')
          } else {
            this.$message.error(errorMsg || '注册失败，请重试')
          }
        } else if (error.message) {
          this.$message.error(error.message)
        } else {
          this.$message.error('注册失败，请稍后重试')
        }
      } finally {
        this.loading = false;
      }
    }
  },
  beforeRouteLeave(to, from, next) {
    this.isComponentMounted = false
    next()
  }
}
</script>

<style scoped>
/* 注册页面容器样式 */
.register-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f9876 0%, #0f9876 100%);
}

/* 注册框样式 */
.register-box {
  display: flex;
  background-color: white;
  width: 60%;
  border-radius: 10px;
  overflow: hidden;
  height: 550px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

/* 移动端注册框样式 */
.register-box.mobile {
  width: 90%;
  flex-direction: column;
  height: auto;
  padding: 20px 0;
}

/* 左侧图片区域样式 */
.register-image {
  flex: 1.2;
  position: relative;
  overflow: hidden;
}

.register-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 右侧表单区域样式 */
.register-form {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

/* 表单样式 */
.form {
  width: 80%;
}

/* 移动端表单样式调整 */
.register-box.mobile .form {
  width: 90%;
}

/* 表单标题样式 */
.form-title {
  font-size: 22px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}

/* 移动端标题样式调整 */
.register-box.mobile .form-title {
  font-size: 18px;
  margin-bottom: 15px;
}

/* 表单项间距 */
.register-form .el-form-item {
  margin-bottom: 20px;
}

/* 验证码容器样式 */
.code-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 验证码输入框样式 */
.code-input {
  flex: 1;
}

/* 验证码按钮样式 */
.code-button {
  width: 120px;
  background: #0f9876;
  border-color: #0f9876;
}

.code-button:hover, .code-button:focus {
  background: #0f9876;
  border-color: #0f9876;
}

/* 注册按钮样式 */
.register-button {
  width: 100%;
  margin-top: 10px;
  background: #0f9876;
  border-color: #0f9876;
  height: 40px;
  font-size: 16px;
  border-radius: 20px;
  transition: all 0.3s;
}

.register-button:hover {
  background: #0f9876;
  border-color: #0f9876;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(11, 139, 106, 0.3);
}

/* 登录链接样式 */
.login-options {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

.login-link {
  text-align: right;
  color: #606266;
  font-size: 14px;
}

.login-text {
  color: #0f9876;
  cursor: pointer;
  transition: all 0.3s;
}

.login-text:hover {
  color: #0f9876;
  text-decoration: underline;
}

/* 移动端响应式媒体查询 */
@media screen and (max-width: 768px) {
  .register-box {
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
}
</style>