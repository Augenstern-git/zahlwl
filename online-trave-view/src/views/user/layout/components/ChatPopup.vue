<template>
  <transition name="slide-up">
    <div class="chat-popup" v-if="visible">
      <div class="chat-popup-header">
        <h3>智能客服</h3>
        <div class="header-actions">
          <i class="el-icon-refresh-right" @click="refreshChat" title="新对话"></i>
          <i class="el-icon-close" @click="closeChat" title="关闭"></i>
        </div>
      </div>
      
      <div class="chat-popup-body" ref="chatBody">
        <!-- 欢迎消息 -->
        <div class="message assistant">
          <div class="avatar assistant">
            <i class="el-icon-service"></i>
          </div>
          <div class="content">
            <div class="message-text">
              您好！我是芷岸花澜文旅系统的智能客服助手，有什么可以帮您解答的问题吗？
            </div>
          </div>
        </div>
        
        <!-- 聊天消息列表 -->
        <div v-for="(message, index) in messages" :key="index" :class="['message', message.role]">
          <div class="avatar" :class="message.role">
            <i v-if="message.role === 'assistant'" class="el-icon-service"></i>
            <el-avatar v-else-if="userAvatar" :src="userAvatar" :size="40"></el-avatar>
            <i v-else class="el-icon-user"></i>
          </div>
          <div class="content">
            <div class="message-text" v-html="formatMessage(message.content)"></div>
            <div class="message-time">{{ formatTime(message.timestamp) }}</div>
          </div>
        </div>
        
        <!-- 加载指示器 -->
        <div class="message assistant" v-if="loading">
          <div class="avatar assistant">
            <i class="el-icon-service"></i>
          </div>
          <div class="content">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="chat-popup-footer">
        <el-input
          v-model="currentMessage"
          placeholder="请输入您的问题..."
          type="textarea"
          :rows="2"
          @keyup.enter.native.exact="sendMessage"
        ></el-input>
        <el-button 
          type="primary" 
          :disabled="!currentMessage.trim() || loading"
          @click="sendMessage"
        >
          发送
        </el-button>
      </div>
    </div>
  </transition>
</template>

<script>
import { sendMessage as apiSendMessage, createNewConversation as apiCreateNewConversation } from '@/api/chat'
import { mapGetters, mapState } from 'vuex'

export default {
  name: 'ChatPopup',
  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      currentMessage: '',
      messages: [],
      conversationId: null,
      loading: false
    }
  },
  computed: {
    ...mapGetters([
      'isLoggedIn',
      'userId',
      'token'
    ]),
    ...mapState({
      userAvatar: state => state.user.userAvatar
    })
  },
  watch: {
    visible(newVal) {
      if (newVal && !this.conversationId) {
        this.createNewConversation();
      }
      if (newVal) {
        this.$nextTick(() => {
          this.scrollToBottom();
        });
      }
    },
    messages() {
      this.$nextTick(() => {
        this.scrollToBottom();
      });
    }
  },
  methods: {
    // 创建新的对话
    async createNewConversation() {
      try {
        const response = await apiCreateNewConversation();
        if (response.data.success) {
          this.conversationId = response.data.conversationId;
        }
      } catch (error) {
        console.error('创建新对话失败:', error);
        this.$message.error('创建对话失败，请重试');
      }
    },
    
    // 发送消息
    async sendMessage() {
      if (!this.currentMessage.trim() || this.loading) return;
      
      const userMessage = {
        content: this.currentMessage,
        role: 'user',
        timestamp: Date.now(),
        messageId: this.generateUuid(),
        conversationId: this.conversationId,
        userId: this.userId || 0
      };
      
      // 添加用户消息到列表
      this.messages.push(userMessage);
      const sentMessage = this.currentMessage;
      this.currentMessage = '';
      this.loading = true;
      
      try {
        // 获取近期的聊天历史
        const recentHistory = this.messages
          .slice(-10)
          .filter(msg => msg.messageId !== userMessage.messageId);
        
        // 发送请求到后端
        const response = await apiSendMessage({
          content: sentMessage,
          role: 'user',
          conversationId: this.conversationId,
          history: recentHistory,
          userId: this.userId || 0
        });
        
        if (response.data.success) {
          // 添加助手回复到列表
          this.messages.push(response.data.message);
        } else {
          this.$message.error('获取回复失败，请重试');
        }
      } catch (error) {
        console.error('发送消息失败:', error);
        this.$message.error('发送消息失败，请重试');
        
        // 添加一条错误消息
        this.messages.push({
          content: '抱歉，我暂时无法回应您的问题，请稍后再试。',
          role: 'assistant',
          timestamp: Date.now(),
          messageId: this.generateUuid(),
          conversationId: this.conversationId
        });
      } finally {
        this.loading = false;
      }
    },
    
    // 刷新对话
    refreshChat() {
      this.$confirm('确定要开始新的对话吗？当前对话记录将被清空。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.messages = [];
        this.currentMessage = '';
        this.createNewConversation();
        this.$message({
          type: 'success',
          message: '已开始新对话'
        });
      }).catch(() => {});
    },
    
    // 关闭聊天
    closeChat() {
      this.$emit('close');
    },
    
    // 格式化消息内容，支持换行
    formatMessage(content) {
      if (!content) return '';
      return content.replace(/\n/g, '<br>');
    },
    
    // 格式化时间
    formatTime(timestamp) {
      if (!timestamp) return '';
      const date = new Date(timestamp);
      return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
    },
    
    // 滚动到底部
    scrollToBottom() {
      const container = this.$refs.chatBody;
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    },
    
    // 生成UUID
    generateUuid() {
      return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
        const r = Math.random() * 16 | 0;
        const v = c === 'x' ? r : (r & 0x3 | 0x8);
        return v.toString(16);
      });
    }
  }
}
</script>

