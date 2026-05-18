<template>
  <div class="scenic-tickets">
    <div v-if="tickets.length === 0" class="no-tickets">
      暂无票价信息
    </div>
    <div v-else class="tickets-list">
      <div v-for="(ticket, index) in tickets" :key="index" class="ticket-item">
        <div class="ticket-image">
          <img :src="ticket.coverImage" :alt="ticket.ticketType" />
        </div>
        <div class="ticket-info">
          <div class="ticket-type">{{ ticket.ticketType }}</div>
          <div class="ticket-price">¥{{ ticket.price }}</div>
          <div class="ticket-stock">剩余票数: <span :class="{'low-stock': ticket.quantity > 0 && ticket.quantity <= 10}">{{ ticket.quantity }}</span></div>
          <div class="ticket-desc">{{ ticket.description }}</div>
          <div class="ticket-action">
            <div v-if="ticket.quantity <= 0" class="sold-out">售罄</div>
            <div v-else class="ticket-operation">
              <div class="ticket-controls">
                <div class="ticket-quantity">
                  <span class="quantity-label">数量：</span>
                  <el-input-number 
                    v-model="ticket.selectedCount" 
                    :min="1" 
                    :max="ticket.quantity"
                    size="mini"
                    :controls-position="'right'"
                    @change="handleQuantityChange(ticket)"
                  ></el-input-number>
                </div>
                <el-button 
                  type="primary" 
                  size="mini" 
                  class="pay-button"
                  :disabled="ticket.selectedCount <= 0"
                  @click="showPayConfirm(ticket)"
                >
                  购票
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 支付确认对话框 -->
    <el-dialog
      title="订单确认"
      :visible.sync="payDialogVisible"
      width="400px"
      center
      :close-on-click-modal="false"
      :close-on-press-escape="!payLoading"
    >
      <div class="pay-confirm-content">
        <div class="pay-info-item">
          <span class="label">景区名称：</span>
          <span class="value">{{ scenicName }}</span>
        </div>
        <div class="pay-info-item">
          <span class="label">票种：</span>
          <span class="value">{{ currentTicket ? currentTicket.ticketType : '' }}</span>
        </div>
        <div class="pay-info-item">
          <span class="label">数量：</span>
          <span class="value">{{ currentTicket ? currentTicket.selectedCount : 0 }}张</span>
        </div>
        <div class="pay-info-item">
          <span class="label">单价：</span>
          <span class="value">¥{{ currentTicket ? currentTicket.price : 0 }}</span>
        </div>
        <div class="pay-info-item total-amount">
          <span class="label">总金额：</span>
          <span class="value price">¥{{ totalAmount }}</span>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="payDialogVisible = false" :disabled="payLoading">取 消</el-button>
        <el-button type="primary" :loading="payLoading" @click="handlePay">
          {{ payLoading ? '处理中...' : '确认支付' }}
        </el-button>
      </div>
    </el-dialog>
    
    <!-- 支付表单容器 -->
    <div id="alipay-container" style="display:none;"></div>
    
    <!-- 支付宝iframe，避免白屏问题 -->
    <iframe id="alipay-iframe" style="width:100%;height:600px;border:none;display:none;"></iframe>
  </div>
</template>

<script>
import { queryTicketPrices } from '@/api/ticketPrice';
import { createOrder } from '@/api/order';
import { createAlipayOrder, queryAlipayOrder } from '@/api/pay';
import { mapActions } from 'vuex';

