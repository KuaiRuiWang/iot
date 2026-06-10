
## 📖 项目简介

这是一个基于 SpringBoot 3.5.4 和 JDK 21 的获得物联网竞赛省二等奖项目，集成了设备管理、数据可视化、AI 图像处理、MQTT 通信等功能。

![img.png](image/img.png)

## 项目亮点
 - 通过对物联网设备的多层抽象，实现多种物联网设备的适配，比如一个设备它是属于某一类产品，该产品有不同的属性，比如温度、湿度、PM2.5、CO2 等。而
具体的设备则是该种产品实例化的具体实物。就比如你有一台手机型号是小米17，你手上的叫设备，而小米小米17是一种产品，而具体产品实例化出来的是某一个设备。
 - ![设备抽象图.png](image%2F%E8%AE%BE%E5%A4%87%E6%8A%BD%E8%B1%A1%E5%9B%BE.png)
 - 首先属性管理模块，可以通过这里添加一个产品具有哪些属性其中属性名称是前端端展示的属性名称，属性字段名是下位机要传的参数名下位机字段按这个字段来上发数据。
 - ![设备属性.png](image%2F%E8%AE%BE%E5%A4%87%E5%B1%9E%E6%80%A7.png)
 - 比如现在有个设备它要采集水位，那么它的产品需要添加一个水位属性，配置好属性字段名（`valueName`）后，下位机按该字段名上报 JSON 数据即可。

   **举例**：假设水位监测设备的产品配置了以下属性：

   | 属性名 (name) | 属性字段名 (valueName) | 数据类型 | 单位 |
   |---|---|---|----|
   | 水位 | shuiwei | Double | cm |
   | 温度 | wendu | Double | ℃  |
   | 运行状态 | status | Integer | -  |

   ![添加属性.png](image%2F%E6%B7%BB%E5%8A%A0%E5%B1%9E%E6%80%A7.png)

   则该设备下位机通过 MQTT 发送数据格式为：

   ```json
   {"shuiwei": 2.5, "wendu": 26.3, "status": 1}
   ```

   > **注意**：属性字段名（`valueName`）是下位机上报时的参数名，属性名（`name`）是前端展示的名称。下位机必须按 `valueName` 来上报。数据类型后端会根据提前设置的type自动解析不需要关心
 - 产品管理则是可以将这些属性配置到产品中，关联后就可以去实例化一个真实的物联网设备了。
 - ![产品管理.png](image%2F%E4%BA%A7%E5%93%81%E7%AE%A1%E7%90%86.png)
 - 选择一个产品和可以关联该设备在哪个区域然后实例化设备
 - ![实例化设备.png](image%2F%E5%AE%9E%E4%BE%8B%E5%8C%96%E8%AE%BE%E5%A4%87.png)
 - 实例化后的设备会自动生成**topic**下位机订阅这个**topic** 就可以和系统建立通讯下发和上发数据了，并且展开后可以看到实时运行数据
 - ![设备.png](image%2F%E8%AE%BE%E5%A4%87.png)
 - 再是首页，首页可以选择实例后的设备展示图表，其中图表也不需要额外写代码，根据配好的属性值就可以显示了
 - ![首页.png](image%2F%E9%A6%96%E9%A1%B5.png)
 - 属性在创建后可以添加报警规则
 - ![属性报警规则.png](image%2F%E5%B1%9E%E6%80%A7%E6%8A%A5%E8%AD%A6%E8%A7%84%E5%88%99.png)
## 🚀 技术栈

### 后端技术
- **Java 21** - 最新 LTS 版本
- **Spring Boot 3.5.4** - 企业级应用框架
- **Spring AI 1.0.0** - AI 集成框架
- **MyBatis Plus 3.5.5** - 数据持久层框架
- **MySQL 8.0** - 关系型数据库
- **Redis** - 缓存和会话管理
- **Elasticsearch** - 全文搜索引擎

