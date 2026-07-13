# 校园论坛系统（Donut Admin）

基于 Donut Admin 二次开发的校园论坛系统，包含管理后台、Java 后端和 uni-app 用户端。系统覆盖论坛板块、帖子、评论、点赞、收藏、关注、通知和即时聊天等业务，同时保留用户、角色、菜单、租户、字典、定时任务、监控及代码生成等通用后台能力。

## 功能概览

- 校园论坛：首页推荐、论坛板块、帖子发布与审核、评论、点赞、收藏、分享和浏览历史
- 用户关系：个人主页、关注、粉丝、用户资料相关页面
- 消息中心：会话列表、私聊消息、未读状态和 WebSocket 实时通信
- 运营管理：板块管理、帖子管理、公告通知和文件存储
- 系统管理：用户、部门、岗位、角色、菜单、租户、字典和参数配置
- 运维工具：登录/操作日志、在线用户、Redis/服务器监控、定时任务和代码生成

## 技术栈

| 层级 | 主要技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.3、Spring MVC、MyBatis-Plus、Sa-Token、Druid、Redisson |
| 接口文档 | SpringDoc OpenAPI、Knife4j |
| 管理端 | Vue 3、TypeScript、Vite 4、Ant Design Vue 4、Pinia、Vben Admin |
| 用户端 | uni-app、Vue 3、TypeScript、Vite 5、luch-request |
| 数据与存储 | MySQL 8、Redis、MinIO |
| 部署 | Maven、pnpm、Docker Compose、Nginx |

## 项目结构

```text
donut-admin/
├─ donut-admin-api/              # Maven 多模块后端
│  ├─ donut-api/                 # Spring Boot 启动模块与配置
│  ├─ donut-core/                # 通用模型、工具和基础能力
│  ├─ donut-framework/           # Web、安全、数据源等框架配置
│  └─ donut-modules/
│     ├─ donut-auth/             # 登录、验证码和 App 认证
│     ├─ donut-generator/        # 代码生成
│     ├─ donut-monitor/          # 服务、缓存和在线用户监控
│     └─ donut-system/
│        ├─ donut-system-entity/ # 系统与论坛实体
│        ├─ donut-system-remote/ # 模块调用接口
│        └─ donut-system-service/# 系统管理与论坛业务实现
├─ donut-admin-web/              # 后台管理端
├─ college-forum/                # uni-app 校园论坛用户端
├─ db/
│  ├─ schema.sql                 # 表结构
│  └─ data.sql                   # 菜单、用户和论坛示例数据
├─ docker-config/                # MySQL、Redis、MinIO 配置
├─ docker-compose.yml            # 基础设施及应用服务编排
└─ logo.png                      # MinIO 初始化示例文件
```

后端的主要调用关系为：`donut-api` 聚合各业务模块，`donut-system-service` 提供管理端 `/system/**` 与用户端 `/app/**` 接口，通用能力下沉到 `donut-framework` 和 `donut-core`。

## 默认端口

| 服务 | 本地端口 | 说明 |
| --- | ---: | --- |
| 后端 API | `10501` | Spring Boot、Knife4j 和 WebSocket |
| 管理端开发服务 | `10502` | Vite，`/basic-api` 代理到后端 |
| 用户端 H5 | `5174` | uni-app Vite 开发服务 |
| MySQL（Compose） | `3306` | 容器内为 `3306` |
| Redis（Compose） | `6379` | 容器内为 `6379` |
| MinIO API | `9000` | 对象存储接口 |
| MinIO Console | `9001` | 对象存储管理页面 |
| 管理端（Compose） | `80` | Nginx |

## 环境要求

| 工具 | 要求 |
| --- | --- |
| JDK | 17 |
| Maven | 3.8+ |
| Node.js | `>= 16.15.1`；用户端建议使用 Node.js 18+ |
| pnpm | 管理端声明 `pnpm@10.30.3`，最低 `8.1.0` |
| npm | 用户端仓库包含 `package-lock.json`，建议使用 npm |
| MySQL | 8.x |
| Redis | 6+ |
| Docker / Compose | Docker 20+、Compose v2（可选） |

## 本地开发

### 1. 启动基础设施

可以自行安装 MySQL、Redis 和 MinIO，也可以只用 Compose 启动基础设施：

```bash
docker compose up -d mysql redis minio init-bucket
docker compose ps
```

首次创建 MySQL 数据目录时，Compose 会通过 `/docker-entrypoint-initdb.d` 自动执行 `db/schema.sql` 和 `db/data.sql`。如果 `data/mysql` 已存在，MySQL 不会重复执行初始化脚本。

