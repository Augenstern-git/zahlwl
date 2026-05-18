# 芷岸花澜文旅系统

## 项目介绍

芷岸花澜文旅系统是一个综合性旅游服务网站，为用户提供景区信息浏览、门票预订、旅游攻略查询等功能。系统分为前台用户界面和后台管理系统两部分，支持多种用户角色（普通用户、商家、管理员）的不同操作权限。

## 功能特点

### 前台用户界面
- **用户认证**：注册、登录、找回密码
- **景区浏览**：查看景区概况、分类浏览、详情查看
- **门票预订**：在线选择门票、下单支付
- **旅游攻略**：查看景点攻略、用户评价
- **个人中心**：订单管理、收藏管理、评价管理
- **意见反馈**：提交反馈意见

### 后台管理系统
- **用户管理**：用户信息管理、权限控制
- **景区管理**：景区信息维护、分类管理、照片管理
- **门票管理**：票价设置、库存管理
- **订单管理**：订单查询、状态更新
- **评价管理**：评价审核、回复
- **攻略管理**：攻略发布、编辑
- **资讯管理**：资讯分类、内容发布
- **轮播图管理**：首页轮播图设置
- **反馈管理**：用户反馈处理
- **公告管理**：系统公告发布
- **日志管理**：系统操作日志查看

## 技术栈

### 前端
- **框架**：Vue 2.6
- **路由**：Vue Router 3.5
- **状态管理**：Vuex 3.6 + vuex-persistedstate
- **UI组件**：Element UI + Vant UI
- **HTTP请求**：Axios
- **富文本编辑器**：WangEditor
- **数据可视化**：ECharts
- **加密处理**：Crypto-js

### 后端
- 后端接口基于RESTful API设计
- 接口基础路径：`/api/online-travel-sys/v1.0`

## 安装与运行

### 环境要求
- Node.js (推荐 v14 或更高版本)
- npm 或 yarn

### 安装依赖
```bash
# 使用npm
npm install

# 或使用yarn
yarn install
```

### 开发环境运行
```bash
# 使用npm
npm run dev

# 或使用yarn
yarn dev
```

### 生产环境构建
```bash
# 使用npm
npm run build

# 或使用yarn
yarn build
```

## 项目结构

```
src/
├── api/              # API接口模块
├── assets/           # 静态资源
├── components/       # 公共组件
├── directives/       # 自定义指令
├── router/           # 路由配置
├── store/            # Vuex状态管理
├── utils/            # 工具函数
├── views/            # 页面视图
│   ├── admin/        # 后台管理系统页面
│   ├── login/        # 登录页面
│   ├── register/     # 注册页面
│   ├── forget-password/ # 忘记密码页面
│   ├── terms/        # 用户协议页面
│   └── user/         # 前台用户页面
├── App.vue           # 根组件
└── main.js           # 入口文件
```

## 用户角色与权限

系统支持三种用户角色：
- **管理员(admin)**：拥有系统全部功能权限
- **商家(merchant)**：管理景区信息、门票、订单等
- **普通用户(user)**：浏览景区、预订门票、发表评价等

## 开发配置

### 代理配置
本地开发时，API请求会被代理到后端服务器：

```javascript
// vue.config.js
devServer: {
  port: 8080,
  proxy: {
    '/api': {
      target: 'http://localhost:8081',
      changeOrigin: true
    }
  }
}
```

### 环境变量
可以在项目根目录创建 `.env.development` 和 `.env.production` 文件来配置不同环境的变量。

## 安全性

- 用户密码使用加密算法处理后再传输
- 使用token进行身份验证
- API请求拦截器确保敏感操作需要授权

## 浏览器兼容性

支持的浏览器：
- Chrome (最新版)
- Firefox (最新版)
- Safari (最新版)
- Edge (最新版)

## 贡献指南

1. Fork 本仓库
2. 创建您的特性分支 (`git checkout -b feature/amazing-feature`)
3. 提交您的更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 打开一个 Pull Request

## 许可证

[MIT](LICENSE)


