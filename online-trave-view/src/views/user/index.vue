<template>
  <div class="user-layout">
    <!-- 顶部导航栏，根据路由meta.hideHeader属性控制显示 -->
    <home-header v-if="!shouldHideHeader" />
    <!-- 路由视图，使用keep-alive缓存首页 -->
    <div class="content-container">
      <keep-alive include="Home">
        <router-view></router-view>
      </keep-alive>
    </div>
    <!-- 底部版权信息，仅在非首页且不需要隐藏导航栏的页面显示 -->
    <home-footer v-if="!isHomePage && !shouldHideHeader" />
  </div>
</template>

<script>
import HomeHeader from "./layout/HomeHeader.vue";
import HomeFooter from "./layout/HomeFooter.vue";

export default {
  name: "UserLayout",
  components: {
    HomeHeader,
    HomeFooter,
  },
  computed: {
    isHomePage() {
      // 判断当前是否为首页
      return this.$route.path === "/user" || this.$route.path === "/user/";
    },
    shouldHideHeader() {
      // 根据路由meta.hideHeader属性判断是否隐藏顶部导航栏
      return this.$route.meta && this.$route.meta.hideHeader === true;
    },
  },
};
</script>

<style scoped>
.user-layout {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  overflow-x: hidden; /* 防止水平溢出 */
  overflow-y: visible; /* 允许垂直滚动 */
  position: relative; /* 确保定位正确 */
}

.content-container {
  flex: 1;
  margin-top: 0; /* 移除顶部间距 */
  transition: all 0.3s ease; /* 添加页面切换过渡效果 */
  height: auto; /* 允许高度自适应内容 */
}
</style>