### 核心功能组件
- **MQTT** - 物联网设备通信协议
- **MinIO** - 对象存储服务
- **阿里云通义千问** - AI 大模型集成
- **OpenAI** - AI 图像处理

### 开发工具
- **Knife4j** - API 文档生成
- **Lombok** - 代码简化
- **Hutool** - Java 工具库
- **EasyExcel** - Excel 处理

## 🎯 核心功能

### 1. 设备管理
- 设备添加、删除、更新
- 设备在线/离线状态管理
- 设备运行数据监控
- 设备运行历史数据查询

### 2. 数据可视化
- ECharts 图表展示
- 在线设备统计
- 设备运行数据图表
- 历史数据趋势分析

### 3. AI 图像处理
- 图像智能编辑
- Base64 图像转换
- 批量图像处理
- AI 图像标注

### 4. 用户管理
- 用户注册登录
- 用户权限管理
- 会话管理


### 6. 报警系统
- 设备报警日志
- 实时报警通知
- 报警历史查询

## 📁 项目结构

```
src/main/java/com/yupi/springbootinit/
├── annotation/          # 自定义注解
├── aop/                # AOP 切面
├── common/             # 通用工具类
├── config/             # 配置类
├── constant/           # 常量定义
├── controller/         # 控制器层
├── esdao/             # Elasticsearch 数据访问（暂时没用到）
├── exception/         # 异常处理
├── manager/           # 业务管理层
├── mapper/            # MyBatis 映射器
├── model/             # 数据模型
├── mqtt/              # MQTT 相关
├── service/           # 服务层
├── serviceDomin/      # 领域服务
```

## 🛠️ 快速开始

### 环境要求
- JDK 21+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Elasticsearch 8.0+

### 1. 克隆项目
```bash
git clone https://github.com/liyupi/springboot-init.git
cd springboot-init
```

### 2. 数据库初始化
执行 `sql/springboot-init.sql` 文件创建数据库表：
```sql
-- 创建数据库
CREATE DATABASE springboot_init;

-- 执行建表脚本
source sql/init.sql;
```

### 3. 配置文件
复制 `application.yml.example` 为 `application.yml` 并修改配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/springboot_init
    username: your_username
    password: your_password
  # 暂时没用到可以不配置
  redis:
    host: localhost
    port: 6379
    password: your_redis_password
```

### 4. 启动项目
```bash
# 使用 Maven 启动
mvn spring-boot:run

# 或者使用包装器
./mvnw spring-boot:run
```

### 5. 访问应用
- 应用地址：http://localhost:8080
- API 文档：http://localhost:8080/doc.html
- Swagger UI：http://localhost:8080/swagger-ui.html

## 📚 API 文档

项目集成了 Knife4j，启动后访问 http://localhost:8080/doc.html 查看完整的 API 文档。

主要接口模块：
- **设备管理** (`/device/*`) - 设备 CRUD 操作
- **数据图表** (`/echarts/*`) - 数据可视化接口
- **AI 处理** (`/ai/*`) - AI 图像处理
- **图像转换** (`/image/*`) - 图像格式转换
- **用户管理** (`/user/*`) - 用户相关操作

## 🐳 Docker 部署

项目包含 Dockerfile，支持容器化部署：

```bash
# 构建镜像
docker build -t springboot-init .

# 运行容器
docker run -p 8080:8080 springboot-init
```

## 🔧 开发说明

### Redis 配置
默认情况下 Redis 是禁用的，如需启用请：
1. 移除 `MainApplication.java` 中的 `RedisAutoConfiguration.class` 排除配置
2. 配置 Redis 连接信息

### MQTT 配置
项目支持 MQTT 设备通信，需要配置 MQTT 服务器信息。

### AI 功能配置
- 配置阿里云通义千问 API Key
- 配置 OpenAI API Key（如使用 OpenAI 服务）

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## ⭐ Star History

如果这个项目对你有帮助，请给个 Star ⭐️

