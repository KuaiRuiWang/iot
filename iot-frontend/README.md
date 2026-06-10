# 物联网管理平台前端

> 基于 React + Ant Design Pro 的物联网设备管理平台前端项目
> 
> 作者：[程序员鱼皮](https://github.com/liyupi)

一个功能完整的物联网设备管理平台前端项目，集成了设备管理、数据可视化、用户权限管理等核心功能。

## 🚀 项目特色

### 核心业务功能

- **物联网设备管理** - 设备添加、删除、状态监控、在线/离线管理
- **产品管理** - 物联网产品的创建和配置管理
- **设备属性管理** - 设备属性的定义和管理
- **区域管理** - 设备区域划分和地理位置管理
- **MQTT管理** - MQTT协议的连接和消息管理
- **报警日志** - 设备异常报警和日志记录
- **图片标注管理** - 图像识别和标注功能
- **摄像头管理** - 视频监控设备管理
- **数据可视化** - ECharts图表展示设备运行数据
- **用户权限管理** - 完整的用户注册、登录、权限控制系统

### 技术架构

#### 前端框架
- **Ant Design Pro 6.0.0** - 企业级中后台前端/设计语言
- **React 18.2.0** - 现代化的前端框架
- **TypeScript** - 类型安全的JavaScript超集
- **Umi 4.x** - 企业级前端应用框架
- **Ant Design 5.2.2** - 企业级UI设计语言

#### 数据可视化
- **ECharts 6.0.0** - 强大的数据可视化图表库
- **实时数据展示** - 设备运行数据实时监控
- **历史数据分析** - 设备历史数据趋势分析

#### 开发工具
- **ESLint** - 代码质量检查
- **Prettier** - 代码格式化
- **TypeScript** - 静态类型检查
- **Less** - CSS预处理器

## 📁 项目结构

```
src/
├── pages/                    # 页面组件
│   ├── Welcome.tsx          # 首页 - 设备数据可视化
│   ├── User/                # 用户相关页面
│   │   ├── Login/           # 用户登录
│   │   └── Register/        # 用户注册
│   ├── Iot/                 # 物联网功能模块
│   │   ├── Device/          # 设备管理
│   │   ├── product/         # 产品管理
│   │   ├── attribute/       # 设备属性管理
│   │   ├── region/          # 区域管理
│   │   ├── Mqtt/            # MQTT管理
│   │   ├── AlarmLog/        # 报警日志
│   │   ├── ImageEdit/       # 图片标注管理
│   │   ├── CameraManage/    # 摄像头管理
│   │   └── Charts/          # 图表展示
│   └── Admin/               # 管理员功能
│       ├── User/            # 用户管理
│       ├── OperatorDict/    # 规则字典管理
│       └── ImageBase64/     # 图片Base64转换
├── services/                # API服务层
│   └── backend/             # 后端接口定义
├── components/              # 公共组件
├── constants/               # 常量定义
└── assets/                  # 静态资源
```

## 🛠️ 快速开始

### 环境要求

- Node.js >= 16.0.0
- npm 或 yarn 或 pnpm

### 安装依赖

```bash
# 使用 npm
npm install

# 使用 yarn
yarn install

# 使用 pnpm (推荐)
pnpm install
```

### 开发环境启动

```bash
# 启动开发服务器
npm run start:dev

# 或者
yarn start:dev

# 或者
pnpm start:dev
```

### 构建生产版本

```bash
# 构建项目
npm run build

# 预览构建结果
npm run preview
```

## 🔧 配置说明

### 后端接口配置

项目使用 OpenAPI 自动生成后端接口代码，接口定义位于 `src/services/backend/` 目录。

### 代理配置

开发环境代理配置位于 `config/proxy.ts`，可根据后端服务地址进行调整：

```typescript
export default {
  dev: {
    '/api/': {
      target: 'http://localhost:8080', // 后端服务地址
      changeOrigin: true,
    },
  },
};
```

### 路由配置

路由配置位于 `config/routes.ts`，支持动态路由和权限控制。

## 📊 功能模块详解

### 物联网设备管理
- 设备的增删改查操作
- 设备在线状态监控
- 设备运行数据实时展示
- 设备历史数据查询和分析

### 数据可视化
- 基于 ECharts 的实时数据图表
- 设备运行状态趋势分析
- 多维度数据展示
- 自定义图表配置

### 权限管理
- 基于角色的访问控制 (RBAC)
- 用户登录/注册
- 管理员用户管理
- 页面级权限控制

## 🔐 权限说明

项目实现了完整的权限管理系统：

- **普通用户**: 可访问基础功能和个人信息管理
- **管理员**: 拥有所有功能权限，包括用户管理、系统配置等

权限控制通过 `access.ts` 文件配置，支持页面级和功能级权限控制。

## 📝 开发规范

### 代码规范
- 使用 ESLint 进行代码质量检查
- 使用 Prettier 进行代码格式化
- 遵循 TypeScript 类型安全规范

### 提交规范
```bash
# 代码检查
npm run lint

# 格式化代码
npm run prettier

# 类型检查
npm run tsc
```

## 🚀 部署

### 构建部署包
```bash
npm run build
```

构建完成后，`dist` 目录包含所有静态文件，可直接部署到静态文件服务器。

### 环境变量配置
- `REACT_APP_ENV`: 运行环境 (dev/test/pre/prod)
- `UMI_ENV`: Umi 环境配置

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目仅供学习交流使用。

## 🔗 相关链接

- [Ant Design Pro 官方文档](https://pro.ant.design/)
- [React 官方文档](https://reactjs.org/)
- [ECharts 官方文档](https://echarts.apache.org/)
- [Umi 官方文档](https://umijs.org/)

## 📞 技术支持

如有问题，请通过以下方式联系：

- 提交 Issue
- 发送邮件至项目维护者
- 加入技术交流群

---

⭐ 如果这个项目对你有帮助，请给个 Star 支持一下！

