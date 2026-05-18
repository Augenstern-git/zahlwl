<template>
  <div class="feedback-container">
    <div class="feedback-header">
      <h2>意见反馈</h2>
      <p>您的反馈对我们非常重要，我们将认真听取您的建议并不断改进</p>
    </div>
    
    <div class="feedback-form-wrapper">
      <el-form :model="feedbackForm" :rules="rules" ref="feedbackForm" label-width="100px" class="feedback-form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="feedbackForm.title" placeholder="请输入反馈标题"></el-input>
        </el-form-item>
        
        <el-form-item label="反馈内容" prop="content">
          <el-input type="textarea" v-model="feedbackForm.content" rows="6" placeholder="请详细描述您的意见或建议"></el-input>
        </el-form-item>
        
        <el-form-item class="form-buttons">
          <el-button type="primary" @click="submitForm">提交反馈</el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button type="warning" @click="backToHome">返回首页</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="feedback-tips">
      <h3>反馈须知</h3>
      <ul>
        <li>我们会认真对待每一条反馈，并尽快处理</li>
        <li>如果您留下了联系方式，我们会在处理后与您联系</li>
        <li>请勿提交包含敏感信息、广告或违法内容的反馈</li>
      </ul>
    </div>
  </div>
</template>

<script>
import { addFeedback } from '@/api/feedback'

export default {
  name: 'UserFeedback',
  data() {
    return {
      feedbackForm: {
        title: '',
        content: ''
      },
      rules: {
        title: [
          { required: true, message: '请输入反馈标题', trigger: 'blur' },
          { min: 2, max: 50, message: '标题长度在2到50个字符之间', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入反馈内容', trigger: 'blur' },
          { min: 5, max: 500, message: '内容长度在5到500个字符之间', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    submitForm() {
      this.$refs.feedbackForm.validate(valid => {
        if (valid) {
          // 提交反馈，根据接口要求只包含title和content字段
          addFeedback({
            title: this.feedbackForm.title,
            content: this.feedbackForm.content
          }).then(res => {
            if (res.code === 200) {
              this.$message({
                message: '感谢您的反馈，我们会认真处理！',
                type: 'success'
              })
              this.resetForm()
            } else {
              this.$message.error(res.message || '提交失败，请稍后再试')
            }
          }).catch(error => {
            console.error('提交反馈失败:', error)
            this.$message.error('提交失败，请稍后再试')
          })
        } else {
          return false
        }
      })
    },
    resetForm() {
      this.$refs.feedbackForm.resetFields()
    },
    backToHome() {
      this.$router.push('/user')
    }
  }
}
</script>

<style scoped>
.feedback-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.feedback-header {
  text-align: center;
  margin-bottom: 30px;
}

.feedback-header h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}

.feedback-header p {
  color: #666;
  font-size: 14px;
}

.feedback-form-wrapper {
  margin-bottom: 30px;
}

.feedback-form {
  max-width: 600px;
  margin: 0 auto;
}

.feedback-tips {
  background-color: #f8f8f8;
  padding: 15px;
  border-radius: 4px;
  margin-top: 20px;
}

.feedback-tips h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 10px;
}

.feedback-tips ul {
  padding-left: 20px;
  margin: 0;
}

.feedback-tips li {
  color: #666;
  line-height: 1.8;
  font-size: 14px;
}

.form-buttons {
  display: flex;
  justify-content: center;
}

.form-buttons .el-button {
  margin: 0 10px;
}

@media (max-width: 768px) {
  .feedback-container {
    margin: 10px;
    padding: 15px;
  }
  
  .feedback-form {
    width: 100%;
  }
  
  .form-buttons {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  
  .form-buttons .el-button {
    margin: 5px 0;
    width: 80%;
  }
  
  .form-buttons .el-button + .el-button {
    margin-left: 0;
  }
}
</style> 