不使用 Docker 时，按以下顺序导入数据库：

```bash
mysql -u <用户名> -p < db/schema.sql
mysql -u <用户名> -p donut < db/data.sql
```

### 2. 配置后端

主配置位于 `donut-admin-api/donut-api/src/main/resources/`：

| 文件 | 用途 |
| --- | --- |
| `application.yml` | 公共配置、端口、当前激活的 profile |
| `application-dev.yml` | 开发环境示例配置 |
| `application-example.yml` | 脱敏后的配置模板 |
| `file-ext.yml` | 允许上传的文件扩展名 |

> 根据application-example.yml文件来生成一份application-local.yml文件，作为本地开发配置文件，application.yml文件会激活dev和local，local会覆盖dev。

至少需要核对以下内容：

- MySQL 地址、端口、数据库名和账号
- Redis 地址、端口、数据库编号和密码
- MinIO endpoint、bucket、访问域名和凭据
- `project.rsaPrivateKey` 与两个前端使用的 RSA 公钥是否配对

### 3. 启动后端

```bash
cd donut-admin-api
mvn clean package -DskipTests
java -jar donut-api/target/donut-api-2.4.0.jar
```

也可以直接运行主类：

```text
donut-admin-api/donut-api/src/main/java/cn/lenmotion/donut/DonutApiApplication.java
```

启动后可访问：

- API：`http://localhost:10501`
- Knife4j：`http://localhost:10501/doc.html`
- Swagger UI：`http://localhost:10501/swagger-ui.html`
- OpenAPI JSON：`http://localhost:10501/v3/api-docs`

### 4. 启动管理端

```bash
cd donut-admin-web
pnpm install
pnpm dev
```

访问 `http://localhost:10502`。开发代理已在 `vite.config.ts` 中将 `/basic-api` 转发到 `http://localhost:10501`。

首次运行前需要在 `.env.development.local` 或对应环境文件中设置：

```dotenv
VITE_GLOB_PUBLIC_KEY=<与后端私钥配对的 RSA 公钥>
VITE_GLOB_TENANT_ID=<租户 ID>
VITE_GLOB_WS_URL=ws://127.0.0.1:10501/ws/chat
```

### 5. 启动用户端

```bash
cd college-forum
npm install
npm run dev:h5
```

H5 默认访问 `http://localhost:5174`。微信小程序开发可执行：

```bash
npm run dev:mp-weixin
```

然后使用微信开发者工具导入生成目录。也可以直接使用 HBuilderX 打开 `college-forum` 运行到目标平台。

用户端的关键环境变量位于 `.env.development` 和 `.env.production`：

```dotenv
VITE_API_BASE_URL=http://127.0.0.1:10501
VITE_LOGIN_RSA_PUBLIC_KEY=<与后端私钥配对的 RSA 公钥>
VITE_CHAT_WS_URL=ws://127.0.0.1:10501/ws/chat
```

## 构建命令

### 后端

```bash
cd donut-admin-api
mvn clean package -DskipTests
```

构建产物：`donut-admin-api/donut-api/target/donut-api-2.4.0.jar`。

### 管理端

```bash
cd donut-admin-web
pnpm build          # 生产构建
pnpm build:docker   # Docker 模式构建
pnpm type:check     # TypeScript 类型检查
pnpm lint           # 工作区代码检查
```

### 用户端

```bash
cd college-forum
npm run build:h5
npm run build:mp-weixin
npm run type-check
```

## Docker Compose 部署

后端镜像通过 `donut-api/target/donut-api-2.4.0.jar` 构建，因此全量启动前必须先完成 Maven 打包：

```bash
cd donut-admin-api
mvn clean package -DskipTests
cd ..
docker compose up -d --build
```

常用运维命令：

```bash
docker compose ps
docker compose logs -f donut-api
docker compose logs -f donut-web
docker compose down
```

## License

[MIT](./LICENSE)

## 演示画面

![](D:\Project\project\donut-admin\images\image-20260713222125241.png)

![image-20260713222450723](D:\Project\project\donut-admin\images\image-20260713222450723.png)

![image-20260713222524885](D:\Project\project\donut-admin\images\image-20260713222524885.png)

![image-20260713222701340](D:\Project\project\donut-admin\images\image-20260713222701340.png)

![image-20260713222713289](D:\Project\project\donut-admin\images\image-20260713222713289.png)

![image-20260713222732061](D:\Project\project\donut-admin\images\image-20260713222732061.png)

![image-20260713222755238](D:\Project\project\donut-admin\images\image-20260713222755238.png)

