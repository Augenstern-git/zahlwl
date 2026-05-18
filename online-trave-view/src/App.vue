<template>
  <div id="app">
    <router-view />
  </div>
</template>

<style>
/* 仅保留必要的样式重置 */
html, body {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  background-color: #f5f5f5; /* 添加灰色背景 */
}

#app {
  font-family: 'Avenir', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  width: 100%;
  height: 100%;
  overflow: auto;
  background-color: #f5f5f5; /* 添加灰色背景 */
}

/* 防止抽屉打开时页面滚动 */
.drawer-open {
  overflow: hidden !important;
}
</style>
