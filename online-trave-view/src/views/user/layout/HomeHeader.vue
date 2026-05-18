<template>
  <div>
    <header class="header">
      <div class="nav-container">
        <div class="logo">
          <img src="@/assets/user_logo.jpg" alt="芷岸花澜" class="logo-image" />
        </div>
        <!-- 桌面端：水平菜单 -->
        <nav class="desktop-nav" v-if="!isMobile">
          <ul class="nav-list">
            <li class="nav-item" :class="{'active': activeIndex === '/user'}">
              <router-link to="/user" class="nav-link">首页</router-link>
            </li>
            <li class="nav-item" :class="{'active': activeIndex.includes('/user/scenic-overview')}">
              <span class="nav-link no-link">景区概况</span>
              <div class="submenu">
                <ul class="submenu-list">
                  <li class="submenu-item"><router-link to="/user/scenic-overview/intro">景区简介</router-link></li>
                  <li class="submenu-item"><router-link to="/user/scenic-overview/culture">民族风俗</router-link></li>
                  <li class="submenu-item"><router-link to="/user/scenic-overview/history">历史人文</router-link></li>
                </ul>
              </div>
            </li>
            <li class="nav-item" :class="{'active': activeIndex.includes('/user/scenic-info')}">
              <router-link to="/user/scenic-info" class="nav-link">景区资讯</router-link>
            </li>
            <li class="nav-item" :class="{'active': activeIndex.includes('/user/scenic-guide')}">
              <router-link to="/user/scenic-guide" class="nav-link">景区指南</router-link>
            </li>
            <li class="nav-item" :class="{'active': activeIndex.includes('/user/scenic-strategy')}">
              <span class="nav-link no-link">景区攻略</span>
              <div class="submenu">
                <ul class="submenu-list">
                  <li class="submenu-item"><router-link to="/user/scenic-strategy/strategy-list">攻略专区</router-link></li>
                  <li class="submenu-item"><router-link to="/user/scenic-strategy/publish-strategy">发布攻略</router-link></li>
                  <li class="submenu-item"><router-link to="/user/scenic-strategy/my-strategy">我的攻略</router-link></li>
                </ul>
              </div>
            </li>
            <li class="nav-item" :class="{'active': activeIndex.includes('/user/user-center')}">
              <span class="nav-link no-link">个人中心</span>
              <div class="submenu">
                <ul class="submenu-list">
                  <li class="submenu-item"><router-link to="/user/user-center/my-profile">我的信息</router-link></li>
                  <li class="submenu-item"><router-link to="/user/user-center/my-orders">我的订单</router-link></li>
                  <li class="submenu-item"><router-link to="/user/user-center/my-favorites">我的收藏</router-link></li>
                </ul>
              </div>
            </li>
          </ul>
        </nav>
        
        <!-- 移动端：导航栏按钮组 -->
        <div v-if="isMobile" class="mobile-nav-btns">
          <!-- 刷新按钮 -->
          <el-button class="refresh-btn" :class="{'is-active': isRefreshing}" icon="el-icon-refresh" @click="refreshPage"></el-button>
          <!-- 菜单按钮 - 根据抽屉状态显示不同图标 -->
          <el-button 
            class="menu-btn"
            :class="{'is-active': drawerVisible}"
            :icon="drawerVisible ? 'el-icon-s-unfold' : 'el-icon-s-fold'" 
            @click="toggleDrawer">
          </el-button>
        </div>
        
        <!-- 移动端：抽屉菜单 -->
        <el-drawer 
          :visible.sync="drawerVisible" 
          direction="ltr" 
          class="mobile-drawer"
          :show-close="true"
          :modal="false"
          :with-header="false"
          size="70%"
          :before-close="handleDrawerClose">
          <div class="mobile-drawer-header">
            <div class="mobile-logo">
              <img src="@/assets/user_logo.jpg" alt="芷岸花澜" class="mobile-logo-image" />
            </div>
          </div>
          
          <div class="mobile-nav-menu">
            <div class="mobile-nav-item" :class="{'active': activeIndex === '/user'}">
              <router-link to="/user" class="mobile-nav-link" @click="closeDrawer">首页</router-link>
            </div>
            
            <div class="mobile-nav-item" :class="{'active': activeIndex.includes('/user/scenic-overview'), 'expanded': expandedItems.includes('scenic-overview')}">
              <div class="mobile-nav-title" @click="toggleExpand('scenic-overview')">
                <span>景区概况</span>
                <i class="el-icon-arrow-down"></i>
              </div>
              <div class="mobile-submenu" v-show="expandedItems.includes('scenic-overview')">
                <router-link to="/user/scenic-overview/intro" class="mobile-submenu-item" @click="closeDrawer">景区简介</router-link>
                <router-link to="/user/scenic-overview/culture" class="mobile-submenu-item" @click="closeDrawer">民族风俗</router-link>
                <router-link to="/user/scenic-overview/history" class="mobile-submenu-item" @click="closeDrawer">历史人文</router-link>
              </div>
            </div>
            
            <div class="mobile-nav-item" :class="{'active': activeIndex.includes('/user/scenic-info')}">
              <router-link to="/user/scenic-info" class="mobile-nav-link" @click="closeDrawer">景区资讯</router-link>
            </div>
            
            <div class="mobile-nav-item" :class="{'active': activeIndex.includes('/user/scenic-guide')}">
              <router-link to="/user/scenic-guide" class="mobile-nav-link" @click="closeDrawer">景区指南</router-link>
            </div>
            
            <div class="mobile-nav-item" :class="{'active': activeIndex.includes('/user/scenic-strategy'), 'expanded': expandedItems.includes('scenic-strategy')}">
              <div class="mobile-nav-title" @click="toggleExpand('scenic-strategy')">
                <span>景区攻略</span>
                <i class="el-icon-arrow-down"></i>
              </div>
              <div class="mobile-submenu" v-show="expandedItems.includes('scenic-strategy')">
                <router-link to="/user/scenic-strategy/strategy-list" class="mobile-submenu-item" @click="closeDrawer">攻略专区</router-link>
                <router-link to="/user/scenic-strategy/publish-strategy" class="mobile-submenu-item" @click="closeDrawer">发布攻略</router-link>
                <router-link to="/user/scenic-strategy/my-strategy" class="mobile-submenu-item" @click="closeDrawer">我的攻略</router-link>
              </div>
            </div>
            
            <div class="mobile-nav-item" :class="{'active': activeIndex.includes('/user/user-center'), 'expanded': expandedItems.includes('user-center')}">
              <div class="mobile-nav-title" @click="toggleExpand('user-center')">
                <span>个人中心</span>
                <i class="el-icon-arrow-down"></i>
              </div>
              <div class="mobile-submenu" v-show="expandedItems.includes('user-center')">
                <router-link to="/user/user-center/my-profile" class="mobile-submenu-item" @click="closeDrawer">我的信息</router-link>
                <router-link to="/user/user-center/my-orders" class="mobile-submenu-item" @click="closeDrawer">我的订单</router-link>
                <router-link to="/user/user-center/my-favorites" class="mobile-submenu-item" @click="closeDrawer">我的收藏</router-link>
              </div>
            </div>
          </div>
        </el-drawer>
      </div>
    </header>
    <!-- 占位元素，避免固定后页面跳动 -->
    <div class="header-placeholder"></div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      isMobile: false,
      drawerVisible: false,
      activeIndex: '/user',
      isRefreshing: false,
      expandedItems: [] // 移动端展开的菜单项
    };
  },
  created() {
    // 根据当前路由设置激活的菜单项
    this.activeIndex = this.$route.path;
    
    // 如果当前路径是景区概况主页，自动重定向到景区简介
    if (this.activeIndex === '/user/scenic-overview') {
      this.$router.push('/user/scenic-overview/intro');
    }
  },
  mounted() {
    // 初始判断屏幕宽度
    this.checkIsMobile();
    // 窗口尺寸变化时动态切换
    window.addEventListener('resize', this.checkIsMobile);
    // 添加路由变化监听
    this.$router.afterEach((to) => {
      // 路由变化后更新激活的菜单并强制关闭抽屉
      this.activeIndex = to.path;
      this.closeDrawer();
    });
    
    // 检查是否是通过刷新按钮触发的刷新
    const refreshType = localStorage.getItem('refresh_type');
    if (refreshType === 'button_refresh') {
      // 清除标记
      localStorage.removeItem('refresh_type');
      // 确保抽屉菜单关闭
      this.drawerVisible = false;
      // 确保移除可能阻止交互的类
      document.body.classList.remove('drawer-open');
      document.body.style.overflow = '';
      document.body.style.position = '';
      
      // 添加刷新成功提示
      if (this.$toast) {
        this.$toast.success({
          message: '刷新成功',
          duration: 2000
        });
      } else if (this.$message) {
        this.$message.success('刷新成功');
      }
    }
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.checkIsMobile);
  },
  watch: {
    // 监听路由变化，更新激活菜单
    '$route.path'(newPath) {
      this.activeIndex = newPath;
    },
    // 监听抽屉状态变化
    drawerVisible(newVal) {
      // 这里不添加任何影响页面交互的类
    }
  },
  methods: {
    // 根据窗口宽度判断是否为移动端
    checkIsMobile() {
      this.isMobile = window.innerWidth <= 768;
      // 如果从移动端切换到桌面端，确保抽屉关闭
      if (!this.isMobile && this.drawerVisible) {
        this.closeDrawer();
      }
    },
    // 切换移动端菜单展开状态
    toggleExpand(item) {
      if (this.expandedItems.includes(item)) {
        this.expandedItems = this.expandedItems.filter(i => i !== item);
      } else {
        this.expandedItems.push(item);
      }
    },
    // 处理菜单项选中
    handleSelect(index) {
      this.activeIndex = index;
    },
    // 打开抽屉菜单
    openDrawer() {
      this.drawerVisible = true;
    },
    // 关闭抽屉菜单
    closeDrawer() {
      this.drawerVisible = false;
      // 确保移除任何可能阻止交互的类
      document.body.classList.remove('drawer-open');
      document.body.style.overflow = '';
      document.body.style.position = '';
    },
    // 切换抽屉菜单的显示状态
    toggleDrawer() {
      this.drawerVisible = !this.drawerVisible;
    },
    // 处理抽屉关闭前的回调
    handleDrawerClose(done) {
      this.closeDrawer();
      done(); // 调用done函数关闭抽屉
    },
    // 刷新页面
    refreshPage() {
      if (this.isRefreshing) return; // 防止重复点击
      
      this.isRefreshing = true;
      
      try {
        // 显示刷新提示
        if (this.$toast) {
          this.$toast.loading({
            message: '正在刷新...',
            forbidClick: true,
            duration: 800 // 缩短加载提示时间
          });
        } else if (this.$message) {
          this.$message({
            message: '正在刷新...',
            type: 'info',
            duration: 800
          });
        }
        
        // 确保抽屉菜单关闭
        this.closeDrawer();
        
        // 在localStorage中设置标记，表示这是通过刷新按钮触发的刷新
        localStorage.setItem('refresh_type', 'button_refresh');
        
        // 延时刷新整个页面
        setTimeout(() => {
          // 刷新整个页面，而不仅是数据
          window.location.reload();
        }, 800); // 缩短延迟时间，与提示持续时间一致
        
      } catch (error) {
        console.error('刷新出错:', error);
        if (this.$toast) {
          this.$toast.fail('刷新失败');
        } else if (this.$message) {
          this.$message.error('刷新失败');
        }
        // 出错时重置状态
        this.isRefreshing = false;
      }
    },
  }
};
</script>

