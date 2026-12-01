# TeamWork · 微承诺契约平台

一个以前后端分离方式开发的微承诺对赌平台。用户可以缴纳虚拟押金创建目标合约、邀请见证人、提交履约凭证，由见证人投票裁决并完成结算；同时提供合约广场、站内通知、资金流水和诚信档案等功能。

> 本项目中的押金和结算均使用平台虚拟币，不涉及真实支付。

## 在线访问

项目已部署，可直接通过浏览器访问：**[http://58.87.69.99:8080/](http://58.87.69.99:8080/)**。无需在本地启动服务即可体验；如需本地开发或部署，请继续按照下文操作。

## 1. 技术栈与运行环境

| 类别 | 要求 |
| --- | --- |
| JDK | **Java 21**，需要正确配置 `JAVA_HOME` |
| 后端 | Spring Boot 3.3.5、MyBatis-Plus 3.5.7、Sa-Token 1.39.0 |
| 构建工具 | Maven 3.10.1（已提供 Maven Wrapper，无需单独安装 Maven） |
| 数据库 | **MySQL 8.0**，默认数据库名 `bet_platform`，字符集 `utf8mb4` |
| 缓存 | **Redis**，默认连接 `localhost:6379` |
| Node.js | **^20.19.0 或 >=22.12.0**，推荐使用 Node.js 22 LTS |
| 前端 | Vue 3、Vite 8、Element Plus、Pinia、Vue Router、Axios |
| 包管理器 | npm（随 Node.js 安装） |

支持 Windows、macOS 和 Linux。Windows 下可以使用 IntelliJ IDEA、PowerShell/CMD 或 Git Bash；文中的 `./mvnw` 命令在 CMD/PowerShell 中请改为 `.\mvnw.cmd`。

默认端口：

| 服务 | 默认端口 |
| --- | ---: |
| 后端 / 单 JAR 应用 | 8080 |
| 前端 Vite 开发服务器 | 5173 |
| MySQL | 3306 |
| Redis | 6379 |

> **Redis 兼容性说明：** 项目将 Sa-Token 固定为 1.39.0，以避免 Windows 常见 Redis 5.0 不支持 `SET KEEPTTL` 而导致注册、登录异常。请不要在未验证兼容性的情况下单独升级该依赖。

## 2. 准备条件

### 2.1 获取代码并检查环境

```bash
git clone <仓库地址>
cd TeamWork

java -version
node -v
npm -v
mysql --version
redis-cli --version
```

首次执行 Maven Wrapper 或 npm 安装时需要联网下载依赖。只运行已经构建好的 JAR 时，服务器只需安装 **JRE/JDK 21**，不需要安装 Node.js 和 Maven。

### 2.2 启动 MySQL 和 Redis

请先按照各自操作系统的安装方式启动 MySQL、Redis，并确认：

- MySQL 可正常登录，且当前账号有创建数据库和数据表的权限；
- Redis 可正常连接；如果设置了密码，后续需要配置 `REDIS_PASSWORD`；
- 上述端口未被其他程序占用，或已在配置中改成实际端口。

可使用以下命令检查 Redis：

```bash
redis-cli ping
# 预期输出：PONG
```

如果 Redis 设置了密码，请使用 `redis-cli -a <密码> ping`。

### 2.3 初始化数据库

在项目根目录执行以下命令（适用于 CMD、Git Bash、Linux/macOS Shell）：

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql
```

也可以使用 Navicat、DataGrip 等工具执行 `sql/schema.sql`。

脚本会自动：

1. 创建 `bet_platform` 数据库；
2. 使用 `utf8mb4` 字符集；
3. 创建用户、合约、见证人、投票、资金流水和通知等数据表。

> 该脚本用于全新初始化，不包含增量迁移。重复执行时，已有数据表可能报“table already exists”，请不要直接把它当作已有数据库的升级脚本。

### 2.4 配置后端环境变量

后端配置文件为 `src/main/resources/application.yml`。本地 MySQL、Redis 均使用默认地址时，通常只需设置 `DB_PASSWORD`。

| 环境变量 | 默认值 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| `DB_HOST` | `localhost` | 否 | MySQL 地址 |
| `DB_PORT` | `3306` | 否 | MySQL 端口 |
| `DB_USERNAME` | `root` | 否 | MySQL 用户名 |
| `DB_PASSWORD` | 无 | **是** | MySQL 密码；空密码也需要显式设置为空字符串 |
| `REDIS_HOST` | `localhost` | 否 | Redis 地址 |
| `REDIS_PORT` | `6379` | 否 | Redis 端口 |
| `REDIS_PASSWORD` | 空 | 否 | Redis 密码，无密码可留空 |
| `INVITE_BASE_URL` | `http://localhost:5173` | 否 | 见证邀请链接及上传图片 URL 使用的外部访问地址 |
| `UPLOAD_DIR` | `uploads` | 否 | 图片上传目录；相对路径以应用启动目录为基准 |
| `SERVER_PORT` | `8080` | 否 | Spring Boot 服务端口 |
| `SETTLE_REMOTE_URL` | `http://localhost:8080` | 否 | 投票达标后调用的结算服务地址 |
| `SETTLE_REMOTE_ENABLED` | `true` | 否 | 是否启用上述结算调用；关闭会影响投票触发的即时结算 |

Git Bash、Linux 或 macOS 示例：

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_USERNAME=root
export DB_PASSWORD='你的MySQL密码'
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=''
```

Windows PowerShell 示例：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
# 非默认配置再按需设置，例如：
$env:DB_HOST="localhost"
$env:REDIS_PASSWORD="你的Redis密码"
```

Windows CMD 示例：

```bat
set DB_PASSWORD=你的MySQL密码
```

环境变量只对当前终端窗口及由它启动的进程有效。使用 IDEA 启动时，也可以在 Run Configuration 的 **Environment variables** 中配置。不要把真实密码提交到 Git。

## 3. 运行方式

根据需求选择下面一种方式：

- **方式 A：** 只开发前端，使用 Mock 数据，不需要 MySQL、Redis 或后端；
- **方式 B：** 前后端分离联调，前端 5173、后端 8080；
- **方式 C：** 将前端打进后端 JAR，通过 8080 单端口运行，适合部署。

### 方式 A：纯前端 Mock 开发

进入前端目录并安装依赖：

```bash
cd frontend
npm ci
```

创建 `frontend/.env.local`，内容如下：

```dotenv
VITE_USE_MOCK=true
VITE_API_TARGET=http://localhost:8080
```

启动开发服务器：

```bash
npm run dev
```

访问 **http://localhost:5173**。此模式由 Vite 中间件接管 `/api/*` 请求，数据只保存在当前 Mock 进程内存中，重启后可能重置。

### 方式 B：前后端分离联调

#### 第一步：启动后端
先完成 [准备条件](#2-准备条件)，确保 MySQL、Redis 已启动且数据库已初始化。

在项目根目录执行：

```bash
# Git Bash / Linux / macOS
./mvnw spring-boot:run
```

```powershell
# Windows CMD / PowerShell
.\mvnw.cmd spring-boot:run
```

也可以在 IntelliJ IDEA 中运行 `src/main/java/com/spring/teamwork/TeamWorkApplication.java` 的 `main` 方法。

后端默认监听 **http://localhost:8080**。可调用公开接口验证：

```bash
curl "http://localhost:8080/api/square/contracts?page=1&size=10"
```

返回 JSON 且 `code` 为 `0`，说明后端及数据库查询已正常工作。

#### 第二步：配置并启动前端

新开一个终端，进入 `frontend` 目录：

```bash
cd frontend
npm ci
```

创建或修改 `frontend/.env.local`：

```dotenv
# 联调真实后端时必须关闭 Mock
VITE_USE_MOCK=false

# Vite 将 /api 请求代理到该地址，路径不会重写
VITE_API_TARGET=http://localhost:8080
```

启动前端：

```bash
npm run dev
```

访问 **http://localhost:5173**。修改 `.env.local` 后需要重启 Vite。

> `INVITE_BASE_URL` 同时用于生成见证邀请链接和上传图片地址。分端口开发时默认值为 `http://localhost:5173`；如果上传图片无法访问，可为 Vite 增加 `/uploads` 到后端的代理，或按实际访问方式调整该变量。调整时也要考虑见证邀请链接会随之变化。

### 方式 C：构建单 JAR 并运行

该方式会把 Vue 构建产物放入 Spring Boot 的 `static` 目录，最终由后端同时提供前端页面和 `/api` 接口。

#### 第一步：构建前端

在项目根目录执行：

```bash
cd frontend
npm ci
npm run build
cd ..
```

构建产物位于 `frontend/dist/`。生产构建不会启用 Mock。

#### 第二步：将前端产物复制到后端

在 **Git Bash / Linux / macOS** 中执行：

```bash
rm -rf src/main/resources/static
mkdir -p src/main/resources/static
cp -r frontend/dist/. src/main/resources/static/
```

Windows 下也可以使用资源管理器：清空 `src/main/resources/static/` 后，将 `frontend/dist/` **目录内的全部内容**复制进去。

#### 第三步：打包后端

```bash
# Git Bash / Linux / macOS
./mvnw clean package -DskipTests
```

```powershell
# Windows CMD / PowerShell
.\mvnw.cmd clean package -DskipTests
```

生成文件：`target/TeamWork-0.0.1-SNAPSHOT.jar`。

#### 第四步：设置生产配置并启动

单 JAR 模式下，前端和后端都通过 8080 访问，因此不能再使用默认的 5173 作为外部访问地址：

```bash
export DB_PASSWORD='你的MySQL密码'
export INVITE_BASE_URL='http://服务器IP或域名:8080'
export SETTLE_REMOTE_URL='http://服务器IP或域名:8080'
# 生产环境建议将上传目录设为持久化的绝对路径，例如：
# export UPLOAD_DIR='/var/lib/teamwork/uploads'

java -jar target/TeamWork-0.0.1-SNAPSHOT.jar
```

如果使用 HTTPS 或反向代理，`INVITE_BASE_URL` 和 `SETTLE_REMOTE_URL` 应填写实际可访问的地址。访问 **http://localhost:8080** 或配置的服务器地址即可使用系统。

上传文件默认保存在应用工作目录下的 `uploads/`，不会打进 JAR。升级 JAR 不会自动备份上传文件，部署时应单独持久化并备份该目录。

### 可选：使用现有 deploy.sh 部署

仓库工作区中的 `deploy.sh` 会自动完成前端构建、复制静态资源、后端打包，并通过 SSH/SCP 上传 JAR 和重启服务器：

```bash
./deploy.sh ubuntu@服务器公网IP
```

使用前必须满足：

- 本机已安装 JDK 21、Node.js、npm、Git Bash、SSH 和 SCP；
- 本机能通过 SSH 登录目标服务器；
- 服务器已安装 Java 21，且 MySQL、Redis 和环境变量均已配置；
- 服务器上已自行准备好 `~/start.sh`，用于停止旧进程并启动 `~/teamwork.jar`；
- 检查脚本中的 `JAVA_HOME` 默认值是否符合本机路径。

**注意：** `~/start.sh` 并未随项目提供。新服务器请先按“方式 C”手动验证 JAR 能正常运行，再准备启动脚本和使用自动部署。该脚本会替换服务器上的 `~/teamwork.jar` 并重启服务，执行前应确认目标服务器无误。

## 4. 常用开发命令

以下 Maven 命令均在项目根目录执行；Windows CMD/PowerShell 将 `./mvnw` 换成 `.\mvnw.cmd`。

```bash
# 编译后端
./mvnw compile

# 执行后端测试
./mvnw test

# 清理并打包，跳过测试
./mvnw clean package -DskipTests
```

测试会启动 Spring 应用上下文，因此同样需要正确配置并启动 MySQL、Redis。

```bash
# 前端命令均需先 cd frontend
npm ci                 # 按 package-lock.json 安装依赖
npm run dev            # 启动 Vite 开发服务器
npm run build          # 生成 frontend/dist/
npm run preview        # 本地预览生产构建，不提供完整 Mock 中间件
```

## 5. 项目结构

```text
TeamWork/
├── src/main/java/com/spring/teamwork/   # Spring Boot 后端源码
│   ├── Controller/                     # REST API
│   ├── Service/                        # 业务逻辑
│   ├── Mapper/                         # MyBatis-Plus 数据访问层
│   ├── model/                          # 实体、DTO、VO 和枚举
│   ├── common/                         # Web、认证和公共配置
│   └── task/                           # 到期、结算、浏览量定时任务
├── src/main/resources/
│   ├── application.yml                 # 后端配置
│   └── mapper/                         # MyBatis XML
├── frontend/                           # Vue 3 + Vite 前端
│   ├── src/api/                        # 请求封装与 API
│   ├── src/mock/                       # 前端 Mock 数据
│   ├── src/views/                      # 页面
│   └── vite.config.js                  # 开发代理与 Mock 配置
├── sql/schema.sql                      # MySQL 初始化脚本
├── doc/                                # 接口和数据库设计文档
├── pom.xml                             # Maven 依赖与 Java 版本
└── mvnw / mvnw.cmd                     # Maven Wrapper
```

## 6. 常见问题

### 启动时提示无法解析 `DB_PASSWORD`

没有设置 MySQL 密码。请在启动后端的同一个终端或 IDEA Run Configuration 中设置 `DB_PASSWORD`。

### 后端提示数据库连接失败或 Access denied

依次检查 MySQL 是否启动、`bet_platform` 是否初始化、账号密码和 host/port 是否正确，以及数据库账号是否有访问权限。

### 注册或登录时报 Redis 错误

检查 Redis 是否启动、地址端口和密码是否正确；Windows Redis 5.0 用户不要升级 `pom.xml` 中已固定的 Sa-Token 1.39.0。

### 前端一直使用 Mock 数据

确认 `frontend/.env.local` 中存在 `VITE_USE_MOCK=false`，然后重启 `npm run dev`。生产构建本身不会启用 Mock。

### 前端提示网络异常或请求 404

确认后端已启动，且 `VITE_API_TARGET` 指向真实后端。后端接口自带 `/api` 前缀，Vite 代理不会重写路径。

### 8080 或 5173 端口被占用

- 后端可通过 `SERVER_PORT` 修改端口，同时更新 `VITE_API_TARGET`、`INVITE_BASE_URL` 和结算地址；
- Vite 会在终端显示实际使用的前端端口，请以启动日志为准。

## 7. 相关文档

- [后端接口文档](doc/微承诺对赌平台-后端接口文档.md)
- [数据库设计文档](doc/微承诺对赌平台-数据库设计文档.md)
- [前端说明](frontend/README.md)
