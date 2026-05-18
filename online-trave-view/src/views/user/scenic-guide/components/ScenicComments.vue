<template>
  <div class="scenic-comments">
    <!-- 评论输入区 -->
    <div class="comment-input-area">
      <el-avatar :size="40" :src="userInfo.userAvatar" icon="el-icon-user-solid"></el-avatar>
      <div class="comment-input-wrapper">
        <el-input
          type="textarea"
          :rows="3"
          placeholder="请友好交流"
          v-model="commentContent"
          maxlength="300"
          show-word-limit
        ></el-input>
        <div class="comment-actions">
          <span class="word-count">{{ commentContent.length }} / 300</span>
          <el-button type="primary" size="small" @click="submitComment" :disabled="!commentContent.trim()">
            评论
          </el-button>
        </div>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list" v-if="sortedComments.length > 0">
      <div class="comment-item" v-for="(comment, index) in sortedComments" :key="index">
        <!-- 用户头像 -->
        <div class="avatar-container">
          <el-avatar :size="40" :src="comment.userAvatar" icon="el-icon-user-solid"></el-avatar>
        </div>
        
        <!-- 评论内容 -->
        <div class="comment-content">
          <!-- 用户名和评论内容 -->
          <div class="comment-header">
            <span class="username">{{ comment.userName }}</span>
            <span v-if="isCurrentUser(comment.userId)" class="user-tag">我自己</span>
          </div>
          <div class="comment-text">{{ comment.content }}</div>
          
          <!-- 评论底部信息 -->
          <div class="comment-footer">
            <div class="comment-actions-btns">
              <span class="action-btn reply-btn" @click="replyTo(comment)">
                <i class="el-icon-chat-dot-square"></i>
                回复
              </span>
              <span 
                class="action-btn like-btn" 
                @click="toggleLike(comment)"
              >
                <i :id="`thumb-parent-${comment.id}`" class="el-icon-star-off" :style="{ color: comment.upvoteFlag ? '#409EFF' : '#666' }"></i>
                <span :id="`count-parent-${comment.id}`" :style="{ color: comment.upvoteFlag ? '#409EFF' : '#666', fontWeight: comment.upvoteFlag ? 'bold' : 'normal' }">{{ comment.upvoteFlag ? 1 : 0 }}</span>
              </span>
              <span class="action-btn delete-btn" v-if="isCurrentUser(comment.userId)" @click="deleteComment(comment.id)">
                <i class="el-icon-delete"></i>
                删除
              </span>
            </div>
            <span class="time">{{ formatCommentTime(comment.createTime) }}</span>
          </div>

          <!-- 回复框 -->
          <div class="reply-area" v-if="comment.showReplyInput">
            <el-input
              type="textarea"
              :rows="2"
              placeholder="回复评论..."
              v-model="replyContent"
              maxlength="200"
              show-word-limit
            ></el-input>
            <div class="reply-actions">
              <el-button size="mini" @click="cancelReply(comment)">取消</el-button>
              <el-button type="primary" size="mini" @click="submitReply(comment)" :disabled="!replyContent.trim()">回复</el-button>
            </div>
          </div>

          <!-- 子评论 -->
          <div class="child-comments" v-if="comment.commentChildVOS && comment.commentChildVOS.length > 0">
            <div class="child-comment-item" v-for="(childComment, childIndex) in comment.commentChildVOS" :key="childIndex">
              <div class="child-comment-content">
                <!-- 回复者信息 -->
                <div class="child-comment-header">
                  <!-- 回复者头像和姓名 -->
                  <div class="replier-info">
                    <el-avatar :size="24" :src="childComment.userAvatar" icon="el-icon-user-solid"></el-avatar>
                    <span class="username">{{ childComment.userName }}</span>
                    <span v-if="isCurrentUser(childComment.userId)" class="user-tag">我自己</span>
                  </div>
                  
                  <!-- 回复标识 -->
                  <span class="reply-text">回复</span>
                  
                  <!-- 被回复者头像和姓名 -->
                  <div class="replied-info">
                    <el-avatar :size="24" :src="childComment.replierAvatar" icon="el-icon-user-solid"></el-avatar>
                    <span class="replier-name">{{ childComment.replierName }}</span>
                    <span v-if="isCurrentUser(childComment.replierId)" class="user-tag">我自己</span>
                  </div>
                </div>
                
                <!-- 回复内容 -->
                <div class="child-comment-text">
                  {{ childComment.content }}
                </div>
                
                <!-- 回复底部信息 -->
                <div class="child-comment-footer">
                  <div class="comment-actions-btns">
                    <span class="action-btn reply-btn" @click="replyToChild(comment, childComment)">
                      <i class="el-icon-chat-dot-square"></i>
                      回复
                    </span>
                    <span 
                      class="action-btn like-btn" 
                      @click="toggleLike(childComment)"
                    >
                      <i :id="`thumb-child-${childComment.id}`" class="el-icon-star-off" :style="{ color: childComment.upvoteFlag ? '#409EFF' : '#666' }"></i>
                      <span :id="`count-child-${childComment.id}`" :style="{ color: childComment.upvoteFlag ? '#409EFF' : '#666', fontWeight: childComment.upvoteFlag ? 'bold' : 'normal' }">{{ childComment.upvoteFlag ? 1 : 0 }}</span>
                    </span>
                    <span class="action-btn delete-btn" v-if="isCurrentUser(childComment.userId)" @click="deleteComment(childComment.id)">
                      <i class="el-icon-delete"></i>
                      删除
                    </span>
                  </div>
                  <span class="time">{{ formatCommentTime(childComment.createTime) }}</span>
                </div>
                
                <!-- 子评论的回复框 -->
                <div class="child-reply-area" v-if="activeChildComment && activeChildComment.id === childComment.id">
                  <el-input
                    type="textarea"
                    :rows="2"
                    :placeholder="`回复 ${childComment.userName}...`"
                    v-model="replyContent"
                    maxlength="200"
                    show-word-limit
                  ></el-input>
                  <div class="reply-actions">
                    <el-button size="mini" @click="cancelReplyChild()">取消</el-button>
                    <el-button type="primary" size="mini" @click="submitReplyChild(comment, childComment)" :disabled="!replyContent.trim()">回复</el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 无评论时显示 -->
    <div class="no-comments" v-else>
      <el-empty description="暂无评论，快来发表第一条评论吧！"></el-empty>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :page-size="pageSize"
        :total="total"
        @current-change="handlePageChange"
      ></el-pagination>
    </div>
  </div>