<style scoped>
.header {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 80px;
  background-color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

.header-placeholder {
  height: 80px;
  width: 100%;
}

.nav-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 80px;
  width: 100%;
  margin: 0;
  box-sizing: border-box;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  display: flex;
  align-items: center;
  margin: 0;
  padding: 0;
}

.logo-image {
  max-height: 60px;
  max-width: 180px;
  object-fit: contain;
  margin-right: 10px;
}

/* 桌面端导航样式 */
.desktop-nav {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

.nav-list {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-item {
  position: relative;
  height: 80px;
  display: flex;
  align-items: center;
  padding: 0 15px;
  margin: 0 5px;
  cursor: pointer;
}

/* 添加一个伪元素，扩大鼠标悬停区域 */
.nav-item::after {
  content: '';
  position: absolute;
  top: 100%;
  left: 0;
  width: 100%;
  height: 20px;
  background-color: transparent;
}

.nav-link {
  color: #333;
  font-size: 16px;
  font-weight: bold;
  text-decoration: none;
  transition: color 0.3s;
  white-space: nowrap;
}

.nav-link.no-link {
  cursor: default;
}

.nav-item:hover .nav-link {
  color: #0f9876;
}

.nav-item.active .nav-link {
  color: #0f9876;
}

/* 下拉菜单样式 */
.submenu {
  position: absolute;
  top: 90px; /* 将下拉菜单下移，从80px改为90px */
  left: 50%;
  transform: translateX(-50%);
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 10px;
  min-width: 140px;
  display: none;
  z-index: 1001;
}

.submenu::before {
  content: '';
  position: absolute;
  top: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 0;
  border-left: 8px solid transparent;
  border-right: 8px solid transparent;
  border-bottom: 8px solid #fff;
  z-index: 2;
}

/* 添加一个透明的连接区域，确保鼠标从导航项移动到子菜单时不会触发子菜单消失 */
.submenu::after {
  content: '';
  position: absolute;
  top: -10px;
  left: 0;
  width: 100%;
  height: 10px;
  background-color: transparent;
}

.nav-item:hover .submenu {
  display: block;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px) translateX(-50%); }
  to { opacity: 1; transform: translateY(0) translateX(-50%); }
}

