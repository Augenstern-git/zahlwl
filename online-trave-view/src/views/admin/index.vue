<template>
  <div class="admin-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="asideWidth" class="aside-container">
        <div class="logo-container">
          <img
            src="@/assets/admin_logo.png"
            alt=""
            class="logo-img"
            v-img-error
          />
          <span class="logo-title" v-show="!isCollapse">芷岸花澜后台</span>
        </div>

        <el-menu
          :default-openeds="defaultOpeneds"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          background-color="#001529"
          text-color="rgba(255, 255, 255, 0.65)"
          active-text-color="#fff"
          class="menu-container"
          :default-active="$route.path"
        >
          <el-menu-item index="/admin/home">
            <i class="el-icon-s-home"></i>
            <span slot="title">系统首页</span>
          </el-menu-item>

          <!-- 景区管理模块 - 商家可见 -->
          <el-submenu index="scenic">
            <template slot="title">
              <i class="el-icon-location"></i>
              <span>景区管理</span>
            </template>
            <el-menu-item index="/admin/scenicCategory">
              <i class="el-icon-collection"></i>
              <span slot="title">景区分类</span>
            </el-menu-item>
            <el-menu-item index="/admin/scenicArea">
              <i class="el-icon-location"></i>
              <span slot="title">景区信息</span>
            </el-menu-item>
            <el-menu-item index="/admin/scenicAreaPic">
              <i class="el-icon-picture"></i>
              <span slot="title">图片管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/ticketPrice">
              <i class="el-icon-money"></i>
              <span slot="title">价格管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/scenicStrategy">
              <i class="el-icon-notebook-2"></i>
              <span slot="title">景点攻略</span>
            </el-menu-item>
          </el-submenu>
          <el-menu-item index="/admin/order">
            <i class="el-icon-shopping-cart-full"></i>
            <span slot="title">订单管理</span>
          </el-menu-item>
          
          <!-- 以下菜单仅管理员可见 -->
          <el-menu-item index="/admin/announcement" v-if="roleName === '管理员'">
            <i class="el-icon-bell"></i>
            <span slot="title">公告管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/evaluation" v-if="roleName === '管理员'">
            <i class="el-icon-star-on"></i>
            <span slot="title">评论管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/feedback" v-if="roleName === '管理员'">
            <i class="el-icon-chat-line-square"></i>
            <span slot="title">意见反馈</span>
          </el-menu-item>
          <el-menu-item index="/admin/carousel" v-if="roleName === '管理员'">
            <i class="el-icon-picture-outline-round"></i>
            <span slot="title">轮播图管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/user" v-if="roleName === '管理员'">
            <i class="el-icon-user"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/logs" v-if="roleName === '管理员'">
            <i class="el-icon-document"></i>
            <span slot="title">日志管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/scenicInfoCategory" v-if="roleName === '管理员'">
            <i class="el-icon-collection"></i>
            <span slot="title">资讯分类</span>
          </el-menu-item>
          <el-menu-item index="/admin/scenicInfo" v-if="roleName === '管理员'">
            <i class="el-icon-document"></i>
            <span slot="title">资讯信息</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <!-- 头部区域 -->
        <el-header>
          <div class="header-left">
            <i
              :class="collapseIcon"
              class="collapse-btn"
              @click="handleCollapse"
            ></i>
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin/home' }"
                >首页</el-breadcrumb-item
              >
              <el-breadcrumb-item>{{ currentMenuTitle }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <template v-if="isLoggedIn">
              <el-dropdown trigger="hover" @command="handleCommand">
                <div class="user-info">
                  <el-avatar
                    :size="40"
                    :src="formatImageUrl(userInfo.userAvatar)"
                    icon="el-icon-user-solid"
                    v-img-error
                    @error="handleImageError"
                  ></el-avatar>
                  <span class="username">{{ userInfo.userName }}</span>
                  <i class="el-icon-arrow-down"></i>
                </div>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="profile">
                    <i class="el-icon-user"></i> 个人信息
                  </el-dropdown-item>
                  <el-dropdown-item command="password">
                    <i class="el-icon-lock"></i> 修改密码
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <i class="el-icon-switch-button"></i> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </template>
            <template v-else>
              <div class="user-info" @click="goToLogin">
                <el-avatar :size="40" icon="el-icon-user-solid"></el-avatar>
                <span class="username">点击登录</span>
              </div>
            </template>
          </div>
        </el-header>

        <!-- 主体区域 -->
        <el-main class="main-container">
          <router-view @update:user="updateUser" />
        </el-main>
      </el-container>
    </el-container>
    <user-profile
      :profile-visible.sync="profileVisible"
      :password-visible.sync="passwordVisible"
    />
  </div>
</template>

<script>
import { mapState, mapGetters, mapActions } from "vuex";
import UserProfile from "./layout/UserProfile.vue";
import { formatImageUrl, handleImageError } from "@/utils/imageUtils";
import { DEFAULT_IMAGE_URL } from "@/utils/constants";

export default {
  name: "Manager",
  components: {
    UserProfile,
  },
  data() {
    return {
      isCollapse: false,
      asideWidth: "200px",
      collapseIcon: "el-icon-s-fold",
      menuTitles: {
        "/admin/home": "系统首页",
        "/admin/user": "用户管理",
        "/admin/logs": "日志管理",
        "/admin/announcement": "公告管理",
        "/admin/order": "订单管理",
        "/admin/evaluation": "评论管理",
        "/admin/feedback": "意见反馈",
        "/admin/scenicInfoCategory": "资讯分类",
        "/admin/scenicInfo": "资讯信息",
        "/admin/scenicCategory": "景区分类",
        "/admin/scenicArea": "景区信息",
        "/admin/scenicAreaPic": "图片管理",
        "/admin/ticketPrice": "价格管理",
        "/admin/scenicStrategy": "景点攻略",
        "/admin/carousel": "轮播图管理",
      },
      profileVisible: false,
      passwordVisible: false,
    };
  },
  computed: {
    ...mapState({
      userInfo: (state) => state.user,
    }),
    ...mapGetters(["isLoggedIn", "userRoleName"]),
    roleName() {
      return this.userInfo?.roleName || "";
    },
    currentMenuTitle() {
      return this.menuTitles[this.$route.path] || "";
    },
    defaultOpeneds() {
      const path = this.$route.path;
      if (
        path.includes("/admin/scenicInfo") ||
        path.includes("/admin/scenicInfoCategory")
      ) {
        return ["info"];
      }
      if (
        path === "/admin/scenicCategory" ||
        path === "/admin/scenicArea" ||
        path === "/admin/scenicAreaPic" ||
        path === "/admin/ticketPrice" ||
        path === "/admin/scenicStrategy"
      ) {
        return ["scenic"];
      }
      return [];
    },
  },
  created() {
    // 删除这里的fetchUserInfo调用，因为登录时已经获取了用户信息
    // this.fetchUserInfo()
  },
  methods: {
    ...mapActions(["logout", "getUserInfo"]),
    // 删除不必要的fetchUserInfo方法
    // async fetchUserInfo() {
    //   if (this.isLoggedIn) {
    //     await this.getUserInfo()
    //   }
    // },
    updateUser(user) {
      this.$store.commit("SET_USER_INFO", user);
    },
    handleCollapse() {
      this.isCollapse = !this.isCollapse;
      this.asideWidth = this.isCollapse ? "64px" : "200px";
      this.collapseIcon = this.isCollapse
        ? "el-icon-s-unfold"
        : "el-icon-s-fold";
    },
    handleCommand(command) {
      switch (command) {
        case "profile":
          this.profileVisible = true;
          break;
        case "password":
          this.passwordVisible = true;
          break;
        case "logout":
          this.handleLogout();
          break;
      }
    },
    async handleLogout() {
      try {
        await this.$confirm("确认退出登录?", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });
        await this.logout();
        this.$router.push("/login");
        this.$message.success("退出登录成功");
      } catch (error) {
        if (error !== "cancel") {
          console.error("退出登录失败:", error);
        }
      }
    },
    goToLogin() {
      this.$router.push("/login");
    },
    // 格式化图片URL
    formatImageUrl(url) {
      return formatImageUrl(url);
    },
    // 处理图片加载错误
    handleImageError(event) {
      handleImageError(event);
    },
  },
};
</script>