export default {
  name: 'ScenicTickets',
  props: {
    scenicId: {
      type: [String, Number],
      required: true
    },
    scenicName: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      tickets: [],
      payDialogVisible: false,
      currentTicket: null,
      payLoading: false
    };
  },
  computed: {
    totalAmount() {
      if (!this.currentTicket) return '0.00';
      return (this.currentTicket.price * this.currentTicket.selectedCount).toFixed(2);
    }
  },
  created() {
    this.fetchTickets();
  },
  methods: {
    ...mapActions(['getUserInfo']),
    async fetchTickets() {
      try {
        const params = {
          scenicAreaId: this.scenicId,
          pageNum: 1,
          pageSize: 50
        };
        const response = await queryTicketPrices(params);
        if (response.code === 200) {
          this.tickets = response.data.map(ticket => ({
            ...ticket,
            selectedCount: ticket.quantity > 0 ? 1 : 0
          }));
        } else {
          this.$message.error(response.msg || '获取票价信息失败');
        }
      } catch (error) {
        console.error('获取票价信息失败:', error);
   
      }
    },
    
    handleQuantityChange(ticket) {
      // 确保不超过最大数量
      if (ticket.selectedCount > ticket.quantity) {
        ticket.selectedCount = ticket.quantity;
        this.$message.warning(`该票种最多可购买${ticket.quantity}张`);
      }
    },
    
    // 显示支付确认对话框
    showPayConfirm(ticket) {
      // 检查用户是否已登录
      if (!this.$store.getters.isLoggedIn) {
        this.$message.warning('请先登录后再购票');
        this.$router.push('/login?redirect=' + encodeURIComponent(this.$route.fullPath));
        return;
      }
      
      this.currentTicket = ticket;
      this.payDialogVisible = true;
    },

    // 记录详细错误信息，方便调试
    logError(message, error) {
      console.error(message, error);
      console.error('错误详情:', error.response || error.message || error);
    },

    // 处理支付
    async handlePay() {
      if (!this.currentTicket) return;
      
      this.payLoading = true;
      try {
        // 1. 创建订单
        const orderData = {
          scenicAreaId: parseInt(this.scenicId) || this.scenicId,
          userId: this.$store.getters.userId,
          ticketPriceId: this.currentTicket.id,
          ticketCount: this.currentTicket.selectedCount
        };
        
        // 打印请求参数
        console.log('创建订单请求参数:', orderData);
        
        const orderRes = await createOrder(orderData);
        
        // 打印响应结果
        console.log('创建订单响应结果:', orderRes);
        
        if (orderRes.code !== 200) {
          this.$message.error(orderRes.msg || '创建订单失败');
          this.payLoading = false;
          return;
        }
        
        const orderNo = orderRes.data;
        
        // 关闭对话框
        this.payDialogVisible = false;
        
        // 添加通知提示
        this.$notify({
          title: '订单创建成功',
          message: '正在跳转到支付页面，请稍候...',
          type: 'success',
          duration: 3000
        });
        
        // 延迟一会儿再跳转，让用户有时间看到通知
        setTimeout(() => {
          // 跳转到支付页面
          this.$router.push({
            path: '/user/payment/alipay',
            query: { orderNo }
          });
          
          // 跳转后设置loading为false
          this.payLoading = false;
        }, 1000);
        
      } catch (error) {
        this.logError('支付过程发生错误:', error);
        this.$message.error('支付请求异常，请稍后再试');
        this.payLoading = false;
      }
    }
  }
};
</script>

<style scoped>
.scenic-tickets {
  padding: 10px 0;
}

.no-tickets {
  text-align: center;
  padding: 40px 0;
  color: #999;
  font-size: 16px;
}

.tickets-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.ticket-item {
  display: flex;
  border: 1px solid #eee;
  border-radius: 6px;
  overflow: hidden;
  transition: all 0.3s;
  box-shadow: 0 2px 8px 0 rgba(0, 0, 0, 0.05);
}

.ticket-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 3px 8px 0 rgba(0, 0, 0, 0.1);
}

.ticket-image {
  width: 120px;
  height: 120px;
  overflow: hidden;
  flex-shrink: 0;
}

.ticket-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ticket-info {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.ticket-type {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 6px;
}

.ticket-price {
  font-size: 18px;
  color: #ff6b6b;
  font-weight: bold;
  margin-bottom: 6px;
}

.ticket-desc {
  font-size: 13px;
  color: #666;
  margin-bottom: 12px;
  line-height: 1.4;
}

.ticket-stock {
  font-size: 13px;
  color: #666;
  margin-bottom: 6px;
}

.low-stock {
  color: #ff6b6b;
  font-weight: bold;
}

.ticket-action {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.sold-out {
  background-color: #f5f5f5;
  color: #999;
  padding: 5px 15px;
  border-radius: 4px;
  font-size: 14px;
}

.ticket-operation {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  width: 100%;
}

.ticket-controls {
  display: flex;
  align-items: center;
}

.ticket-quantity {
  display: flex;
  align-items: center;
}

.quantity-label {
  margin-right: 5px;
  color: #666;
  font-size: 13px;
}

.pay-button {
  margin-left: 10px;
  background-color: #0f9876;
  border-color: #0f9876;
  height: 28px;
  line-height: 1;
  padding: 0 15px;
}

.pay-button:hover {
  background-color: #5BC0C9;
  border-color: #5BC0C9;
}

/* 支付确认对话框样式 */
.pay-confirm-content {
  padding: 10px 0;
}

.pay-info-item {
  display: flex;
  margin-bottom: 15px;
  font-size: 14px;
}

.pay-info-item .label {
  width: 80px;
  color: #666;
}

.pay-info-item .value {
  flex: 1;
  color: #333;
}

.total-amount {
  font-size: 16px;
  font-weight: bold;
  border-top: 1px dashed #eee;
  padding-top: 15px;
}

.price {
  color: #ff6b6b;
}

/* 调整el-input-number样式 */
.ticket-quantity >>> .el-input-number {
  width: 90px;
}

.ticket-quantity >>> .el-input__inner {
  height: 28px;
  line-height: 28px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .ticket-item {
    flex-direction: column;
  }

  .ticket-image {
    width: 100%;
    height: 160px;
  }

  .ticket-controls {
    width: 100%;
    justify-content: space-between;
  }
  
  .ticket-quantity {
    flex: 1;
  }
  
  .pay-button {
    flex: 0 0 auto;
  }
}

@media (max-width: 480px) {
  .ticket-image {
    height: 130px;
  }
  
  .ticket-info {
    padding: 8px;
  }

  .ticket-type {
    font-size: 15px;
  }

  .ticket-price {
    font-size: 16px;
  }

  .ticket-desc {
    font-size: 12px;
    margin-bottom: 10px;
  }
}
</style> 