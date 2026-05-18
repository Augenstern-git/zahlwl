<template>
  <div class="alipay-redirect-container">
    <div v-if="loading" class="loading-container">
      <el-card class="loading-card">
        <div class="loading-content">
          <i class="el-icon-loading loading-icon"></i>
          <div class="loading-text">正在加载支付页面，请稍候...</div>
        </div>
      </el-card>
    </div>

    <div v-if="error" class="error-container">
      <el-card class="error-card">
        <div class="error-content">
          <i class="el-icon-error error-icon"></i>
          <div class="error-title">支付加载失败</div>
          <div class="error-message">{{ errorMessage }}</div>
          <div class="error-actions">
            <el-button type="primary" @click="retryPayment">重新加载</el-button>
            <el-button @click="goBack">返回订单</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 用于加载支付宝表单的容器 -->
    <div v-show="!loading && !error" ref="paymentContainer" class="payment-container"></div>
  </div>
</template>

<script>
import { getOrderByOrderNo } from '@/api/order';
import { createAlipayOrder } from '@/api/pay';

export default {
  name: 'AlipayRedirect',
  data() {
    return {
      loading: true,
      error: false,
      errorMessage: '',
      orderNo: '',
      paymentForm: ''
    };
  },
  created() {
    // 从路由参数获取订单号
    this.orderNo = this.$route.query.orderNo;
    
    if (!this.orderNo) {
      this.setError('订单号不能为空');
      return;
    }
    
    this.loadPayment();
  },
  methods: {
    async loadPayment() {
      this.loading = true;
      this.error = false;
      
      try {
        // 获取订单信息和支付表单
        const res = await getOrderByOrderNo(this.orderNo);
        
        if (res.code !== 200) {
          this.setError(res.message || '获取订单信息失败');
          return;
        }
        
        // 后端直接返回订单对象，而不是包含order字段的对象
        const order = res.data;
        
        if (!order) {
          this.setError('订单信息不完整');
          return;
        }
        
        // 检查订单状态
        if (order.paymentStatus === 1) {
          // 订单已支付，跳转到支付成功页面
          this.$router.replace({
            path: '/user/payment/result',
            query: { 
              orderNo: this.orderNo,
              status: 'success'
            }
          });
          return;
        }
        
        // 调用支付接口
        await this.getPayForm();
        
      } catch (error) {
        console.error('加载支付信息失败:', error);
        this.setError('网络错误，请稍后重试');
      }
    },
    
    async getPayForm() {
      try {
        console.log('开始获取支付表单，订单号:', this.orderNo);
        
        const res = await createAlipayOrder(this.orderNo);
        
        console.log('支付表单请求结果:', res);
        
        if (res.code !== 200) {
          this.setError(res.message || '获取支付表单失败');
          return;
        }
        
        // 获取支付表单HTML
        const formHtml = res.data;
        
        if (!formHtml) {
          this.setError('支付表单内容为空');
          console.error('支付表单内容为空', res);
          return;
        }
        
        console.log('获取到支付表单，准备渲染');
        
        // 将支付表单插入到页面
        this.renderPayForm(formHtml);
        
      } catch (error) {
        console.error('获取支付表单失败:', error);
        // 显示更详细的错误信息
        const errorMsg = error.response 
          ? `获取支付表单失败: ${error.response.status} - ${error.response.data?.message || error.message}` 
          : `获取支付表单失败: ${error.message}`;
        this.setError(errorMsg);
      }
    },
    
    renderPayForm(formHtml) {
      this.loading = false;
      
      // 使用nextTick确保DOM已更新
      this.$nextTick(() => {
        const container = this.$refs.paymentContainer;
        if (container) {
          container.innerHTML = formHtml;
          
          // 自动提交表单
          const form = container.querySelector('form');
          if (form) {
            form.submit();
          } else {
            this.setError('支付表单加载失败');
          }
        }
      });
    },
    
    setError(message) {
      this.loading = false;
      this.error = true;
      this.errorMessage = message || '加载支付页面失败';
    },
    
    retryPayment() {
      this.loadPayment();
    },
    
    goBack() {
      // 返回上一页或我的订单页面
      if (window.history.length > 1) {
        this.$router.go(-1);
      } else {
        this.$router.push('/user/user-center/my-orders');
      }
    }
  }
};
</script>

<style scoped>
.alipay-redirect-container {
  min-height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.loading-container, .error-container {
  width: 100%;
  max-width: 500px;
}

.loading-card, .error-card {
  text-align: center;
  padding: 20px;
}

.loading-content, .error-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.loading-icon {
  font-size: 48px;
  color: #0f9876;
  margin-bottom: 20px;
}

.loading-text {
  font-size: 16px;
  color: #666;
}

.error-icon {
  font-size: 48px;
  color: #f56c6c;
  margin-bottom: 20px;
}

.error-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.error-message {
  font-size: 14px;
  color: #666;
  margin-bottom: 20px;
}

.error-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.payment-container {
  width: 100%;
  height: 100%;
}
</style> 