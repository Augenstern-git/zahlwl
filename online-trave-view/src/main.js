import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import request from '@/utils/request'

import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'

// 引入Vant UI
import Vant from 'vant'
import 'vant/lib/index.css'
import '@/assets/css/global.css'
import '@/assets/styles/global.css'

// 引入响应式工具
import { initResponsive, isMobile } from '@/utils/responsive'

// 引入懒加载指令
import LazyLoad from '@/directives/lazy-load'

// 引入图片错误处理指令
import directives from '@/utils/directives'

// 添加事件总线
Vue.prototype.$bus = new Vue()

// 使用 ElementUI
Vue.use(ElementUI)
// 使用Vant UI
Vue.use(Vant)

// 注册全局指令
Vue.directive('lazy', LazyLoad)
// 注册图片错误处理指令
Vue.directive(directives.imgError, Vue.directive('img-error'))

// 将设备检测方法添加到Vue原型
Vue.prototype.$isMobile = isMobile

Vue.config.productionTip = false

Vue.prototype.$request = request
Vue.prototype.$baseUrl = process.env.VUE_APP_BASE_API

// 初始化响应式设置
initResponsive()

// 创建Vue实例
const app = new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')

export default app