.submenu-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.submenu-item {
  margin-bottom: 5px;
  border-radius: 6px;
}

.submenu-item:last-child {
  margin-bottom: 0;
}

.submenu-item a {
  display: block;
  padding: 10px 15px;
  color: #333;
  font-size: 14px;
  font-weight: bold;
  text-decoration: none;
  white-space: nowrap;
  transition: all 0.3s;
  border-radius: 6px;
}

.submenu-item a:hover,
.submenu-item a.router-link-active {
  color: #0f9876;
  background-color: rgba(15, 152, 118, 0.1);
}

/* 移动端样式 */
.mobile-nav-btns {
  display: flex;
  align-items: center;
}

.refresh-btn, .menu-btn {
  background: none;
  border: none;
  font-size: 24px;
  margin: 0 5px;
  padding: 0;
  color: #909399;
  transition: color 0.3s ease, transform 0.3s ease;
}

.refresh-btn {
  margin-right: 10px;
}

.refresh-btn:hover, .menu-btn:hover {
  color: #0f9876;
}

.refresh-btn.is-active, .menu-btn.is-active {
  color: #0f9876;
}

/* 移动端抽屉菜单样式 */
.mobile-drawer-header {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #eee;
}

.mobile-logo {
  text-align: center;
}

.mobile-logo-image {
  max-height: 40px;
  max-width: 140px;
  object-fit: contain;
}