</template>

<script>
import { getScenicComments, addScenicComment, deleteScenicComment, queryScenicComments, toggleCommentUpvote } from '@/api/scenicComment';
import { mapState } from 'vuex';

export default {
  name: 'ScenicComments',
  props: {
    scenicId: {
      type: [String, Number],
      required: true
    }
  },
  computed: {
    ...mapState({
      userInfo: state => state.user
    }),
    isUserLoggedIn() {
      return this.userInfo && this.userInfo.isLogin && this.userInfo.id;
    },
    // 将评论按时间顺序排序，确保回复在被回复评论下方
    sortedComments() {
      if (!this.comments || this.comments.length === 0) return [];
      
      // 创建评论副本以避免修改原始数据
      const commentsCopy = JSON.parse(JSON.stringify(this.comments));
      
      // 按创建时间升序排序（旧的在前，新的在后）
      return commentsCopy.sort((a, b) => {
        const timeA = new Date(a.createTime).getTime();
        const timeB = new Date(b.createTime).getTime();
        return timeA - timeB;
      });
    }
  },
  data() {
    return {
      commentContent: '',
      replyContent: '',
      comments: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      replyToComment: null, // 回复的评论对象
      replyToUser: null, // 回复的用户对象
      activeChildComment: null // 当前激活的子评论（用于显示回复框）
    };
  },
  created() {
    this.fetchComments();
  },
  methods: {
    // 从Vuex获取用户信息，不需要单独的fetchUserInfo方法
    async fetchComments() {
      try {
        // 使用接口获取评论列表
        const response = await getScenicComments(this.scenicId);
        if (response.code === 200 && response.data) {
          this.comments = response.data.data || [];
          this.total = response.data.count || 0;
          
          // 初始化回复框显示状态并处理评论内容
          this.comments.forEach(comment => {
            this.$set(comment, 'showReplyInput', false);
            
            // 处理子评论内容，移除@用户名前缀
            if (comment.commentChildVOS && comment.commentChildVOS.length > 0) {
              comment.commentChildVOS.forEach(childComment => {
                childComment.content = this.removeAtUserPrefix(childComment.content);
                // 为每个子评论初始化showReplyInput属性
                this.$set(childComment, 'showReplyInput', false);
              });
              
              // 对子评论按时间排序（旧的在前，新的在后）
              comment.commentChildVOS.sort((a, b) => {
                const timeA = new Date(a.createTime).getTime();
                const timeB = new Date(b.createTime).getTime();
                return timeA - timeB;
              });
            }
          });
        } else {
          console.error('获取评论失败:', response.msg);
        }
      } catch (error) {
        console.error('获取评论失败:', error);
     
      }
    },
    // 移除评论内容中的@用户名前缀
    removeAtUserPrefix(content) {
      if (!content) return '';
      // 匹配@用户名 格式的内容并移除
      return content.replace(/^@[\u4e00-\u9fa5_a-zA-Z0-9]+\s*/, '');
    },
    async submitComment() {
      if (!this.commentContent.trim()) {
        return;
      }

      if (!this.isUserLoggedIn) {
        this.$message.warning('请先登录');
        return;
      }

      try {
        const data = {
          contentId: this.scenicId,
          contentType: 'scenic',
          content: this.commentContent,
          parentId: null,
          replierId: null
        };

        const response = await addScenicComment(data);
        if (response.code === 200) {
          this.$message.success('评论发表成功');
          this.commentContent = '';
          // 重新加载评论
          this.fetchComments();
        } else {
          this.$message.error(response.msg || '评论发表失败');
        }
      } catch (error) {
        console.error('评论发表失败:', error);
      
      }
    },
    async submitReply(parentComment) {
      if (!this.replyContent.trim()) {
        return;
      }

      if (!this.isUserLoggedIn) {
        this.$message.warning('请先登录');
        return;
      }

      try {
        // 移除回复内容中的@用户名前缀
        const cleanContent = this.removeAtUserPrefix(this.replyContent);
        
        const data = {
          contentId: this.scenicId,
          contentType: 'scenic',
          content: cleanContent,
          parentId: parentComment.id,
          replierId: this.replyToUser ? this.replyToUser.userId : parentComment.userId
        };

        const response = await addScenicComment(data);
        if (response.code === 200) {
          this.$message.success('回复发表成功');
          this.replyContent = '';
          this.cancelReply(parentComment);
          // 重新加载评论
          this.fetchComments();
        } else {
          this.$message.error(response.msg || '回复发表失败');
        }
      } catch (error) {
        console.error('回复发表失败:', error);
     
      }
    },
    async deleteComment(id) {
      try {
        const response = await deleteScenicComment(id);
        if (response.code === 200) {
          this.$message.success('评论删除成功');
          // 重新加载评论
          this.fetchComments();
        } else {
          this.$message.error(response.msg || '评论删除失败');
        }
      } catch (error) {
        console.error('评论删除失败:', error);
      
      }
    },
    async toggleLike(comment) {
      if (!this.isUserLoggedIn) {
        this.$message.warning('请先登录后才能点赞');
        return;
      }
      
      // 防止重复点击
      if (comment._likeLoading) {
        return;
      }
      
      // 设置加载状态
      this.$set(comment, '_likeLoading', true);
      
      try {
        // 获取正确的元素ID
        const isChild = comment.parentId > 0;
        const elementId = isChild ? `thumb-child-${comment.id}` : `thumb-parent-${comment.id}`;
        
        // 调用API
        const response = await toggleCommentUpvote(comment.id);
        
        if (response.code === 200) {
          // 使用服务器返回的实际数据更新状态
          const newState = response.data.upvoteFlag;
          const newCount = response.data.upvoteCount;
          
          // 强制更新点赞状态和数量 - 确保Vue能检测到变化
          this.$set(comment, 'upvoteFlag', newState);
          this.$set(comment, 'upvoteCount', newCount);
          
          console.log('点赞状态更新:', comment.id, newState, newCount);
          
          // 直接操作DOM确保样式和文本内容更新
          this.$nextTick(() => {
            const thumbEl = document.querySelector(`#${elementId}`);
            const countEl = thumbEl ? thumbEl.nextElementSibling : null;
            
            if (thumbEl) {
              if (newState) {
                // 点赞成功
                thumbEl.style.color = '#409EFF';
                thumbEl.style.transform = 'scale(1.2)';
                thumbEl.style.textShadow = '0 0 5px rgba(64, 158, 255, 0.5)';
                thumbEl.classList.add('thumb-animation');
                
                if (countEl) {
                  countEl.style.color = '#409EFF';
                  countEl.style.fontWeight = 'bold';
                  countEl.textContent = '1'; // 强制设置文本内容为1
                }
                
                this.$message.success('点赞成功');
                
                setTimeout(() => {
                  thumbEl.classList.remove('thumb-animation');
                }, 1000);
              } else {
                // 取消点赞
                thumbEl.style.color = '#666';
                thumbEl.style.transform = 'none';
                thumbEl.style.textShadow = 'none';
                
                if (countEl) {
                  countEl.style.color = '#666';
                  countEl.style.fontWeight = 'normal';
                  countEl.textContent = '0'; // 强制设置文本内容为0
                }
                
                this.$message.success('已取消点赞');
              }
            }
            
            // 强制更新父组件
            this.$forceUpdate();
          });
        } else {
          this.$message.error(response.msg || '点赞操作失败');
        }
      } catch (error) {
        console.error('点赞操作失败:', error);
     
      } finally {
        // 清除加载状态
        this.$set(comment, '_likeLoading', false);
      }
    },
    // 查找原始评论对象
    findOriginalComment(commentId) {
      return this.comments.find(c => c.id === commentId);
    },
    replyTo(parentComment, childComment = null) {
      // 获取原始评论对象
      const originalComment = this.findOriginalComment(parentComment.id);
      if (!originalComment) {
        console.error('找不到原始评论对象');
        return;
      }
      
      // 关闭所有评论的回复框
      this.closeAllReplyInputs();
      
      // 显示当前评论的回复框
      this.$set(originalComment, 'showReplyInput', true);
      
      // 设置回复对象
      this.replyToUser = childComment || { userId: parentComment.userId, userName: parentComment.userName };
      this.replyToComment = originalComment;
      
      // 不再添加@用户名前缀
      this.replyContent = '';
      
      // 聚焦到回复输入框
      this.$nextTick(() => {
        const replyInput = document.querySelector('.reply-area .el-textarea__inner');
        if (replyInput) {
          replyInput.focus();
        }
      });
    },
    // 回复子评论的方法
    replyToChild(parentComment, childComment) {
      if (!childComment) return;
      
      console.log('回复子评论:', childComment.id, childComment.userName);
      
      // 关闭所有评论的回复框
      this.closeAllReplyInputs();
      
      // 设置当前激活的子评论
      this.activeChildComment = childComment;
      
      // 设置回复对象
      this.replyToUser = { userId: childComment.userId, userName: childComment.userName };
      this.replyToComment = parentComment;
      
      // 清空回复内容
      this.replyContent = '';
      
      // 聚焦到子评论回复输入框
      this.$nextTick(() => {
        setTimeout(() => {
          const childReplyInput = document.querySelector('.child-reply-area .el-textarea__inner');
          console.log('找到子评论回复框:', !!childReplyInput);
          if (childReplyInput) {
            childReplyInput.focus();
          }
        }, 100);
      });
    },
    // 取消子评论回复
    cancelReplyChild() {
      console.log('取消子评论回复');
      this.activeChildComment = null;
      this.replyContent = '';
      this.replyToUser = null;
    },
    // 提交子评论回复
    async submitReplyChild(parentComment, childComment) {
      if (!this.replyContent.trim()) {
        return;
      }

      if (!this.isUserLoggedIn) {
        this.$message.warning('请先登录');
        return;
      }

      try {
        const data = {
          contentId: this.scenicId,
          contentType: 'scenic',
          content: this.replyContent,
          parentId: parentComment.id,
          replierId: childComment.userId
        };

        const response = await addScenicComment(data);
        if (response.code === 200) {
          this.$message.success('回复发表成功');
          this.replyContent = '';
          this.activeChildComment = null; // 清除当前激活的子评论
          // 重新加载评论
          this.fetchComments();
        } else {
          this.$message.error(response.msg || '回复发表失败');
        }
      } catch (error) {
        console.error('回复发表失败:', error);
      
      }
    },
    // 关闭所有回复输入框
    closeAllReplyInputs() {
      // 关闭所有父评论的回复框
      this.comments.forEach(c => {
        this.$set(c, 'showReplyInput', false);
      });
      
      // 清除当前激活的子评论
      this.activeChildComment = null;
    },
    cancelReply(comment) {
      // 获取原始评论对象
      const originalComment = this.findOriginalComment(comment.id);
      if (originalComment) {
        this.$set(originalComment, 'showReplyInput', false);
      }
      this.replyContent = '';
      this.replyToUser = null;
      this.replyToComment = null;
    },
    isCurrentUser(userId) {
      return this.isUserLoggedIn && this.userInfo.id === userId;
    },
    handlePageChange(page) {
      this.currentPage = page;
      // 使用分页查询接口
      this.queryComments();
    },
    async queryComments() {
      try {
        const params = {
          contentId: this.scenicId,
          contentType: 'scenic',
          pageNum: this.currentPage,
          pageSize: this.pageSize
        };
        
        const response = await queryScenicComments(params);
        if (response.code === 200) {
          this.comments = response.data || [];
          this.total = response.total || 0;
          
          // 初始化回复框显示状态并处理评论内容
          this.comments.forEach(comment => {
            this.$set(comment, 'showReplyInput', false);
            
            // 处理子评论内容，移除@用户名前缀
            if (comment.commentChildVOS && comment.commentChildVOS.length > 0) {
              comment.commentChildVOS.forEach(childComment => {
                childComment.content = this.removeAtUserPrefix(childComment.content);
                // 为每个子评论初始化showReplyInput属性
                this.$set(childComment, 'showReplyInput', false);
              });
              
              // 对子评论按时间排序（旧的在前，新的在后）
              comment.commentChildVOS.sort((a, b) => {
                const timeA = new Date(a.createTime).getTime();
                const timeB = new Date(b.createTime).getTime();
                return timeA - timeB;
              });
            }
          });
        } else {
          this.$message.error(response.msg || '获取评论失败');
        }
      } catch (error) {
        console.error('获取评论失败:', error);
       
      }
    },
    formatCommentTime(timestamp) {
      if (!timestamp) return '';
      
      const date = new Date(timestamp);
      const now = new Date();
      const diff = now - date;
      
      // 小于1分钟
      if (diff < 60000) {
        return '刚刚';
      }
      // 小于1小时
      if (diff < 3600000) {
        return `${Math.floor(diff / 60000)}分钟前`;
      }
      // 小于24小时
      if (diff < 86400000) {
        return `${Math.floor(diff / 3600000)}小时前`;
      }
      // 小于30天
      if (diff < 2592000000) {
        return `${Math.floor(diff / 86400000)}天前`;
      }
      
      // 大于30天显示具体日期
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      return `${year}-${month}-${day}`;
    }
  }
};
</script>

