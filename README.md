# 衣礼华夏 · 汉服文化展示与商城管理系统

衣礼华夏是一个前后端分离的汉服文化与商城管理系统。前台提供汉服商品、历史、名人、制作工艺、活动、资讯、论坛和留言展示，后台提供用户、商品、目录、活动、工艺、资讯、论坛、留言、订单等管理能力。

![首页](docs/screenshots/01-home.png)

## 功能模块

```mermaid
mindmap
  root((衣礼华夏))
    前台门户
      首页轮播
      汉服商品
      历史文化
      名人录
      制作工艺
      活动资讯
      论坛留言
    用户中心
      登录注册
      个人资料
      收藏
      购物车
      订单
      地址
    后台管理
      看板统计
      用户管理
      汉服管理
      目录管理
      内容管理
      订单管理
```

## 系统架构

```mermaid
flowchart LR
  Browser[浏览器 / Vue 2 + Element UI] --> Proxy[Vue DevServer / Nginx 代理]
  Proxy --> API[Spring Boot REST API]
  API --> Auth[Sa-Token 权限控制]
  API --> MyBatis[MyBatis-Plus]
  MyBatis --> MySQL[(MySQL hanfu)]
  API --> Uploads[本地上传目录]
```

## 技术栈

- 前端：Vue 2、Vue Router、Vuex、Element UI、Axios、ECharts、Sass
- 后端：Spring Boot 3.2、Java 17、MyBatis-Plus、Sa-Token、MySQL
- 工程：Maven、Vue CLI、Node.js、Remotion 演示视频

## 截图与演示

| 前台 | 后台 |
| --- | --- |
| ![汉服列表](docs/screenshots/02-products.png) | ![后台看板](docs/screenshots/08-admin-dashboard.png) |
| ![历史文化](docs/screenshots/03-history.png) | ![汉服管理](docs/screenshots/09-admin-products.png) |
| ![论坛](docs/screenshots/06-forum.png) | ![登录](docs/screenshots/07-login-success.png) |

演示视频：[`docs/video/hanfu-demo.mp4`](docs/video/hanfu-demo.mp4)

## 快速开始

### 环境要求

- JDK 17
- Maven 3.8+
- Node.js 16+ / npm
- MySQL 8+

### 初始化数据库

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS hanfu DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"
mysql -u root -p hanfu < hanfu.sql
```

### 配置环境变量

复制 `.env.example` 并按本机数据库调整。后端默认读取：

```bash
export SERVER_PORT=8085
export MYSQL_URL="jdbc:mysql://localhost:3306/hanfu?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"
export MYSQL_USERNAME=root
export MYSQL_PASSWORD=change-me
```

前端开发默认通过 `http://127.0.0.1:8084/api` 代理到后端 `8085`。

### 启动后端

```bash
cd server
JAVA_HOME=/path/to/jdk17 mvn spring-boot:run
```

也可以先打包再运行：

```bash
cd server
JAVA_HOME=/path/to/jdk17 mvn -DskipTests package
java -jar target/hanfu-server-1.0-SNAPSHOT.jar
```

### 启动前端

```bash
cd webapp
npm install
npm run serve
```

访问 `http://127.0.0.1:8084`。

## 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 普通用户 | `test1` | `123456` |
| 普通用户 | `user222` | `admin123` |

这些账号仅用于本地演示。公开部署前请删除或修改示例账号，并将密码存储改为安全哈希。

## 验证命令

```bash
node scripts/smoke-test.mjs
cd server && JAVA_HOME=/path/to/jdk17 mvn test
cd webapp && npm run build
```

本次发布验证通过：接口 smoke、后端 Maven test、前端生产构建。前端构建仍会提示 Dart Sass legacy API、Browserslist 数据较旧和部分静态资源体积较大，属于依赖升级和性能优化事项。

## 目录结构

```text
han_clothing/
  server/              Spring Boot 后端
  webapp/              Vue 前端
  docs/screenshots/    发布截图
  docs/video/          演示视频
  scripts/             自动化 smoke 测试
  hanfu.sql            演示数据库数据
```

## 相关项目

- [毕业论文画图助手](https://gitee.com/chenmin_1_2857135639/bishelunwen)：适合补充毕业设计中的架构图、流程图、ER 图和业务图。

## License

MIT