.mobile-nav-menu {
  padding: 10px 0;
}

.mobile-nav-item {
  border-bottom: 1px solid #f0f0f0;
}

.mobile-nav-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  cursor: pointer;
}

.mobile-nav-link {
  display: block;
  padding: 15px 20px;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  text-decoration: none;
}

.mobile-nav-item.active .mobile-nav-link,
.mobile-nav-item.active .mobile-nav-title span {
  color: #0f9876;
}

.mobile-nav-item.expanded .el-icon-arrow-down {
  transform: rotate(180deg);
}

.el-icon-arrow-down {
  transition: transform 0.3s;
}

.mobile-submenu {
  background-color: rgba(245, 247, 250, 0.6);
  padding: 5px 0;
}

.mobile-submenu-item {
  display: block;
  padding: 12px 20px 12px 40px;
  font-size: 14px;
  color: #333;
  text-decoration: none;
  transition: all 0.3s;
}

.mobile-submenu-item:hover,
.mobile-submenu-item.router-link-active {
  color: #0f9876;
  background-color: rgba(15, 152, 118, 0.1);
}

@media (max-width: 768px) {
  .nav-container {
    padding: 0 15px;
  }
  
  .logo {
    justify-content: flex-start;
  }
  
  .logo-image {
    max-width: 140px;
    margin-right: 0;
  }
}
</style>