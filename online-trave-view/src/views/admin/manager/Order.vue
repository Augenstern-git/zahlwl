<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true"  class="search-form-area">
      <el-form-item label="订单号" prop="orderNo">
        <el-input
          v-model="queryParams.orderNo"
          placeholder="请输入订单号"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="景点名称" prop="scenicName">
        <el-input
          v-model="queryParams.scenicName"
          placeholder="请输入景点名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="支付状态" prop="paymentStatus">
        <el-select v-model="queryParams.paymentStatus" placeholder="请选择支付状态" clearable size="small" @change="handlePaymentStatusChange">
          <el-option label="未支付" :value="0" />
          <el-option label="已支付" :value="1" />
          <el-option label="已取消" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="small" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="small" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮区域 -->
    <el-row :gutter="10" class="toolbar-row">
      <el-col :span="24" style="text-align: left;">
        <el-button
          type="danger"
          icon="el-icon-delete"
          size="small"
          :disabled="multiple"
          @click="handleBatchDelete"
        >批量删除</el-button>
      </el-col>
    </el-row>

    <!-- 表格区域 -->
    <el-table
      v-loading="loading"
      :data="orderList"
      style="width: 100%"
      border
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column prop="orderNo" label="订单号" width="180" align="center" />
      <el-table-column prop="scenicName" label="景点名称" min-width="120" />
      <el-table-column prop="userName" label="下单用户" width="120" align="center" />
      <el-table-column prop="ticketType" label="票种" width="120" align="center" />
      <el-table-column prop="ticketCount" label="数量" width="80" align="center" />
      <el-table-column prop="amount" label="金额" width="100" align="center">
        <template slot-scope="scope">
          ¥{{ scope.row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="paymentStatus" label="支付状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.paymentStatus === 1 ? 'success' : scope.row.paymentStatus === 0 ? 'warning' : 'info'">
            {{ scope.row.paymentStatus === 1 ? '已支付' : scope.row.paymentStatus === 0 ? '未支付' : '已取消' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" align="center" />
      <el-table-column label="操作" width="220" align="center" fixed="right">
        <template slot-scope="scope">
          <div class="operation-buttons">
            <el-button
              size="mini"
              type="primary"
              icon="el-icon-view"
              @click="handleDetail(scope.row)"
            >详情</el-button>
            <el-button
              v-if="scope.row.paymentStatus === 0"
              size="mini"
              type="warning"
              icon="el-icon-close"
              @click="handleCancel(scope.row)"
            >取消</el-button>
            <el-button
              size="mini"
              type="danger"
              icon="el-icon-delete"
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页区域 -->
    <div class="pagination-container">
      <el-pagination
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="queryParams.pageNum"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="queryParams.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      />
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" :visible.sync="detailVisible" width="600px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ orderDetail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="景点名称">{{ orderDetail.scenicName }}</el-descriptions-item>
        <el-descriptions-item label="下单用户">{{ orderDetail.userName || '未知用户' }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ orderDetail.userId }}</el-descriptions-item>
        <el-descriptions-item label="票种">{{ orderDetail.ticketType }}</el-descriptions-item>
        <el-descriptions-item label="购票数量">{{ orderDetail.ticketCount || 1 }}</el-descriptions-item>
        <el-descriptions-item label="金额">¥{{ orderDetail.amount }}</el-descriptions-item>
        <el-descriptions-item label="支付状态">
          <el-tag :type="orderDetail.paymentStatus === 1 ? 'success' : orderDetail.paymentStatus === 0 ? 'warning' : 'info'">
            {{ orderDetail.paymentStatus === 1 ? '已支付' : orderDetail.paymentStatus === 0 ? '未支付' : '已取消' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ orderDetail.paymentTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付宝交易号" :span="2">{{ orderDetail.alipayTradeNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ orderDetail.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ orderDetail.updatedAt }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  queryOrderList,
  getOrderById,
  batchDeleteOrder,
  cancelOrder
} from '@/api/order'
import { getUserDetail } from '@/api/user'

export default {
  name: 'Order',
  data() {
    return {
      // 遮罩层
      loading: false,
      // 选中数组
      ids: [],
      // 非多个禁用
      multiple: true,
      // 总条数
      total: 0,
      // 订单列表
      orderList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        orderNo: undefined,
        scenicName: undefined,
        paymentStatus: undefined
      },
      // 订单详情
      orderDetail: {},
      // 详情对话框
      detailVisible: false
    }
  },
  created() {
    this.getList()
  },
  methods: {
    // 获取订单列表
    getList() {
      this.loading = true
      // 处理查询参数
      const params = {
        ...this.queryParams
      }
      
      queryOrderList(params)
        .then(res => {
          this.orderList = res.data || []
          this.total = parseInt(res.total) || 0
          
          // 获取用户信息
          this.fetchUserInfo()
        })
        .catch(err => {
          console.error('获取订单列表失败:', err)
          this.$message.error('获取订单列表失败，请稍后重试')
        })
        .finally(() => {
          this.loading = false
        })
    },
    
    // 获取用户信息
    fetchUserInfo() {
      // 为每个订单添加用户名称
      if (this.orderList && this.orderList.length > 0) {
        const userIds = [...new Set(this.orderList.map(order => order.userId))]
        
        userIds.forEach(userId => {
          if (userId) {
            getUserDetail(userId)
              .then(res => {
                if (res.code === 200 && res.data) {
                  // 更新订单列表中对应用户的订单
                  this.orderList.forEach(order => {
                    if (order.userId === userId) {
                      this.$set(order, 'userName', res.data.userName || '用户' + res.data.userAccount?.slice(-4))
                    }
                  })
                }
              })
              .catch(err => {
                console.error(`获取用户 ${userId} 信息失败:`, err)
              })
          }
        })
      }
    },
    
    // 搜索按钮操作
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    
    // 重置按钮操作
    resetQuery() {
      this.$refs.queryForm.resetFields()
      this.handleQuery()
    },
    
    // 支付状态变化时自动筛选
    handlePaymentStatusChange() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.multiple = selection.length === 0
    },
    
    // 每页数量改变
    handleSizeChange(val) {
      this.queryParams.pageSize = val
      this.getList()
    },
    
    // 当前页改变
    handleCurrentChange(val) {
      this.queryParams.pageNum = val
      this.getList()
    },
    
    // 查看详情
    handleDetail(row) {
      this.detailVisible = true
      this.orderDetail = {} // 先清空之前的数据
      getOrderById(row.id)
        .then(res => {
          this.orderDetail = res.data || {}
          
          // 获取用户信息
          if (this.orderDetail.userId) {
            getUserDetail(this.orderDetail.userId)
              .then(userRes => {
                if (userRes.code === 200 && userRes.data) {
                  this.$set(this.orderDetail, 'userName', userRes.data.userName || '用户' + userRes.data.userAccount?.slice(-4))
                }
              })
              .catch(err => {
                console.error(`获取用户 ${this.orderDetail.userId} 信息失败:`, err)
              })
          }
        })
        .catch(err => {
          console.error('获取订单详情失败:', err)
          this.$message.error('获取订单详情失败，请稍后重试')
          this.detailVisible = false
        })
    },
    
    // 取消订单
    handleCancel(row) {
      this.$confirm('确认取消该订单吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        cancelOrder(row.orderNo)
          .then(() => {
            this.$message.success('订单取消成功')
            this.getList()
          })
          .catch(err => {
            console.error('取消订单失败:', err)
            this.$message.error('取消订单失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 删除按钮操作
    handleDelete(row) {
      this.$confirm('确认删除该订单吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteOrder([row.id])
          .then(() => {
            this.$message.success('删除成功')
            this.getList()
          })
          .catch(err => {
            console.error('删除订单失败:', err)
            this.$message.error('删除订单失败，请稍后重试')
          })
      }).catch(() => {})
    },
    
    // 批量删除
    handleBatchDelete() {
      if (this.ids.length === 0) {
        this.$message.warning('请选择要删除的数据')
        return
      }
      
      this.$confirm(`确认删除选中的 ${this.ids.length} 条订单吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        batchDeleteOrder(this.ids)
          .then(() => {
            this.$message.success('批量删除成功')
            this.getList()
          })
          .catch(err => {
            console.error('批量删除订单失败:', err)
            this.$message.error('批量删除订单失败，请稍后重试')
          })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.app-container {
  padding: 20px;
}

.toolbar-row {
  margin-bottom: 8px;
}
.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
.operation-buttons {
  display: flex;
  justify-content: center;
  flex-wrap: nowrap;
  gap: 5px;
}
.operation-buttons .el-button {
  padding: 5px 8px;
  font-size: 12px;
}
</style> 