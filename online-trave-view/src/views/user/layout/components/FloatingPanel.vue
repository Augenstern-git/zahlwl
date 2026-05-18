<template>
  <div class="floating-panel">
    <!-- 公众号 -->
    <div class="floating-item" @mouseenter="showQrCodeHover = true" @mouseleave="showQrCodeHover = false">
      <i class="el-icon-mobile-phone"></i>
      <span>公众号</span>
      <!-- 悬停显示的二维码 -->
      <transition name="slide-fade">
        <div class="qrcode-hover" v-show="showQrCodeHover">
          <img :src="require('@/assets/images/gzh.jpg')" alt="公众号二维码" class="qrcode-hover-img">
          <p>扫码关注公众号</p>
        </div>
      </transition>
    </div>
    
    <!-- 智能客服 -->
    <div class="floating-item" @click="openCustomerService">
      <i class="el-icon-headset"></i>
      <span>智能客服</span>
    </div>
    
    <!-- 意见反馈 -->
    <div class="floating-item" @click="goToFeedback">
      <i class="el-icon-document"></i>
      <span>意见反馈</span>
    </div>
    
    <!-- 意见反馈弹窗 -->
    <el-dialog
      title="意见反馈"
      :visible.sync="showFeedbackDialog"
      width="500px"
      center>
      <el-form :model="feedbackForm" :rules="feedbackRules" ref="feedbackForm" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="feedbackForm.name" placeholder="请输入您的姓名"></el-input>
        </el-form-item>
        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="feedbackForm.contact" placeholder="请输入您的手机号或邮箱"></el-input>
        </el-form-item>
        <el-form-item label="反馈内容" prop="content">
          <el-input type="textarea" v-model="feedbackForm.content" rows="4" placeholder="请输入您的意见或建议"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="showFeedbackDialog = false">取消</el-button>
        <el-button type="primary" @click="submitFeedback">提交</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'FloatingPanel',
  data() {
    return {
      showQrCodeHover: false,
      showFeedbackDialog: false,
      feedbackForm: {
        name: '',
        contact: '',
        content: ''
      },
      feedbackRules: {
        name: [
          { required: true, message: '请输入您的姓名', trigger: 'blur' }
        ],
        contact: [
          { required: true, message: '请输入您的联系方式', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入反馈内容', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    // 移除滚动监听
  },
  beforeDestroy() {
    // 移除滚动监听
  },
  methods: {
    // 打开智能客服
    openCustomerService() {
      // 触发全局事件，显示聊天弹窗
      this.$root.$emit('toggle-chat-popup', true);
    },
    // 提交反馈
    submitFeedback() {
      this.$refs.feedbackForm.validate(valid => {
        if (valid) {
          // 调用API提交反馈
          import('@/api/feedback').then(module => {
            const feedbackData = {
              title: '用户意见反馈',
              content: `联系方式：${this.feedbackForm.contact || '未提供'}\n姓名：${this.feedbackForm.name || '未提供'}\n\n${this.feedbackForm.content}`
            }
            
            module.addFeedback(feedbackData).then(res => {
              if (res.code === 200) {
                this.$message({
                  message: '感谢您的反馈，我们会尽快处理！',
                  type: 'success'
                })
                this.showFeedbackDialog = false
                // 重置表单
                this.$refs.feedbackForm.resetFields()
              } else {
                this.$message.error(res.message || '提交失败，请稍后再试')
              }
            }).catch(error => {
              console.error('提交反馈失败:', error)
              this.$message.error('提交失败，请稍后再试')
            })
          })
        } else {
          return false
        }
      })
    },
    
    // 跳转到意见反馈页面
    goToFeedback() {
      this.$router.push('/user/feedback')
    }
  }
}
</script>

<style scoped>
.floating-panel {
  position: fixed;
  right: 20px;
  top: 45%;  /* 向上移动，避免与聊天弹窗重叠 */
  transform: translateY(-50%);
  z-index: 999;
  display: flex;
  flex-direction: column;
}

.floating-item {
  box-sizing: border-box;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  width: 72px;
  height: 72px;
  margin-bottom: 2px;
  text-align: center;
  color: #ffffff;
  background: rgba(0, 0, 0, 0.40);
  cursor: pointer;
  transition: all 0.3s;
}

.floating-item:hover {
  background: rgba(0, 0, 0, 0.60);
}

.floating-item i {
  font-size: 24px;
  margin-bottom: 5px;
}

.floating-item span {
  font-size: 12px;
}

/* 悬停显示的二维码样式 */
.qrcode-hover {
  position: absolute;
  right: 82px;
  top: 0;
  width: 150px;
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 10px;
  text-align: center;
}

.qrcode-hover-img {
  width: 130px;
  height: 130px;
  object-fit: cover;
}

.qrcode-hover p {
  margin: 8px 0 0;
  font-size: 12px;
  color: #333;
}

/* 滑动淡入淡出动画 */
.slide-fade-enter-active, .slide-fade-leave-active {
  transition: all 0.3s ease;
}
.slide-fade-enter, .slide-fade-leave-to {
  transform: translateX(20px);
  opacity: 0;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .floating-panel {
    right: 10px;
  }
  
  .floating-item {
    width: 60px;
    height: 60px;
  }
  
  .floating-item i {
    font-size: 20px;
    margin-bottom: 3px;
  }
  
  .floating-item span {
    font-size: 10px;
  }
  
  .qrcode-hover {
    right: 70px;
    width: 120px;
  }
  
  .qrcode-hover-img {
    width: 100px;
    height: 100px;
  }
}
</style> 