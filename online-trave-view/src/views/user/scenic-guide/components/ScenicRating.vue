<template>
  <div class="scenic-rating">
    <!-- 评分统计 -->
    <div class="rating-summary">
      <div class="rating-score">
        <div class="score-number">{{ averageScore.toFixed(1) }}</div>
        <div class="score-stars">
          <el-rate
            v-model="averageScore"
            disabled
            show-score
            text-color="#ff9900"
            score-template=""
          ></el-rate>
          <div class="total-ratings">{{ totalRatings }}条评分</div>
        </div>
      </div>
      <div class="rating-distribution">
        <div class="rating-bar" v-for="(item, index) in ratingDistribution" :key="index">
          <span class="star-level">{{ 5 - index }}星</span>
          <div class="progress-bar">
            <div class="progress" :style="{ width: item.percentage + '%' }"></div>
          </div>
          <span class="percentage">{{ item.percentage }}%</span>
        </div>
      </div>
    </div>

    <!-- 用户评分 -->
    <div class="user-rating">
      <h3>我的评分</h3>
      <div class="rating-form">
        <div v-if="hasRated" class="user-rated">
          <div class="rating-stars">
            <el-rate
              v-model="userRating"
              disabled
              :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
            ></el-rate>
            <span class="rating-text">{{ ratingText }}</span>
          </div>
          <div class="rated-tip">您已完成评分，感谢您的参与！</div>
        </div>
        <div v-else class="rating-stars">
          <el-rate
            v-model="userRating"
            :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
            @change="submitRating"
          ></el-rate>
          <span class="rating-text">{{ ratingText }}</span>
          <div v-if="!isUserLoggedIn" class="login-tip">请登录后进行评分</div>
        </div>
      </div>
    </div>
    
    <!-- 其他用户评分列表 -->
    <div class="other-ratings" v-if="userRatingsList.length > 0">
      <h3>其他用户评分</h3>
      <div class="rating-list">
        <div class="rating-item" v-for="(rating, index) in userRatingsList" :key="index">
          <div class="user-info">
            <el-avatar :size="40" :src="rating.userAvatar || defaultAvatar"></el-avatar>
            <span class="user-name">{{ rating.userName }}</span>
          </div>
          <div class="rating-content">
            <div class="rating-stars">
              <el-rate
                v-model="rating.score"
                disabled
                show-score
                text-color="#ff9900"
                score-template="{value}分"
              ></el-rate>
            </div>
            <div class="rating-time">评分于 {{ formatDate(rating.createTime) }}</div>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="no-ratings">
      <el-empty description="暂无其他用户评分"></el-empty>
    </div>
  </div>
</template>

<script>
import { submitScenicRating, queryScenicRatings } from '@/api/scenicRating';
import { mapState } from 'vuex';