<style scoped>
.scenic-comments {
  padding: 20px 0;
}

.comment-input-area {
  display: flex;
  margin-bottom: 30px;
  background-color: #f8f8f8;
  padding: 15px;
  border-radius: 4px;
}

.comment-input-wrapper {
  margin-left: 15px;
  flex: 1;
}

.comment-actions {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.word-count {
  color: #999;
  font-size: 12px;
}

.comment-list {
  margin-top: 20px;
}

.comment-item {
  display: flex;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.avatar-container {
  flex-shrink: 0;
}

.comment-content {
  margin-left: 15px;
  flex: 1;
}

.comment-header {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}

.username {
  font-weight: bold;
  color: #333;
  margin-right: 8px;
}

.user-tag {
  display: inline-block;
  font-size: 12px;
  color: #fff;
  background-color: #409EFF;
  padding: 0 6px;
  border-radius: 10px;
  margin-right: 8px;
  line-height: 18px;
}

.comment-text {
  line-height: 1.6;
  margin-bottom: 10px;
  word-break: break-all;
}

.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.comment-actions-btns {
  display: flex;
  gap: 15px;
}

.action-btn {
  cursor: pointer;
  color: #666;
}

.action-btn:hover {
  color: #409EFF;
}

.like-btn.is-liked {
  color: #409EFF;
}

.thumbs-up {
  transform: scale(1.2);
  transition: transform 0.2s ease;
  color: #409EFF;
  text-shadow: 0 0 5px rgba(64, 158, 255, 0.5);
}

.count-liked {
  color: #409EFF;
  font-weight: bold;
}

.delete-btn:hover {
  color: #F56C6C;
}

.action-btn i {
  margin-right: 3px;
}

.reply-area,
.child-reply-area {
  margin-top: 10px;
  margin-bottom: 15px;
  background-color: #f8f8f8;
  padding: 10px;
  border-radius: 4px;
}

.child-reply-area {
  margin-left: 30px;
  background-color: #f0f0f0;
}

.reply-actions {
  margin-top: 8px;
  text-align: right;
}

.child-comments {
  margin-top: 15px;
  background-color: #f9f9f9;
  border-radius: 4px;
  padding: 10px;
}

.child-comment-item {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #eee;
}

.child-comment-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.child-comment-content {
  flex: 1;
}

.child-comment-header {
  margin-bottom: 5px;
  font-size: 13px;
  display: flex;
  align-items: center;
  flex-wrap: nowrap;
}

.replier-info, .replied-info {
  display: flex;
  align-items: center;
  white-space: nowrap;
}

.replier-info .el-avatar, .replied-info .el-avatar {
  margin-right: 5px;
  flex-shrink: 0;
}

.reply-text {
  color: #999;
  margin: 0 8px;
  flex-shrink: 0;
}

.replier-name {
  font-weight: bold;
  color: #333;
  margin-right: 8px;
}

.child-comment-text {
  line-height: 1.5;
  margin-top: 5px;
  margin-bottom: 8px;
  font-size: 14px;
  padding-left: 30px; /* 添加左侧缩进，使内容与用户名对齐 */
}

.child-comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
  padding-left: 30px; /* 添加左侧缩进，使底部操作与内容对齐 */
}

.time {
  color: #999;
}

.no-comments {
  margin: 40px 0;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.thumb-animation {
  animation: thumbs-up-animation 0.5s ease;
}

@keyframes thumbs-up-animation {
  0% { transform: scale(1); }
  50% { transform: scale(1.5); }
  100% { transform: scale(1.2); }
}

@media (max-width: 768px) {
  .comment-input-area {
    flex-direction: column;
  }
  
  .comment-input-wrapper {
    margin-left: 0;
    margin-top: 10px;
  }
  
  .comment-footer {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .comment-actions-btns {
    margin-bottom: 5px;
  }
  
  .child-comment-footer {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .child-comment-header {
    flex-direction: row;
    align-items: center;
    flex-wrap: wrap;
    gap: 5px;
  }
  
  .replier-info, .replied-info {
    margin-bottom: 0;
    margin-right: 0;
  }
  
  .reply-text {
    margin: 0 5px;
  }
  
  .child-comment-text {
    padding-left: 0;
    margin-top: 8px;
  }
  
  .child-comment-footer {
    padding-left: 0;
  }
  
  /* 移动端下的头像大小调整 */
  .replier-info .el-avatar, .replied-info .el-avatar {
    width: 20px !important;
    height: 20px !important;
  }
  
  /* 移动端下的用户标签样式调整 */
  .user-tag {
    font-size: 10px;
    padding: 0 4px;
    line-height: 16px;
  }
}
</style> 