<style scoped>
/* 样式和你原来的一致，可以继续用 */
.el-menu--inline {
  background-color: #000c17 !important;
}
.el-menu--inline .el-menu-item {
  background-color: #000c17 !important;
  padding-left: 49px !important;
}
.el-menu-item:hover,
.el-submenu__title:hover {
  color: #fff !important;
}
.el-submenu__title:hover i {
  color: #fff !important;
}
.el-menu-item:hover i {
  color: #fff !important;
}
.el-menu-item.is-active {
  background-color: #1890ff !important;
  border-radius: 5px !important;
  width: calc(100% - 8px);
  margin-left: 4px;
}
.el-menu-item.is-active i,
.el-menu-item.is-active .el-tooltip {
  margin-left: -4px;
}
.el-menu-item {
  height: 40px !important;
  line-height: 40px !important;
}
.el-submenu__title {
  height: 40px !important;
  line-height: 40px !important;
}
.el-submenu .el-menu-item {
  min-width: 0 !important;
}
.el-menu--inline .el-menu-item.is-active {
  padding-left: 45px !important;
}
.aside-container {
  min-height: 100vh;
  background-color: #001529;
  transition: width 0.3s;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
}
.logo-container {
  height: 60px;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.logo-img {
  width: 40px;
  height: 40px;
}
.logo-title {
  margin-left: 5px;
  font-size: 20px;
  transition: all 0.3s;
  white-space: nowrap;
  opacity: 1;
  visibility: visible;
  max-width: 150px;
}
.logo-title.hidden {
  max-width: 0;
  opacity: 0;
  margin-left: 0;
  visibility: hidden;
}
.menu-container {
  border: none;
}
.el-header {
  background-color: #fff;
  color: #333;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  height: 60px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  transition: color 0.3s;
}
.collapse-btn:hover {
  color: #409eff;
}
.el-breadcrumb {
  line-height: 60px;
}
.el-breadcrumb__item {
  font-size: 14px;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 15px;
  height: 50px;
  border-radius: 25px;
  padding: 0 10px;
  height: 40px;
  border-radius: 20px;
  transition: background-color 0.3s;
}
.user-info:hover {
  background-color: rgba(0, 0, 0, 0.05);
}
.username {
  margin-left: 8px;
  font-size: 14px;
  color: #606266;
}
.el-dropdown-menu__item i {
  margin-right: 8px;
}
.main-container {
  height: calc(100vh - 60px);
  overflow-y: auto;
  padding: 20px;
  background-color: #ffffff;
}

.main-container::-webkit-scrollbar {
  width: 6px;
}

.main-container::-webkit-scrollbar-thumb {
  background-color: #909399;
  border-radius: 3px;
}

.main-container::-webkit-scrollbar-track {
  background-color: #f0f2f5;
}
</style>
