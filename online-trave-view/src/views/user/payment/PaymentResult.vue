<template>
  <div class="payment-result">
    <div class="result-container">
      <div v-if="loading" class="loading-container">
        <i class="el-icon-loading"></i>
        <p>正在查询支付结果，请稍候...</p>
      </div>
      <div v-else>
        <div class="result-icon">
          <i :class="paymentSuccess ? 'el-icon-success success' : 'el-icon-error error'"></i>
        </div>
        <div class="result-title">
          {{ paymentSuccess ? '支付成功' : (isPending ? '等待支付' : '支付失败') }}
        </div>
        <div class="result-info">
          <div v-if="paymentSuccess" class="success-info">
            <p>订单号: {{ orderNo }}</p>
            <p v-if="alipayTradeNo">支付宝交易号: {{ alipayTradeNo }}</p>
            <p>支付金额: ¥{{ amount }}</p>
            <p>支付时间: {{ payTime }}</p>
          </div>
          <div v-else-if="isPending" class="pending-info">
            <p>订单号: {{ orderNo }}</p>
            <p>订单正在处理中，请勿关闭页面</p>
            <p>剩余查询次数: {{ remainingRetries }}</p>
          </div>
          <div v-else class="error-info">
            <p>{{ errorMessage || '支付过程中发生错误，请稍后重试' }}</p>
            <p v-if="orderNo">订单号: {{ orderNo }}</p>
          </div>
        </div>
        <div class="result-actions">
          <el-button type="primary" @click="viewOrder">查看订单</el-button>
          <el-button v-if="!paymentSuccess && !isPending" type="warning" @click="retryPayment">重新支付</el-button>
          <el-button @click="goHome">返回首页</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { queryAlipayOrder } from '@/api/pay';
import { getOrderByOrderNo } from '@/api/order';