export default {
  name: 'ScenicRating',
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
    ratingText() {
      const texts = ['', '很差', '较差', '一般', '较好', '很好'];
      return texts[Math.round(this.userRating)];
    },
    hasRated() {
      // 用户已评分且评分大于0
      return this.userRating > 0 && this.userRatingSubmitted;
    }
  },
  data() {
    return {
      averageScore: 0,
      totalRatings: 0,
      ratingDistribution: [
        { stars: 5, count: 0, percentage: 0 },
        { stars: 4, count: 0, percentage: 0 },
        { stars: 3, count: 0, percentage: 0 },
        { stars: 2, count: 0, percentage: 0 },
        { stars: 1, count: 0, percentage: 0 }
      ],
      userRating: 0,
      submitting: false,
      userRatingSubmitted: false, // 用户是否已提交评分
      userRatingsList: [], // 其他用户评分列表
      defaultAvatar: 'http://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png' // 默认头像
    };
  },
  created() {
    this.fetchRatings();
    this.fetchUserRating();
  },
  methods: {
    async fetchRatings() {
      try {
        // 查询所有评分记录
        const params = {
          scenicId: this.scenicId,
          pageNum: 1,
          pageSize: 1000 // 获取足够多的评分记录以计算统计信息
        };
        
        const response = await queryScenicRatings(params);
        if (response.code === 200 && response.data) {
          const ratings = response.data;
          this.totalRatings = ratings.length;
          
          // 计算平均分
          if (this.totalRatings > 0) {
            const sum = ratings.reduce((acc, curr) => acc + curr.score, 0);
            this.averageScore = sum / this.totalRatings;
          }
          
          // 计算评分分布
          const distribution = {1: 0, 2: 0, 3: 0, 4: 0, 5: 0};
          ratings.forEach(rating => {
            if (distribution[rating.score] !== undefined) {
              distribution[rating.score]++;
            }
          });
          
          // 更新评分分布
          this.ratingDistribution = [
            { stars: 5, count: distribution[5], percentage: this.getPercentage(distribution[5]) },
            { stars: 4, count: distribution[4], percentage: this.getPercentage(distribution[4]) },
            { stars: 3, count: distribution[3], percentage: this.getPercentage(distribution[3]) },
            { stars: 2, count: distribution[2], percentage: this.getPercentage(distribution[2]) },
            { stars: 1, count: distribution[1], percentage: this.getPercentage(distribution[1]) }
          ];
          
          // 获取其他用户的评分列表（排除当前用户）
          if (this.isUserLoggedIn) {
            this.userRatingsList = ratings.filter(rating => rating.userId !== this.userInfo.id);
          } else {
            this.userRatingsList = ratings;
          }
        } else {
          console.error('获取评分记录失败:', response.msg);
        }
      } catch (error) {
        console.error('获取评分记录失败:', error);
      }
    },
    getPercentage(count) {
      return this.totalRatings > 0 ? Math.round((count / this.totalRatings) * 100) : 0;
    },
    async fetchUserRating() {
      if (!this.isUserLoggedIn) return;
      
      try {
        const params = {
          scenicId: this.scenicId,
          userId: this.userInfo.id,
          pageNum: 1,
          pageSize: 1
        };
        
        const response = await queryScenicRatings(params);
        if (response.code === 200 && response.data && response.data.length > 0) {
          this.userRating = response.data[0].score || 0;
          this.userRatingSubmitted = true; // 用户已评分
        }
      } catch (error) {
        console.error('获取用户评分失败:', error);
      }
    },
    async submitRating(value) {
      // 如果用户未登录，提示登录
      if (!this.isUserLoggedIn) {
        this.$message.warning('请先登录');
        this.userRating = 0; // 重置评分
        return;
      }

      // 如果用户已评分，不允许再次评分
      if (this.userRatingSubmitted) {
        this.$message.warning('您已评分，不能重复评分');
        // 恢复之前的评分
        this.fetchUserRating();
        return;
      }

      // 确保评分有效
      if (value <= 0) {
        this.$message.warning('请选择评分');
        return;
      }

      this.submitting = true;
      try {
        const data = {
          scenicId: this.scenicId,
          userId: this.userInfo.id,
          score: value
        };

        const response = await submitScenicRating(data);
        if (response.code === 200) {
          this.$message.success('评分提交成功');
          this.userRatingSubmitted = true; // 标记用户已评分
          // 重新获取评分统计
          this.fetchRatings();
        } else {
          this.$message.error(response.msg || '评分提交失败');
          this.userRating = 0; // 重置评分
        }
      } catch (error) {
        console.error('评分提交失败:', error);
 
        this.userRating = 0; // 重置评分
      } finally {
        this.submitting = false;
      }
    },
    formatDate(dateString) {
      if (!dateString) return '';
      const date = new Date(dateString);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}:${String(date.getSeconds()).padStart(2, '0')}`;
    }
  }
};
</script>

<style scoped>
.scenic-rating {
  padding: 20px 0;
}

.rating-summary {
  display: flex;
  align-items: center;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 30px;
}

.rating-score {
  display: flex;
  align-items: center;
  margin-right: 40px;
}

.score-number {
  font-size: 48px;
  font-weight: bold;
  color: #FF9900;
  margin-right: 20px;
}

.score-stars {
  display: flex;
  flex-direction: column;
}

.total-ratings {
  margin-top: 5px;
  color: #999;
  font-size: 12px;
}

.rating-distribution {
  flex: 1;
}

.rating-bar {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.star-level {
  width: 40px;
  text-align: right;
  margin-right: 10px;
  font-size: 13px;
  color: #666;
}

.progress-bar {
  flex: 1;
  height: 10px;
  background-color: #eee;
  border-radius: 5px;
  overflow: hidden;
  margin-right: 10px;
}

.progress {
  height: 100%;
  background-color: #FF9900;
  border-radius: 5px;
}

.percentage {
  width: 40px;
  font-size: 13px;
  color: #666;
}

.user-rating {
  margin-top: 30px;
}

.user-rating h3, .other-ratings h3 {
  font-size: 18px;
  margin-bottom: 20px;
  font-weight: normal;
  color: #333;
}

.rating-form {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
}

.rating-stars {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.rating-text {
  margin-left: 10px;
  color: #FF9900;
}

.user-rated {
  color: #666;
}

.rated-tip {
  margin-top: 10px;
  color: #67C23A;
  font-size: 14px;
}

.login-tip {
  margin-left: 10px;
  color: #F56C6C;
  font-size: 14px;
}

/* 其他用户评分列表样式 */
.other-ratings {
  margin-top: 30px;
}

.rating-list {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 10px;
}

.rating-item {
  display: flex;
  padding: 15px;
  border-bottom: 1px solid #eee;
}

.rating-item:last-child {
  border-bottom: none;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 20px;
  min-width: 60px;
}

.user-name {
  margin-top: 8px;
  font-size: 14px;
  color: #333;
  text-align: center;
}

.rating-content {
  flex: 1;
}

.rating-time {
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.no-ratings {
  margin-top: 30px;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

@media (max-width: 768px) {
  .rating-summary {
    flex-direction: column;
    padding: 15px;
  }

  .rating-score {
    margin-right: 0;
    margin-bottom: 20px;
    width: 100%;
    justify-content: center;
  }

  .rating-distribution {
    width: 100%;
  }

  .rating-form {
    padding: 15px;
  }
  
  .rating-item {
    flex-direction: column;
  }
  
  .user-info {
    flex-direction: row;
    margin-right: 0;
    margin-bottom: 10px;
  }
  
  .user-name {
    margin-top: 0;
    margin-left: 10px;
  }
}
</style> 