<style scoped>
.chat-popup {
  position: fixed;
  right: 20px;
  bottom: 20px;
  width: 350px;
  height: 450px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  z-index: 1000;
  overflow: hidden;
}

.chat-popup-header {
  padding: 12px 15px;
  background-color: #42b983;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-popup-header h3 {
  margin: 0;
  font-size: 16px;
}

.header-actions {
  display: flex;
}

.header-actions i {
  margin-left: 12px;
  cursor: pointer;
  font-size: 18px;
}

.chat-popup-body {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  background-color: #f9f9f9;
}

.chat-popup-footer {
  padding: 10px;
  border-top: 1px solid #eee;
  display: flex;
  align-items: center;
}

.chat-popup-footer .el-input {
  margin-right: 10px;
}

.message {
  display: flex;
  margin-bottom: 15px;
  align-items: flex-start;
}

.message .avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #f0f0f0;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-shrink: 0;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.message.assistant .avatar {
  margin-right: 12px;
  background-color: #409eff;
  color: white;
}

.message.user {
  flex-direction: row-reverse;
  justify-content: flex-start;
}

.message.user .avatar {
  margin-left: 12px;
  background-color: #42b983;
  color: white;
}

.message .content {
  flex: 1;
  max-width: calc(100% - 60px);
}

.message .message-text {
  padding: 10px 14px;
  border-radius: 12px;
  background-color: #fff;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  word-break: break-word;
  position: relative;
}

.message.user .message-text {
  background-color: #ecf8f3;
  border-top-right-radius: 3px;
  text-align: left;
}

.message.assistant .message-text {
  background-color: #ecf5ff;
  border-top-left-radius: 3px;
  text-align: left;
}

.message .message-time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
  text-align: right;
}

.message.user .message-time {
  text-align: left;
}

.message.assistant .message-time {
  text-align: left;
}

.typing-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
}

.typing-indicator span {
  height: 8px;
  width: 8px;
  margin: 0 2px;
  background-color: #999;
  border-radius: 50%;
  display: inline-block;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* 弹窗动画 */
.slide-up-enter-active, .slide-up-leave-active {
  transition: all 0.3s ease;
}
.slide-up-enter, .slide-up-leave-to {
  transform: translateY(30px);
  opacity: 0;
}

/* 用户头像样式 */
.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border: 2px solid #fff;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .chat-popup {
    width: 90%;
    right: 5%;
    left: 5%;
    height: 400px;
  }
  
  .message .avatar {
    width: 36px;
    height: 36px;
  }
  
  .message.user .el-avatar {
    width: 36px !important;
    height: 36px !important;
    font-size: 14px !important;
  }
}

/* Element UI 头像样式调整 */
.message.user .el-avatar {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  border: 2px solid #fff;
}
</style> 