export default {
  name: 'PaymentResult',
  data() {
    return {
      paymentSuccess: false,
      isPending: false,
      orderNo: '',
      alipayTradeNo: '',
      amount: '0.00',
      payTime: '',
      errorMessage: '',
      loading: true,
      pollInterval: null,
      retryCount: 0,
      maxRetries: 10,
      remainingRetries: 10,
      scenicId: ''
    };
  },
  created() {
    // 从URL参数获取订单号和支付宝交易号
    this.orderNo = this.$route.query.orderNo || this.$route.query.out_trade_no || '';
    this.alipayTradeNo = this.$route.query.trade_no || '';
    
    // 检查URL中是否包含支付状态参数
    const status = this.$route.query.status;
    
    if (status === 'success') {
      // 如果URL中指明了支付成功，直接设置成功状态
      this.paymentSuccess = true;
      this.isPending = false;
      this.loading = false;
      
      // 仍然查询订单详情，获取更多信息
      if (this.orderNo) {
        this.getOrderDetails();
      }
    } else if (status === 'fail') {
      // 如果URL中指明了支付失败，直接设置失败状态
      this.paymentSuccess = false;
      this.isPending = false;
      this.loading = false;
      this.errorMessage = this.$route.query.message || '支付未完成';
    } else {
      // 如果有订单号，查询支付结果
      if (this.orderNo) {
        this.checkPaymentResult();
      } else {
        this.errorMessage = '未找到订单信息';
        this.loading = false;
      }
    }
  },
  beforeDestroy() {
    // 清除轮询定时器
    if (this.pollInterval) {
      clearInterval(this.pollInterval);
    }
  },
  methods: {
    // 查询支付结果
    async checkPaymentResult() {
      try {
        // 查询支付宝订单状态
        console.log('查询订单状态:', this.orderNo);
        const payResult = await queryAlipayOrder(this.orderNo);
        console.log('支付查询结果:', payResult);
        
        if (payResult.code === 200) {
          // 后端返回的是JSON字符串，需要解析
          let responseData;
          try {
            // 尝试解析JSON字符串
            responseData = typeof payResult.data === 'string' 
              ? JSON.parse(payResult.data) 
              : payResult.data;
              
            console.log('解析后的支付结果数据:', responseData);
          } catch (parseError) {
            console.error('解析支付结果数据失败:', parseError);
            this.paymentSuccess = false;
            this.isPending = false;
            this.errorMessage = '处理支付结果数据失败';
            this.loading = false;
            return;
          }
          
          // 获取交易状态
          const alipayResponse = responseData.alipay_trade_query_response;
          if (!alipayResponse) {
            this.paymentSuccess = false;
            this.isPending = false;
            this.errorMessage = '支付结果数据不完整';
            this.loading = false;
            return;
          }
          
          const tradeStatus = alipayResponse.trade_status;
          
          if (tradeStatus === 'TRADE_SUCCESS' || tradeStatus === 'TRADE_FINISHED') {
            // 支付成功
            this.paymentSuccess = true;
            this.isPending = false;
            
            // 从支付宝响应中提取信息
            this.amount = alipayResponse.total_amount || '0.00';
            this.payTime = alipayResponse.send_pay_date || new Date().toLocaleString();
            this.alipayTradeNo = alipayResponse.trade_no || '';
            
            // 尝试更新订单状态 - 即使前一步骤中可能已经更新过，也再次确认
            try {
              this.updateOrderStatus(alipayResponse.trade_no, alipayResponse.total_amount);
            } catch (e) {
              console.error('更新订单状态失败:', e);
            }
            
            // 获取订单详情
            const orderResult = await getOrderByOrderNo(this.orderNo);
            if (orderResult.code === 200) {
              const orderData = orderResult.data;
              // 如果订单数据中有这些字段，优先使用订单数据
              if (orderData.amount) this.amount = orderData.amount;
              if (orderData.paymentTime) this.payTime = orderData.paymentTime;
              if (orderData.alipayTradeNo) this.alipayTradeNo = orderData.alipayTradeNo;
              // 保存景区ID，用于重新支付
              this.scenicId = orderData.scenicAreaId;
            }
            
            // 清除轮询
            if (this.pollInterval) {
              clearInterval(this.pollInterval);
            }
          } else if (tradeStatus === 'WAIT_BUYER_PAY') {
            // 等待支付
            this.isPending = true;
            this.paymentSuccess = false;
            this.remainingRetries = this.maxRetries - this.retryCount;
            
            // 如果还有重试次数，继续轮询
            if (this.retryCount < this.maxRetries) {
              this.retryCount++;
              if (!this.pollInterval) {
                this.pollInterval = setInterval(() => {
                  this.checkPaymentResult();
                }, 5000); // 5秒钟查询一次
              }
            } else {
              // 超过最大重试次数，停止轮询
              if (this.pollInterval) {
                clearInterval(this.pollInterval);
              }
            }
          } else {
            // 支付失败
            this.paymentSuccess = false;
            this.isPending = false;
            this.errorMessage = '支付失败，状态：' + tradeStatus;
            
            // 清除轮询
            if (this.pollInterval) {
              clearInterval(this.pollInterval);
            }
          }
        } else {
          // 查询失败
          this.paymentSuccess = false;
          this.isPending = false;
          this.errorMessage = payResult.message || '查询支付结果失败';
        }
      } catch (error) {
        console.error('查询支付结果异常:', error);
        this.paymentSuccess = false;
        this.isPending = false;
        this.errorMessage = '查询支付结果发生异常';
      } finally {
        this.loading = false;
      }
    },
    
    // 重新发起支付
    retryPayment() {
      this.$router.push({
        path: '/user/payment/alipay',
        query: { orderNo: this.orderNo }
      });
    },
    
    // 查看订单详情
    viewOrder() {
      this.$router.push({
        path: '/user/user-center/my-orders',
        query: { orderNo: this.orderNo }
      });
    },
    
    // 返回首页
    goHome() {
      this.$router.push('/user');
    },
    
    // 获取订单详情
    async getOrderDetails() {
      try {
        const orderResult = await getOrderByOrderNo(this.orderNo);
        if (orderResult.code === 200) {
          const orderData = orderResult.data;
          this.amount = orderData.amount || '0.00';
          this.payTime = orderData.paymentTime || new Date().toLocaleString();
          this.alipayTradeNo = orderData.alipayTradeNo || this.alipayTradeNo;
          this.scenicId = orderData.scenicAreaId;
        }
      } catch (error) {
        console.error('获取订单详情失败:', error);
      }
    },
    
    // 添加更新订单状态的方法
    async updateOrderStatus(tradeNo, amount) {
      if (!this.orderNo || !tradeNo || !amount) {
        console.error('更新订单状态缺少必要参数');
        return;
      }
      
      try {
        // 可以调用后端接口来手动更新订单状态
        const response = await this.$request({
          url: '/order/updatePaymentStatus',
          method: 'post',
          data: {
            orderNo: this.orderNo,
            tradeNo: tradeNo,
            amount: amount
          }
        });
        
        if (response && response.code === 200) {
          console.log('订单状态更新成功');
        } else {
          // 如果订单已支付，也视为正常情况
          if (response && response.message && response.message.includes('订单已支付')) {
            console.log('订单已经是已支付状态，无需更新');
          } else {
            console.warn('订单状态更新失败:', response && response.message);
          }
        }
      } catch (error) {
        // 处理错误，如果是"订单已支付"的错误，视为正常情况
        if (error.response && error.response.data && 
            error.response.data.message && 
            error.response.data.message.includes('订单已支付')) {
          console.log('订单已经是已支付状态，无需更新');
        } else {
          console.error('调用更新订单状态接口失败:', error);
        }
      }
    }
  }
};
</script>

<style scoped>
.payment-result {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 500px;
  padding: 20px;
}

.result-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 40px;
  text-align: center;
  width: 100%;
  max-width: 500px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200px;
}

.loading-container i {
  font-size: 36px;
  color: #409EFF;
  margin-bottom: 20px;
}

.result-icon {
  font-size: 72px;
  margin-bottom: 20px;
}

.result-icon .success {
  color: #67c23a;
}

.result-icon .error {
  color: #f56c6c;
}

.result-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #303133;
}

.result-info {
  margin-bottom: 30px;
  text-align: left;
  background-color: #f8f8f8;
  padding: 15px;
  border-radius: 4px;
}

.result-info p {
  margin: 10px 0;
  color: #606266;
  font-size: 14px;
}

.error-info {
  color: #f56c6c;
}

.pending-info {
  color: #e6a23c;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .result-container {
    padding: 30px 20px;
  }
  
  .result-icon {
    font-size: 60px;
  }
  
  .result-title {
    font-size: 20px;
  }
  
  .result-actions {
    flex-direction: column;
  }
}
</style> 