<template>
  <div class="chat-icon-container" @click="handleClick">
    <div class="chat-icon">
      <i class="el-icon-service"></i>
      <span class="badge" v-if="hasUnread">{{ unreadCount }}</span>
    </div>
    <div class="chat-label">智能客服</div>
  </div>
</template>

<script>
export default {
  name: 'ChatIcon',
  props: {
    // 未读消息数
    unreadCount: {
      type: Number,
      default: 0
    }
  },
  computed: {
    hasUnread() {
      return this.unreadCount > 0;
    }
  },
  methods: {
    handleClick() {
      this.$emit('click');
      // 触发聊天弹窗
      this.$root.$emit('toggle-chat-popup', true);
    }
  }
}
</script>

<style scoped>
.chat-icon-container {
  position: fixed;
  right: 20px;
  bottom: 150px;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  z-index: 999;
  transition: transform 0.3s ease;
}

.chat-icon-container:hover {
  transform: scale(1.05);
}

.chat-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #42b983, #2f9768);
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.2);
  position: relative;
}

.chat-icon i {
  font-size: 28px;
  color: #fff;
}

.chat-label {
  margin-top: 8px;
  font-size: 12px;
  color: #333;
}

.badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background-color: #f56c6c;
  color: #fff;
  border-radius: 10px;
  font-size: 12px;
  padding: 0 6px;
  min-width: 16px;
  height: 18px;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style> 