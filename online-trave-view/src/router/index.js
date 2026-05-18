import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'
// 解决导航栏或者底部导航tabBar中的vue-router在3.0版本以上频繁点击菜单报错的问题。
const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => err)
}

Vue.use(VueRouter)

// 路由配置
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/forget-password',
    name: 'ForgetPassword',
    component: () => import('@/views/forget-password/ForgetPassword.vue'),
    meta: { title: '忘记密码' }
  },
  {
    path: '/404',
    name: 'NotFull',
    component: () => import('@/components/404.vue'),
    meta: { title: '404' }
  },
  {
    path: '/terms',
    name: 'Terms',
    component: () => import('@/views/terms/Terms.vue'),
    meta: { title: '用户协议' }
  },
  // 后台管理系统路由
  {
    path: '/admin',
    component: () => import('@/views/admin/index.vue'),
    meta: { requiresAuth: true, roles: ['admin', 'merchant'] },
    children: [
      {
        path: '',
        redirect: '/admin/home'
      },
      {
        path: 'home',
        name: 'AdminHome',
        component: () => import('@/views/admin/manager/Home.vue'),
        meta: { title: '系统首页' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/admin/manager/User.vue'),
        meta: { title: '用户管理', roles: ['admin'] }
      },
      {
        path: 'logs',
        name: 'Logs',
        component: () => import('@/views/admin/manager/Logs.vue'),
        meta: { title: '日志管理', roles: ['admin'], icon: 'el-icon-document' }
      },
      {
        path: 'announcement',
        name: 'Announcement',
        component: () => import('@/views/admin/manager/Announcement.vue'),
        meta: { title: '公告管理', icon: 'el-icon-bell' }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/admin/manager/Order.vue'),
        meta: { title: '订单管理', icon: 'el-icon-shopping-cart-full' }
      },
      {
        path: 'evaluation',
        name: 'Evaluation',
        component: () => import('@/views/admin/manager/Evaluation.vue'),
        meta: { title: '评价管理', icon: 'el-icon-star-on' }
      },
      {
        path: 'scenicInfoCategory',
        name: 'ScenicInfoCategory',
        component: () => import('@/views/admin/manager/ScenicInfoCategory.vue'),
        meta: { title: '资讯分类' }
      },
      {
        path: 'scenicInfo',
        name: 'ScenicInfo',
        component: () => import('@/views/admin/manager/ScenicInfo.vue'),
        meta: { title: '资讯信息' }
      },

      {
        path: 'scenicCategory',
        component: () => import('@/views/admin/manager/ScenicCategory'),
        name: 'ScenicCategory',
        meta: { title: '景区分类', icon: 'el-icon-collection' }
      },

      {
        path: 'scenicArea',
        component: () => import('@/views/admin/manager/ScenicArea'),
        name: 'ScenicArea',
        meta: { title: '景区信息', icon: 'el-icon-location' }
      },

      {
        path: 'scenicAreaPic',
        component: () => import('@/views/admin/manager/ScenicAreaPic'),
        name: 'ScenicAreaPic',
        meta: { title: '景区照片', icon: 'el-icon-picture' }
      },

      {
        path: 'ticketPrice',
        component: () => import('@/views/admin/manager/TicketPrice'),
        name: 'TicketPrice',
        meta: { title: '门票价格', icon: 'el-icon-ticket' }
      },

      {
        path: 'scenicStrategy',
        component: () => import('@/views/admin/manager/ScenicStrategy'),
        name: 'ScenicStrategy',
        meta: { title: '景点攻略', icon: 'el-icon-notebook-2' }
      },

      {
        path: 'feedback',
        component: () => import('@/views/admin/manager/Feedback'),
        name: 'Feedback',
        meta: { title: '意见反馈', icon: 'el-icon-chat-line-square' }
      },

      {
        path: 'carousel',
        component: () => import('@/views/admin/manager/Carousel'),
        name: 'Carousel',
        meta: { title: '轮播图管理', icon: 'el-icon-picture-outline-round' }
      },

      {
        path: '/403',
        name: 'Forbidden',
        component: () => import('@/views/admin/layout/403.vue'),
        meta: { title: '403' }
      },
    ]
  },
  // 前台旅游网站路由
  {
    path: '/user',
    component: () => import('@/views/user/index.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/user/layout/index.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'scenic-overview',
        component: () => import('@/views/user/scenic-overview/index.vue'),
        meta: { title: '景区概况' },
        children: [
          {
            path: '',
            name: 'ScenicOverview',
            redirect: 'intro'
          },
          {
            path: 'intro',
            name: 'ScenicIntro',
            component: () => import('@/views/user/scenic-overview/index.vue'),
            meta: { title: '景区简介' }
          },
          {
            path: 'culture',
            name: 'ScenicCulture',
            component: () => import('@/views/user/scenic-overview/index.vue'),
            meta: { title: '民族风俗' }
          },
          {
            path: 'history',
            name: 'ScenicHistory',
            component: () => import('@/views/user/scenic-overview/index.vue'),
            meta: { title: '历史人文' }
          }
        ]
      },
      {
        path: 'scenic-view',
        name: 'ScenicView',
        component: () => import('@/views/user/scenic-strategy/strategy-list.vue'), // 临时使用攻略专区页面
        meta: { title: '景区视角' }
      },
      {
        path: 'scenic-info',
        name: 'UserScenicInfo',
        component: () => import('@/views/user/scenic-info/index.vue'),
        meta: { title: '景区资讯' }
      },
      {
        path: 'scenic-info/detail/:id',
        name: 'ScenicInfoDetail',
        component: () => import('@/views/user/scenic-info/components/detail.vue'),
        meta: { title: '资讯详情' }
      },
      {
        path: 'scenic-guide',
        name: 'ScenicGuide',
        component: () => import('@/views/user/scenic-guide/index.vue'),
        meta: { title: '景区指南' }
      },
      {
        path: 'scenic-guide/detail/:id',
        name: 'ScenicDetail',
        component: () => import('@/views/user/scenic-guide/components/ScenicDetail.vue'),
        meta: { title: '景区详情' }
      },
      {
        path: 'scenic-strategy/strategy-list',
        name: 'StrategyList',
        component: () => import('@/views/user/scenic-strategy/strategy-list.vue'),
        meta: { title: '攻略专区' }
      },
      {
        path: 'scenic-strategy/publish-strategy',
        name: 'PublishStrategy',
        component: () => import('@/views/user/scenic-strategy/publish-strategy.vue'),
        meta: { title: '发布攻略', requiresAuth: true }
      },
      {
        path: 'scenic-strategy/my-strategy',
        name: 'MyStrategy',
        component: () => import('@/views/user/scenic-strategy/my-strategy.vue'),
        meta: { title: '我的攻略', requiresAuth: true }
      },
      {
        path: 'scenic-strategy/detail/:id',
        name: 'StrategyDetail',
        component: () => import('@/views/user/scenic-strategy/strategy-detail.vue'),
        meta: { title: '攻略详情' }
      },
      {
        path: 'system-notice',
        name: 'SystemNotice',
        component: () => import('@/views/user/system-notice/index.vue'),
        meta: { title: '系统公告' }
      },

      {
        path: 'user-center/my-profile',
        name: 'MyProfile',
        component: () => import('@/views/user/user-center/my-profile.vue'),
        meta: { title: '我的信息', requiresAuth: true }
      },
      {
        path: 'user-center/my-orders',
        name: 'MyOrders',
        component: () => import('@/views/user/user-center/my-orders.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: 'user-center/my-favorites',
        name: 'MyFavorites',
        component: () => import('@/views/user/user-center/my-favorites.vue'),
        meta: { title: '我的收藏', requiresAuth: true }
      },
      {
        path: 'feedback',
        name: 'UserFeedback',
        component: () => import('@/views/user/feedback/index.vue'),
        meta: { title: '意见反馈', requiresAuth: true }
      },
      {
        path: 'payment/alipay',
        name: 'AlipayRedirect',
        component: () => import('@/views/user/payment/AlipayRedirect.vue'),
        meta: { title: '支付宝支付', requiresAuth: true }
      },
      {
        path: 'payment/result',
        name: 'PaymentResult',
        component: () => import('@/views/user/payment/PaymentResult.vue'),
        meta: { title: '支付结果', requiresAuth: true }
      },
    ]
  },

  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '*',
    redirect: '/404'
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 设置文档标题
const setDocumentTitle = (title) => {
  document.title = title ? `${title} - 芷岸花澜文旅系统` : '芷岸花澜文旅系统';
}

router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta && to.meta.title) {
    setDocumentTitle(to.meta.title);
  }

  // 定义白名单路径，未登录用户可以访问
  const whiteList = ['/login', '/register', '/forget-password', '/terms', '/404'];
  
  // 检查用户是否已登录
  const isLoggedIn = store.getters.isLoggedIn;
  
  // 如果用户未登录且访问的不是白名单页面，重定向到登录页
  if (!isLoggedIn && !whiteList.some(path => to.path === path || to.path.startsWith(path + '/'))) {
    console.log('路由守卫: 未登录用户尝试访问非白名单页面，重定向到登录页');
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    });
    return;
  }

  // 禁止普通用户访问管理后台路径
  if (to.path.startsWith('/admin')) {
    const userRole = store.state.user.role; // 0-管理员, 1-普通用户, 2-商家
    
    // 只允许管理员(0)和商家(2)访问后台
    if (userRole !== 0 && userRole !== 2) {
      console.log('权限验证: 普通用户尝试访问后台，重定向到用户主页');
      // 普通用户重定向到用户主页而不是403
      next('/user');
      return;
    }
  }

  // 处理需要特定角色权限的路由
  if (to.meta.roles && to.meta.roles.length > 0) {
    const userRole = store.state.user.role; // 数字角色: 0-管理员, 1-用户, 2-商家
    const userRoleName = store.state.user.roleName; // 字符串角色名: 管理员, 普通用户, 商家
    
    // 打印调试信息
    console.log('权限验证:', {
      路由: to.path,
      需要角色: to.meta.roles,
      用户角色: userRole,
      用户角色名: userRoleName
    });
    
    // 管理员(role=0)可以访问所有页面
    if (userRole === 0) {
      console.log('权限验证: 管理员访问权限通过');
      next();
      return;
    }
    
    // 其他角色需要检查权限
    let rolesToCheck = [];
    if (userRoleName) {
      rolesToCheck = [userRoleName.toLowerCase()];
      if (userRole === 0) rolesToCheck.push('admin');
      if (userRole === 1) rolesToCheck.push('user');
      if (userRole === 2) rolesToCheck.push('merchant');
    }
    
    // 检查是否有访问权限
    const hasPermission = to.meta.roles.some(role => {
      return rolesToCheck.includes(role.toLowerCase());
    });
    
    if (!hasPermission) {
      console.log('权限验证: 无访问权限，跳转到403页面');
      next('/403');
      return;
    }
    
    console.log('权限验证: 访问权限通过');
  }
  
  // 其他情况直接放行
  next();
});

// 全局后置钩子
router.afterEach(() => {
  // 页面加载完成后，滚动到顶部
  window.scrollTo(0, 0);
});

export default router
