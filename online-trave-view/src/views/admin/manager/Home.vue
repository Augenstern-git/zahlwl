<template>
  <div>
    <div style="box-shadow: 0 0 10px rgba(0,0,0,.1); padding: 10px 20px; border-radius: 5px; margin-bottom: 10px">
      你好，{{ user.user.userName }}，欢迎使用芷岸花澜文旅系统后台管理！
    </div>

    <!-- 数据概览卡片 -->
    <div class="data-overview">
      <el-row :gutter="20">
        <el-col :span="8" v-if="orderCount > 0">
          <el-card class="data-card" shadow="hover">
            <div class="data-card-header">
              <div class="data-card-title">
                <i class="el-icon-s-order card-icon order-icon"></i>
                <span>订单总数</span>
              </div>
              <div class="data-card-value">{{ orderCount }}</div>
            </div>
            <div class="data-card-chart" v-if="hasOrderStatusData">
              <div ref="orderStatusChart" class="chart-container"></div>
            </div>
            <div v-else class="no-data">暂无订单状态数据</div>
          </el-card>
        </el-col>
        <el-col :span="8" v-if="userCount > 0">
          <el-card class="data-card" shadow="hover">
            <div class="data-card-header">
              <div class="data-card-title">
                <i class="el-icon-user card-icon user-icon"></i>
                <span>用户总数</span>
              </div>
              <div class="data-card-value">{{ userCount }}</div>
            </div>
            <div class="data-card-chart" v-if="hasUserRoleData">
              <div ref="userRoleChart" class="chart-container"></div>
            </div>
            <div v-else class="no-data">暂无用户角色数据</div>
          </el-card>
        </el-col>
        <el-col :span="8" v-if="scenicCount > 0">
          <el-card class="data-card" shadow="hover">
            <div class="data-card-header">
              <div class="data-card-title">
                <i class="el-icon-picture card-icon scenic-icon"></i>
                <span>景区总数</span>
        </div>
              <div class="data-card-value">{{ scenicCount }}</div>
          </div>
            <div class="data-card-chart" v-if="hasScenicCategoryData">
              <div ref="scenicCategoryChart" class="chart-container"></div>
        </div>
            <div v-else class="no-data">暂无景区分类数据</div>
      </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 详细统计图表 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12" v-if="hasOrderTrendData">
        <el-card shadow="hover">
          <div slot="header" class="clearfix">
            <span>订单趋势统计</span>
          </div>
          <div ref="orderTrendChart" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="12" v-if="hasScenicVisitsData">
        <el-card shadow="hover">
          <div slot="header" class="clearfix">
            <span>景区资讯统计</span>
          </div>
          <div ref="scenicVisitsChart" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 无数据提示 -->
    <el-empty v-if="!hasAnyData" description="暂无统计数据" style="margin-top: 40px;"></el-empty>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getOrderStatistics, getUserStatistics, getScenicStatistics } from '@/api/chart'

