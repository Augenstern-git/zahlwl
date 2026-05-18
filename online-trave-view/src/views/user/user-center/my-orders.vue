<template>
  <div class="my-orders">
    <!-- 恢复页面头部标题 -->
    <page-header title="我的订单"></page-header>
    
    <div class="content-container">
      <div class="orders-content">
        <!-- 订单筛选和搜索 -->
        <div class="filter-container">
          <el-form :inline="true" :model="queryParams" class="filter-form">
            <el-form-item>
              <el-input v-model="queryParams.orderNo" placeholder="订单号" clearable @keyup.enter.native="handleSearch"></el-input>
            </el-form-item>
            <el-form-item>
              <el-select v-model="queryParams.paymentStatus" placeholder="订单状态" clearable>
                <el-option label="待支付" :value="0"></el-option>
                <el-option label="已支付" :value="1"></el-option>
                <el-option label="已取消" :value="2"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd HH:mm:ss"
                @change="handleDateChange">
              </el-date-picker>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
              <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 订单列表 -->
        <div class="order-list">
          <el-table
            v-loading="loading"
            :data="orderList"
            style="width: 100%"
            border>
            <el-table-column
              prop="orderNo"
              label="订单号"
              width="180">
            </el-table-column>
            <el-table-column
              label="景区名称"
              min-width="150">
              <template slot-scope="scope">
                <div class="scenic-info">
                  <span class="scenic-name clickable" @click="handleViewOrderDetail(scope.row)">{{ scope.row.scenicName }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              prop="ticketType"
              label="票种"
              min-width="120">
            </el-table-column>
            <el-table-column
              prop="ticketCount"
              label="数量"
              width="80"
              align="center">
            </el-table-column>
            <el-table-column
              prop="amount"
              label="金额"
              width="100"
              align="right">
              <template slot-scope="scope">
                <span class="amount">¥{{ scope.row.amount.toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column
              prop="paymentStatus"
              label="状态"
              width="100"
              align="center">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.paymentStatus)" size="small">
                  {{ getStatusText(scope.row.paymentStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="createdAt"
              label="下单时间"
              width="160"
              align="center">
            </el-table-column>
            <el-table-column
              label="操作"
              width="180"
              align="center">
              <template slot-scope="scope">
                <div class="operation-buttons">
                  <el-button
                    v-if="scope.row.paymentStatus === 0"
                    type="primary"
                    size="mini"
                    @click="handlePayOrder(scope.row)"
                  >支付</el-button>
                  <el-button
                    v-if="scope.row.paymentStatus === 0"
                    type="danger"
                    size="mini"
                    @click="handleCancelOrder(scope.row)"
                  >取消</el-button>
                  <el-button
                    type="danger"
                    size="mini"
                    @click="handleDeleteOrder(scope.row)"
                  >删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="queryParams.pageNum"
              :page-sizes="[10, 20, 30, 50]"
              :page-size="queryParams.pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="total"
              class="desktop-pagination">
            </el-pagination>
            <!-- 移动端简化分页 -->
            <el-pagination
              @current-change="handleCurrentChange"
              :current-page="queryParams.pageNum"
              :page-size="queryParams.pageSize"
              layout="prev, pager, next"
              :total="total"
              :pager-count="5"
              class="mobile-pagination">
            </el-pagination>
          </div>
        </div>
        
        <!-- 无数据提示 -->
        <div v-if="orderList.length === 0 && !loading" class="empty-data">
          <el-empty description="暂无订单数据">
            <el-button type="primary" @click="goToScenicList">去购买门票</el-button>
          </el-empty>
        </div>
      </div>
    </div>
    
    <!-- 订单详情对话框 -->
    <el-dialog
      title="订单详情"
      :visible.sync="detailDialogVisible"
      width="70%">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <h3 class="section-title">订单信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ currentOrder.createdAt }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusType(currentOrder.paymentStatus)">{{ getStatusText(currentOrder.paymentStatus) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ currentOrder.paymentStatus === 1 ? '支付宝' : '未支付' }}</el-descriptions-item>
            <el-descriptions-item label="支付时间" :span="2">{{ currentOrder.paymentTime || '未支付' }}</el-descriptions-item>
            <el-descriptions-item label="支付宝交易号" :span="2">{{ currentOrder.alipayTradeNo || '未支付' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="detail-section">
          <h3 class="section-title">景点信息</h3>
          <div class="scenic-detail">
            <div class="scenic-detail-info">
              <h4>{{ currentOrder.scenicName }}</h4>
            </div>
          </div>
        </div>
        
        <div class="detail-section">
          <h3 class="section-title">门票信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="门票类型">{{ currentOrder.ticketType }}</el-descriptions-item>
            <el-descriptions-item label="单价">¥{{ (currentOrder.amount / currentOrder.ticketCount).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="数量">{{ currentOrder.ticketCount }}</el-descriptions-item>
            <el-descriptions-item label="总金额">¥{{ currentOrder.amount.toFixed(2) }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
                  <div class="detail-actions">
            <template v-if="currentOrder.paymentStatus === 0">
              <el-button type="primary" @click="handlePayOrder(currentOrder)">去支付</el-button>
              <el-button type="danger" @click="handleCancelOrder(currentOrder)">取消订单</el-button>
            </template>
            <el-button type="danger" @click="handleDeleteOrder(currentOrder)">删除订单</el-button>
          </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import PageHeader from '@/views/user/components/PageHeader.vue';
import { queryOrderList, getOrderByOrderNo, cancelOrder, batchDeleteOrder } from '@/api/order';
import { getUserInfo } from '@/api/login';
import { mapActions } from 'vuex';

export default {
  name: 'MyOrders',
  components: {
    PageHeader
  },
  data() {
    return {
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderNo: '',
        paymentStatus: '',
        beginTime: '',
        endTime: ''
      },
      dateRange: [],
      // 订单列表数据
      orderList: [],
      total: 0,
      loading: false,
      
      // 订单详情
      detailDialogVisible: false,
      currentOrder: null
    }
  },
  created() {
    // 获取订单列表
    this.getOrderList();
    
    // 检查URL参数，如果有订单号和支付状态，可能是支付完成后的跳转
    const orderNo = this.$route.query.orderNo || this.$route.query.out_trade_no;
    const tradeNo = this.$route.query.trade_no;
    
    if (orderNo) {
      // 刷新订单状态
      this.refreshOrderStatus(orderNo);
      
      // 清除URL参数，避免刷新页面重复处理
      this.$router.replace({
        path: this.$route.path,
        query: {}
      });
    }
  },
  methods: {
    ...mapActions(['getUserInfo']),
    // 获取订单列表
    async getOrderList() {
      // 先检查用户信息
      const userInfoValid = await this.checkAndRefreshUserInfo();
      if (!userInfoValid) return;
      
      this.loading = true;
      try {
        // 添加用户ID到查询参数
        this.queryParams.userId = this.$store.getters.userId;
        
        const res = await queryOrderList(this.queryParams);
        if (res.code === 200) {
          this.orderList = res.data || [];
          this.total = res.total || 0;
        } else {
          this.$message.error(res.msg || '获取订单列表失败');
        }
      } catch (error) {
        console.error('获取订单列表失败:', error);
        this.$message.error('获取订单列表失败，请稍后重试');
      } finally {
        this.loading = false;
      }
    },
    
    // 刷新单个订单状态
    async refreshOrderStatus(orderNo) {
      try {
        const res = await getOrderByOrderNo(orderNo);
        if (res.code === 200) {
          // 更新列表中对应的订单
          const index = this.orderList.findIndex(item => item.orderNo === orderNo);
          if (index !== -1) {
            this.orderList.splice(index, 1, res.data);
          } else {
            // 如果列表中没有该订单，重新获取列表
            this.getOrderList();
          }
          
          // 如果当前正在查看该订单的详情，也更新详情中的数据
          if (this.currentOrder && this.currentOrder.orderNo === orderNo) {
            this.currentOrder = res.data;
          }
          
          // 显示支付结果
          if (res.data.paymentStatus === 1) {
            this.$message.success('订单支付成功！');
          }
        }
      } catch (error) {
        console.error('刷新订单状态失败:', error);
      }
    },
    
    // 处理日期变化
    handleDateChange(val) {
      if (val) {
        this.queryParams.beginTime = val[0];
        this.queryParams.endTime = val[1];
      } else {
        this.queryParams.beginTime = '';
        this.queryParams.endTime = '';
      }
    },
    
    // 搜索
    handleSearch() {
      this.queryParams.pageNum = 1;
      this.getOrderList();
    },
    
    // 重置查询
    resetQuery() {
      this.dateRange = [];
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        orderNo: '',
        paymentStatus: '',
        beginTime: '',
        endTime: ''
      };
      this.handleSearch();
    },
    
    // 处理每页条数变化
    handleSizeChange(val) {
      this.queryParams.pageSize = val;
      this.getOrderList();
    },
    
    // 处理页码变化
    handleCurrentChange(val) {
      this.queryParams.pageNum = val;
      this.getOrderList();
    },
    
    // 获取状态类型
    getStatusType(status) {
      switch (status) {
        case 0: return 'warning';  // 待支付
        case 1: return 'success';  // 已支付
        case 2: return 'info';     // 已取消
        default: return '';
      }
    },
    
    // 获取状态文本
    getStatusText(status) {
      switch (status) {
        case 0: return '待支付';
        case 1: return '已支付';
        case 2: return '已取消';
        default: return '未知状态';
      }
    },
    
    // 格式化订单状态
    formatOrderStatus(row) {
      const status = row.orderStatus;
      if (status === 0) {
        return '待支付';
      } else if (status === 1) {
        return '已完成';
      } else if (status === 2) {
        return '已取消';
      } else {
        return '未知状态';
      }
    },
    
    // 格式化支付状态
    formatPaymentStatus(row) {
      // 保留原有格式化函数，兼容其他地方可能的调用
      return this.getStatusText(row.paymentStatus);
    },
    
    // 查看订单详情
    handleViewOrderDetail(row) {
      this.currentOrder = row;
      this.detailDialogVisible = true;
    },
    
    // 取消订单
    async handleCancelOrder(order) {
      this.$confirm('确定要取消该订单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await cancelOrder(order.orderNo);
          if (res.code === 200) {
            this.$message.success('订单已取消');
            // 刷新订单状态
            this.refreshOrderStatus(order.orderNo);
            
            // 如果当前在详情页，关闭详情页
            if (this.detailDialogVisible && this.currentOrder && this.currentOrder.orderNo === order.orderNo) {
              this.detailDialogVisible = false;
            }
          } else {
            this.$message.error(res.msg || '取消订单失败');
          }
        } catch (error) {
          console.error('取消订单失败:', error);
          this.$message.error('取消订单失败，请稍后重试');
        }
      }).catch(() => {
        // 取消操作
      });
    },
    
    // 跳转到景点列表
    goToScenicList() {
      this.$router.push('/user/scenic-guide');
    },
    
    // 检查并刷新用户信息
    async checkAndRefreshUserInfo() {
      if (!this.$store.getters.isLoggedIn) {
        this.$message.warning('请先登录后再查看订单');
        this.$router.push('/login');
        return false;
      }
      
      // 如果没有用户ID，尝试重新获取用户信息
      if (!this.$store.getters.userId) {
        try {
          const userInfo = await this.getUserInfo();
          console.log('重新获取的用户信息:', userInfo);
          
          if (!this.$store.getters.userId) {
            this.$message.error('无法获取用户信息，请重新登录');
            this.$router.push('/login');
            return false;
          }
          
          // 更新查询参数中的用户ID
          this.queryParams.userId = this.$store.getters.userId;
        } catch (error) {
          console.error('获取用户信息失败:', error);
          this.$message.error('获取用户信息失败，请重新登录');
          this.$router.push('/login');
          return false;
        }
      }
      
      return true;
    },
    
    // 删除订单
    async handleDeleteOrder(row) {
      this.$confirm('确定要删除该订单吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await batchDeleteOrder([row.id]);
          if (res.code === 200) {
            this.$message.success('订单已删除');
            // 刷新订单列表
            this.getOrderList();
            
            // 如果当前在详情页并且删除的是当前查看的订单，关闭详情弹窗
            if (this.detailDialogVisible && this.currentOrder && this.currentOrder.id === row.id) {
              this.detailDialogVisible = false;
            }
          } else {
            this.$message.error(res.msg || '删除订单失败');
          }
        } catch (error) {
          console.error('删除订单失败:', error);
          this.$message.error('删除订单失败，请稍后重试');
        }
      }).catch(() => {
        // 取消操作
      });
    },
    
    // 处理支付订单
    handlePayOrder(order) {
      if (!order || !order.orderNo) {
        this.$message.error('订单信息不完整');
        return;
      }
      
      // 关闭详情对话框（如果打开了）
      if (this.detailDialogVisible) {
        this.detailDialogVisible = false;
      }
      
      // 添加通知提示
      this.$notify({
        title: '订单确认',
        message: '正在跳转到支付页面，请稍候...',
        type: 'info',
        duration: 3000
      });
      
      // 跳转到支付页面
      this.$router.push({
        path: '/user/payment/alipay',
        query: { orderNo: order.orderNo }
      });
    }
  },
  beforeDestroy() {
    // 组件销毁前清除定时器
    if (this.statusCheckTimer) {
      clearInterval(this.statusCheckTimer);
    }
  }
}
</script>

<style scoped>
.my-orders {
  width: 100%;
}

.content-container {
  min-height: 500px;
  padding: 30px 20px 50px;
  max-width: 1200px;
  margin: 0 auto;
}

.orders-content {
  margin-top: 20px;
}

.filter-container {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
}

.order-list {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.scenic-info {
  display: flex;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 移动端和桌面端分页组件的显示控制 */
.desktop-pagination {
  display: block;
}

.mobile-pagination {
  display: none;
}

.empty-data {
  margin-top: 50px;
  text-align: center;
}

/* 订单详情样式 */
.order-detail {
  padding: 0 20px;
}

.detail-section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.scenic-detail {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.scenic-detail-info h4 {
  font-size: 16px;
  color: #333;
  margin: 0 0 10px;
}

.detail-actions {
  margin-top: 30px;
  text-align: center;
}

/* 支付对话框 */
.payment-dialog-content {
  min-height: 200px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.payment-info {
  text-align: center;
}

.payment-tips {
  font-size: 14px;
  color: #909399;
  margin: 10px 0 20px;
}

/* 表格样式 */
.el-table {
  width: 100%;
  margin-bottom: 20px;
}

.el-table .cell {
  white-space: nowrap;
}

/* 操作按钮样式 */
.el-table .cell .el-button {
  padding: 5px 8px;
  margin: 2px;
  font-size: 12px;
}

.el-table .operation-buttons {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .content-container {
    padding: 20px 10px 30px;
  }
  
  .filter-container {
    padding: 15px;
  }
  
  .filter-form {
    flex-direction: column;
  }
  
  .filter-form .el-form-item {
    margin-right: 0;
    width: 100%;
  }
  
  .order-list {
    padding: 15px;
  }
  
  /* 移动端分页组件显示控制 */
  .desktop-pagination {
    display: none;
  }
  
  .mobile-pagination {
    display: block;
  }
}

@media (max-width: 480px) {
  /* 在小屏幕设备上隐藏分页组件 */
  .pagination-container {
    display: none;
  }
}

.detail-actions .el-button {
  margin: 0 10px;
  min-width: 80px;
}

/* 支付按钮样式 */
.el-button--primary {
  background-color: #0f9876;
  border-color: #0f9876;
}

.el-button--primary:hover,
.el-button--primary:focus {
  background-color: #0d8b6a;
  border-color: #0d8b6a;
}

/* 支付确认对话框 */
.pay-confirm-dialog .el-dialog__body {
  padding: 30px 20px;
}

.pay-confirm-content {
  margin-bottom: 20px;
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
  margin-top: 15px;
}

.price {
  color: #ff6b6b;
}

/* 移动端适配 */
.scenic-name {
  font-weight: 500;
  color: #409EFF;
}

.scenic-name.clickable {
  cursor: pointer;
  transition: color 0.3s;
}

.scenic-name.clickable:hover {
  color: #66b1ff;
  text-decoration: underline;
}

.amount {
  font-weight: 500;
  color: #f56c6c;
}

.operation-buttons {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 5px;
}

.operation-buttons .el-button {
  margin-left: 0;
  padding: 5px 12px;
}

.el-table {
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.el-table .el-table__header-wrapper th {
  background-color: #f5f7fa;
  color: #606266;
  font-weight: 500;
}

.el-table .el-table__row {
  transition: all 0.3s;
}

.el-table .el-table__row:hover {
  background-color: #f5f7fa;
}
</style> 