export default {
  name: "Home",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('online-travel-vuex') || '{}'),
      notices: [],
      activeName: '0',
      // 统计数据
      orderCount: 0,
      userCount: 0,
      scenicCount: 0,
      // 图表实例
      charts: {
        orderStatus: null,
        userRole: null,
        scenicCategory: null,
        orderTrend: null,
        scenicVisits: null
      },
      // 图表数据
      orderStatusData: [],
      userRoleData: [],
      scenicCategoryData: [],
      orderTrendData: {
        dates: [],
        values: []
      },
      scenicVisitsData: [],
      // 数据加载状态
      loading: {
        orderStatus: false,
        userRole: false,
        scenicCategory: false,
        orderTrend: false,
        scenicVisits: false
      }
    }
  },
  computed: {
    // 判断是否有订单状态数据
    hasOrderStatusData() {
      return this.orderStatusData && this.orderStatusData.length > 0 && 
             this.orderStatusData.some(item => item.value > 0);
    },
    // 判断是否有用户角色数据
    hasUserRoleData() {
      return this.userRoleData && this.userRoleData.length > 0 && 
             this.userRoleData.some(item => item.value > 0);
    },
    // 判断是否有景区分类数据
    hasScenicCategoryData() {
      return this.scenicCategoryData && this.scenicCategoryData.length > 0;
    },
    // 判断是否有订单趋势数据
    hasOrderTrendData() {
      return this.orderTrendData.dates.length > 0 && this.orderTrendData.values.length > 0;
    },
    // 判断是否有景区资讯访问量数据
    hasScenicVisitsData() {
      return this.scenicVisitsData && this.scenicVisitsData.length > 0;
    },
    // 判断是否有任何数据
    hasAnyData() {
      return this.orderCount > 0 || this.userCount > 0 || this.scenicCount > 0;
    }
  },
  created() {
    this.loadData()
  },
  mounted() {
    this.$nextTick(() => {
      this.initCharts()
    })
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    // 销毁所有图表实例
    Object.values(this.charts).forEach(chart => {
      if (chart) {
        chart.dispose()
      }
    })
  },
  methods: {
    loadData() {
      this.loadOrderData()
      this.loadUserData()
      this.loadScenicData()
    },
    // 加载订单数据
    loadOrderData() {
      this.loading.orderStatus = true
      this.loading.orderTrend = true
      
      getOrderStatistics().then(res => {
        if (res.code === 200 && res.data) {
          this.orderCount = res.data.totalCount || 0
          
          // 更新订单状态数据
          if (res.data.statusCounts) {
            this.orderStatusData = [
              { value: res.data.statusCounts['待支付'] || 0, name: '未支付' },
              { value: res.data.statusCounts['已支付'] || 0, name: '已支付' },
              { value: res.data.statusCounts['已取消'] || 0, name: '已取消' }
            ]
          }
          
          // 更新订单趋势数据
          if (res.data.trend && res.data.trend.length > 0) {
            this.orderTrendData.dates = res.data.trend.map(item => item.date)
            this.orderTrendData.values = res.data.trend.map(item => item.count)
          }
          
          // 刷新图表
          this.updateCharts()
        }
      }).catch(error => {
        console.error('获取订单统计数据失败:', error)
      }).finally(() => {
        this.loading.orderStatus = false
        this.loading.orderTrend = false
      })
    },
    // 加载用户数据
    loadUserData() {
      this.loading.userRole = true
      
      getUserStatistics().then(res => {
        if (res.code === 200 && res.data) {
          this.userCount = res.data.totalCount || 0
          
          // 更新用户角色数据
          if (res.data.roleCounts) {
            this.userRoleData = [
              { value: res.data.roleCounts['管理员'] || 0, name: '管理员' },
              { value: res.data.roleCounts['普通用户'] || 0, name: '普通用户' },
              { value: res.data.roleCounts['商家'] || 0, name: '商家' }
            ]
          }
          
          // 刷新图表
          this.updateCharts()
        }
      }).catch(error => {
        console.error('获取用户统计数据失败:', error)
      }).finally(() => {
        this.loading.userRole = false
      })
    },
    // 加载景区数据
    loadScenicData() {
      this.loading.scenicCategory = true
      this.loading.scenicVisits = true
      
      getScenicStatistics().then(res => {
        if (res.code === 200 && res.data) {
          this.scenicCount = res.data.totalCount || 0
          
          // 更新景区分类数据
          if (res.data.categoryCounts) {
            this.scenicCategoryData = Object.keys(res.data.categoryCounts).map(key => {
              return { value: res.data.categoryCounts[key], name: key }
            })
          }
          
          // 更新景区资讯访问量数据
          if (res.data.visits) {
            this.scenicVisitsData = res.data.visits
          }
          
          // 刷新图表
          this.updateCharts()
        }
      }).catch(error => {
        console.error('获取景区统计数据失败:', error)
      }).finally(() => {
        this.loading.scenicCategory = false
        this.loading.scenicVisits = false
      })
    },
    // 初始化所有图表
    initCharts() {
      if (this.hasOrderStatusData) this.initOrderStatusChart()
      if (this.hasUserRoleData) this.initUserRoleChart()
      if (this.hasScenicCategoryData) this.initScenicCategoryChart()
      if (this.hasOrderTrendData) this.initOrderTrendChart()
      if (this.hasScenicVisitsData) this.initScenicVisitsChart()
    },
    // 初始化订单状态图表
    initOrderStatusChart() {
      if (!this.$refs.orderStatusChart) return
      
      this.charts.orderStatus = echarts.init(this.$refs.orderStatusChart)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          show: false
        },
        series: [
          {
            type: 'pie',
            radius: ['50%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.orderStatusData,
            color: ['#ffd666', '#52c41a', '#bfbfbf']
          }
        ]
      }
      this.charts.orderStatus.setOption(option)
    },
    // 初始化用户角色图表
    initUserRoleChart() {
      if (!this.$refs.userRoleChart) return
      
      this.charts.userRole = echarts.init(this.$refs.userRoleChart)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          show: false
        },
        series: [
          {
            type: 'pie',
            radius: ['50%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.userRoleData,
            color: ['#ff4d4f', '#1890ff', '#faad14']
          }
        ]
      }
      this.charts.userRole.setOption(option)
    },
    // 初始化景区分类图表
    initScenicCategoryChart() {
      if (!this.$refs.scenicCategoryChart) return
      
      this.charts.scenicCategory = echarts.init(this.$refs.scenicCategoryChart)
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          show: false
        },
        series: [
          {
            type: 'pie',
            radius: ['50%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: this.scenicCategoryData,
            color: ['#36cfc9', '#9254de', '#f759ab', '#73d13d']
          }
        ]
      }
      this.charts.scenicCategory.setOption(option)
    },
    // 初始化订单趋势图表
    initOrderTrendChart() {
      if (!this.$refs.orderTrendChart) return
      
      this.charts.orderTrend = echarts.init(this.$refs.orderTrendChart)
      const option = {
        title: {
          text: '近7天订单趋势',
          left: 'center',
          textStyle: {
            fontSize: 18,
            fontWeight: 'bold',
            color: '#333'
          },
          subtext: '每日订单统计数据',
          subtextStyle: {
            color: '#999',
            fontSize: 12
          }
        },
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255,255,255,0.9)',
          borderColor: '#ccc',
          borderWidth: 1,
          textStyle: {
            color: '#333'
          },
          formatter: function(params) {
            return `<div style="font-weight:bold;margin-bottom:5px;">${params[0].name}</div>
                    <div style="display:flex;align-items:center;">
                      <span style="display:inline-block;width:10px;height:10px;background:${params[0].color};margin-right:5px;border-radius:50%;"></span>
                      订单数: <span style="font-weight:bold;margin-left:5px;">${params[0].value} 单</span>
                    </div>`;
          },
          axisPointer: {
            type: 'line',
            lineStyle: {
              color: '#1890ff',
              width: 2,
              type: 'dashed'
            }
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '8%',
          top: '25%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: this.orderTrendData.dates,
          axisLabel: {
            interval: 0,
            rotate: 0,
            color: '#666',
            fontSize: 12
          },
          axisLine: {
            lineStyle: {
              color: '#ddd'
            }
          },
          axisTick: {
            alignWithLabel: true
          }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: {
            lineStyle: {
              type: 'dashed',
              color: '#eee'
            }
          },
          axisLabel: {
            color: '#666',
            fontSize: 12,
            formatter: '{value} 单'
          }
        },
        series: [
          {
            name: '订单数',
            type: 'line',
            smooth: true,
            symbol: 'emptyCircle',
            symbolSize: 8,
            showSymbol: true,
            lineStyle: {
              width: 4,
              shadowColor: 'rgba(0,0,0,0.2)',
              shadowBlur: 10,
              shadowOffsetY: 5,
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#1890ff' },
                { offset: 1, color: '#39c8c8' }
              ])
            },
            itemStyle: {
              color: '#1890ff',
              borderColor: '#fff',
              borderWidth: 2,
              shadowColor: 'rgba(0,0,0,0.1)',
              shadowBlur: 5
            },
            emphasis: {
              itemStyle: {
                borderWidth: 3,
                borderColor: '#fff',
                shadowBlur: 10,
                shadowColor: 'rgba(0,0,0,0.3)'
              }
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(24, 144, 255, 0.6)' },
                { offset: 0.5, color: 'rgba(24, 144, 255, 0.3)' },
                { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
              ]),
              shadowColor: 'rgba(0,0,0,0.05)',
              shadowBlur: 10
            },
            data: this.orderTrendData.values,
            markPoint: {
              symbol: 'pin',
              symbolSize: 40,
              data: [
                { 
                  type: 'max', 
                  name: '最高', 
                  itemStyle: {
                    color: '#ff4d4f'
                  },
                  label: {
                    fontSize: 12
                  }
                },
                { 
                  type: 'min', 
                  name: '最低',
                  itemStyle: {
                    color: '#52c41a'
                  },
                  label: {
                    fontSize: 12
                  }
                }
              ]
            },
            markLine: {
              silent: true,
              lineStyle: {
                color: '#999',
                type: 'dashed'
              },
              data: [
                {
                  type: 'average',
                  name: '平均值'
                }
              ],
              label: {
                position: 'middle',
                formatter: '平均: {c}'
              }
            },
            animation: true,
            animationDuration: 1500,
            animationEasing: 'elasticOut'
          }
        ]
      }
      this.charts.orderTrend.setOption(option)
    },
    // 初始化景区资讯访问量图表
    initScenicVisitsChart() {
      if (!this.$refs.scenicVisitsChart) return
      
      this.charts.scenicVisits = echarts.init(this.$refs.scenicVisitsChart)
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '5%',     // 增加左侧边距，为Y轴数值提供更多空间，防止数字重叠
          right: '4%',
          bottom: '15%',  // 增加底部边距，为旋转后的X轴文字提供足够空间
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.scenicVisitsData.map(item => item.name),
          axisLabel: {
            interval: 0,    // 显示所有标签
            rotate: 30,     // 旋转标签，减少空间占用
            formatter: function (value) {
              // 文字过长时进行截断，超过8个字符显示省略号
              if (value.length > 8) {
                return value.substring(0, 8) + '...';
              }
              return value;
            },
            margin: 15      // 增加标签间距，防止重叠
          }
        },
        yAxis: {
          type: 'value',
          minInterval: 5,   // 设置Y轴最小间隔为5，确保显示如5,10,15这样的整数
          splitNumber: 5,   // 限制Y轴分割数量，避免太多数字挤在一起
          axisLabel: {
            formatter: '{value}'  // 格式化Y轴标签显示
          }
        },
        series: [
          {
            name: '资讯访问量',
            type: 'bar',
            data: this.scenicVisitsData.map(item => item.value),
            color: ['#5470c6'],
            barWidth: '40%'  // 控制柱状图宽度，使图表更美观
          }
        ]
      }
      this.charts.scenicVisits.setOption(option)
    },
    // 更新所有图表
    updateCharts() {
      this.$nextTick(() => {
        // 重新初始化图表
        this.initCharts()
        
        // 更新已有图表的数据
        if (this.charts.orderStatus && this.hasOrderStatusData) {
          this.charts.orderStatus.setOption({
            series: [{
              data: this.orderStatusData
            }]
          })
        }
        
        if (this.charts.userRole && this.hasUserRoleData) {
          this.charts.userRole.setOption({
            series: [{
              data: this.userRoleData
            }]
          })
        }
        
        if (this.charts.scenicCategory && this.hasScenicCategoryData) {
          this.charts.scenicCategory.setOption({
            series: [{
              data: this.scenicCategoryData
            }]
          })
        }
        
        if (this.charts.orderTrend && this.hasOrderTrendData) {
          this.charts.orderTrend.setOption({
            xAxis: {
              data: this.orderTrendData.dates
            },
            series: [{
              data: this.orderTrendData.values,
              lineStyle: {
                width: 4,
                shadowColor: 'rgba(0,0,0,0.2)',
                shadowBlur: 10,
                shadowOffsetY: 5,
                color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                  { offset: 0, color: '#1890ff' },
                  { offset: 1, color: '#39c8c8' }
                ])
              },
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: 'rgba(24, 144, 255, 0.6)' },
                  { offset: 0.5, color: 'rgba(24, 144, 255, 0.3)' },
                  { offset: 1, color: 'rgba(24, 144, 255, 0.05)' }
                ]),
                shadowColor: 'rgba(0,0,0,0.05)',
                shadowBlur: 10
              },
              markPoint: {
                symbol: 'pin',
                symbolSize: 40,
                data: [
                  { 
                    type: 'max', 
                    name: '最高', 
                    itemStyle: {
                      color: '#ff4d4f'
                    },
                    label: {
                      fontSize: 12
                    }
                  },
                  { 
                    type: 'min', 
                    name: '最低',
                    itemStyle: {
                      color: '#52c41a'
                    },
                    label: {
                      fontSize: 12
                    }
                  }
                ]
              }
            }]
          })
        }
        
        if (this.charts.scenicVisits && this.hasScenicVisitsData) {
          this.charts.scenicVisits.setOption({
            xAxis: {
              data: this.scenicVisitsData.map(item => item.name),
              axisLabel: {
                formatter: function (value) {
                  // 确保更新图表时也应用相同的文字截断逻辑
                  if (value.length > 8) {
                    return value.substring(0, 8) + '...';
                  }
                  return value;
                }
              }
            },
            series: [{
              data: this.scenicVisitsData.map(item => item.value)
            }]
          })
        }
      })
    },
    // 窗口大小改变时，重新调整图表大小
    handleResize() {
      Object.values(this.charts).forEach(chart => {
        if (chart) {
          chart.resize()
        }
      })
    }
  }
}
</script>

<style scoped>
.data-overview {
  margin-bottom: 20px;
}

.data-card {
  height: 200px;
  overflow: hidden;
  transition: all 0.3s;
}

.data-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.data-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.data-card-title {
  display: flex;
  align-items: center;
  font-size: 16px;
  color: #606266;
}

.card-icon {
  font-size: 20px;
  margin-right: 8px;
  padding: 8px;
  border-radius: 50%;
  color: #fff;
}

.order-icon {
  background-color: #1890ff;
}

.user-icon {
  background-color: #52c41a;
}

.scenic-icon {
  background-color: #faad14;
}

.data-card-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-container {
  height: 120px;
  width: 100%;
}

.no-data {
  height: 120px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

/* 新增样式 */
.el-card {
  border-radius: 8px;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.el-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.el-card .el-card__header {
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  font-weight: bold;
  color: #333;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.el-card .el-card__body {
  padding: 20px;
}

/* 订单趋势图表容器样式 */
.el-card div[ref="orderTrendChart"] {
  height: 350px;
  border-radius: 4px;
  background-color: #fff;
  transition: all 0.3s ease;
}
</style>