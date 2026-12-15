# 旅途同行——旅游行程规划与协作管理系统

> 旅游行程规划与协作管理系统（Travel Planning System）  
> 软件工程课程项目 · 最终整合版

**GitHub 仓库：** https://github.com/yaziw233/travel-planner-system

---

## 一、项目简介

本项目是一个基于前后端分离架构开发的旅游行程规划与协作管理系统，旨在为个人旅行者及多人旅行团队提供统一的旅行项目管理、景点发现、行程规划、成员协作和旅行费用管理服务。

系统通过 Web 应用提供旅行项目创建、景点搜索、每日行程安排、成员邀请、费用记录、地图展示和行程分享等功能，同时提供管理员后台，实现用户管理、景点管理和系统运行管理。

项目采用 Vue 3 作为前端框架，Spring Boot 作为后端框架，MySQL 作为数据存储系统。

## 二、主要功能

### 1. 用户管理与身份认证

- 用户注册与登录。
- 用户基本信息管理。
- 基于 Session 的身份认证。
- 普通用户与管理员角色区分。
- 不同角色对应不同的系统操作权限。

### 2. 旅行项目管理

- 创建旅行项目。
- 修改旅行项目基本信息。
- 查看和管理已有旅行。
- 旅行项目归档。
- 旅行封面选择。
- 旅行日期和人数等信息管理。
- 旅行日期重叠提醒，并允许用户确认后继续创建。
- 单个旅行项目最长 90 天的限制。

### 3. 景点发现与收藏

- 景点列表展示。
- 按城市、分类等条件搜索景点。
- 查看景点详情。
- 收藏和取消收藏景点。
- 管理员景点维护。

### 4. 每日行程规划

- 按旅行日期安排活动。
- 新增、修改和删除行程活动。
- 关联景点与旅行项目。
- 检测活动时间冲突。
- 活动日期范围校验。
- 修改活动时重新执行时间冲突检测。

### 5. 多人协作管理

- 生成旅行邀请链接。
- 邀请其他用户加入旅行。
- 管理旅行成员。
- 设置成员角色及行程编辑权限。
- 移除旅行成员。
- 管理邀请链接状态。

### 6. 旅行费用管理

- 添加旅行费用记录。
- 管理费用分类。
- 记录付款人与费用记录人。
- 设置参与费用分摊的成员。
- 查看费用统计及分摊情况。

### 7. 行程地图与分享

- 地图展示旅行相关地点。
- 生成旅行分享链接。
- 分享链接有效期及状态管理。
- 访客只读查看分享内容。
- 支持行程打印。

### 8. 管理员后台

- 用户管理。
- 景点管理。
- 旅行创建权限管理。
- 操作日志查询。
- 管理员权限控制。

## 三、系统技术架构

本系统采用前后端分离架构，主要由前端展示层、后端业务层和数据库存储层组成。

### 1. 前端技术

| 技术 | 用途 |
| --- | --- |
| Vue 3 | 前端页面及组件开发 |
| TypeScript | 类型检查与业务开发 |
| Vite | 前端开发和构建工具 |
| Element Plus | UI 组件库 |
| Axios | HTTP 请求及接口通信 |
| Vue Router | 前端路由管理 |

### 2. 后端技术

| 技术 | 用途 |
| --- | --- |
| Java | 后端开发语言 |
| Spring Boot 3.5.16 | 后端应用框架 |
| MyBatis | 数据持久层框架 |
| Maven | 项目构建与依赖管理 |
| Session Cookie | 用户登录状态管理 |

### 3. 数据库技术

| 技术 | 用途 |
| --- | --- |
| MySQL 8.0 | 关系型数据库 |
| InnoDB | 数据存储引擎 |
| SQL | 数据库结构定义和数据操作 |

### 4. 系统通信方式

前端通过 Axios 向后端 REST API 发送 HTTP 请求。

后端负责处理身份认证、业务逻辑、权限检查和数据库操作，并通过统一 API 响应结构返回数据。

开发环境中，Vite 将 `/api` 请求代理到 Spring Boot 后端的 `127.0.0.1:8080`。

## 四、项目目录结构

```text
travel-planner-system/
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           └── application.yml
│   ├── db/
│   │   ├── 01-schema.sql
│   │   └── 02-data.sql
│   ├── postman/
│   ├── pom.xml
│   └── README.md
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── package-lock.json
├── .gitignore
└── README.md
```

目录说明：

- `backend/`：后端业务代码、配置、数据库初始化脚本及 Postman 接口集合。
- `frontend/`：前端页面、组件、接口和静态资源。
- `backend/db/01-schema.sql`：数据库结构初始化脚本。
- `backend/db/02-data.sql`：景点基础数据初始化脚本。
- `backend/src/main/resources/application.yml`：后端应用配置文件。

## 五、运行环境要求

运行项目之前，请确保电脑已安装以下软件：

| 软件 | 版本或要求 |
| --- | --- |
| Windows | Windows 10/11（本文命令以 PowerShell 为例） |
| JDK | 17 或以上；如 `backend/pom.xml` 有更具体要求，以项目配置为准 |
| Maven | 已安装并配置环境变量 |
| Node.js | 22.x（建议） |
| npm | 10.x（建议） |
| MySQL Server | 8.0 或以上 |
| Git | 已安装并配置环境变量 |

## 六、获取项目

打开 PowerShell，执行：

```powershell
git clone https://github.com/yaziw233/travel-planner-system.git
cd travel-planner-system
```

## 七、数据库初始化

每位组员都需要在自己的电脑上初始化本地数据库，不需要连接其他成员的本地数据库。

### 1. 创建数据库和数据表

启动本机 MySQL 8.0，使用具有建库和建表权限的账号连接数据库。

使用 DBeaver 或 MySQL Workbench 时，打开并执行：

```text
backend/db/01-schema.sql
```

该文件用于创建 `trip_planning` 数据库及项目所需的数据表。

也可以使用 MySQL 命令行执行。先登录 MySQL：

```powershell
mysql -u root -p
```

登录后，将下面路径替换为自己电脑上的实际项目路径：

```sql
SOURCE D:/你的项目实际路径/travel-planner-system/backend/db/01-schema.sql;
```

### 2. 导入景点基础数据

在 DBeaver 或 MySQL Workbench 中打开并执行：

```text
backend/db/02-data.sql
```

也可以在 MySQL 命令行中执行：

```sql
SOURCE D:/你的项目实际路径/travel-planner-system/backend/db/02-data.sql;
```

该文件用于导入系统预设的景点数据。

### 3. 创建后端数据库账号

建议为应用创建独立的 MySQL 账号，不直接使用 `root` 账号运行后端。

在 MySQL 中执行以下 SQL，并将密码替换为自己设置的本地数据库密码：

```sql
CREATE USER IF NOT EXISTS 'trip_app'@'127.0.0.1'
IDENTIFIED BY '请替换为自己的本地数据库密码';

GRANT SELECT, INSERT, UPDATE, DELETE
ON trip_planning.*
TO 'trip_app'@'127.0.0.1';

FLUSH PRIVILEGES;
```

如果本机已经存在 `trip_app` 账号，请确认该账号的密码与后续环境变量中设置的密码一致，并具有 `trip_planning` 数据库的访问权限。

## 八、后端启动

### 1. 配置数据库连接

后端数据库配置文件位于：

```text
backend/src/main/resources/application.yml
```

项目通过环境变量配置数据库连接：

| 环境变量 | 说明 | 默认值或要求 |
| --- | --- | --- |
| `TRIP_DB_URL` | 数据库连接地址 | 默认 `jdbc:mysql://127.0.0.1:3306/trip_planning` |
| `TRIP_DB_USER` | 数据库用户名 | 默认 `trip_app` |
| `TRIP_DB_PASSWORD` | 数据库密码 | 无默认值，必须设置为本机 `trip_app` 账号的密码 |
| `TRIP_PORT` | 后端服务端口 | 默认 `8080` |

### 2. 设置环境变量并启动后端

在 PowerShell 中进入项目根目录，然后执行以下命令。请将密码替换为自己创建 `trip_app` 账号时设置的密码：

```powershell
$env:TRIP_DB_URL = "jdbc:mysql://127.0.0.1:3306/trip_planning"
$env:TRIP_DB_USER = "trip_app"
$env:TRIP_DB_PASSWORD = "替换为自己的本地数据库密码"

cd backend
mvn spring-boot:run
```

如需修改后端端口，请在执行 `mvn spring-boot:run` 前，在同一个 PowerShell 窗口中设置，例如：

```powershell
$env:TRIP_PORT = "8081"
```

后端默认运行地址：

```text
http://127.0.0.1:8080
```

**注意：**

- 数据库用户名和密码使用每位组员自己的本地配置。
- 环境变量只对当前 PowerShell 窗口有效。
- 关闭窗口后重新启动后端，需要重新设置环境变量。
- 设置环境变量和执行 `mvn spring-boot:run` 应在同一个 PowerShell 窗口中完成。
- 不要将个人数据库密码或真实凭据提交到 GitHub。

## 九、前端启动

另外打开一个 PowerShell 窗口，在项目根目录下执行：

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

前端开发服务器默认访问地址：

```text
http://localhost:5173
```

具体地址以终端输出为准。打开浏览器访问该地址即可使用系统。

前端通过 Vite 代理将 `/api` 请求转发至本地 Spring Boot 服务。前端和后端需要同时运行，系统才能正常使用完整功能。

### 前端生产构建

需要检查前端代码和生产构建结果时，在 `frontend` 目录下执行：

```powershell
npm.cmd run build
```

该命令会执行 TypeScript 类型检查和前端生产构建。

## 十、用户账号和管理员权限初始化

项目用户信息保存在各自本地的 MySQL 数据库中。数据库中的普通用户角色默认为 `USER`。

- 克隆 GitHub 项目不会自动获得其他成员注册的用户账号。
- 每位组员需要通过系统注册页面创建自己的账号。
- 各成员的本地数据库相互独立，用户数据不会自动同步。
- 项目不提供固定的公开管理员账号和默认密码。

如需在本地测试管理员功能，可以先通过系统注册普通账号，再使用具有相应权限的 MySQL 管理账号，将自己注册的用户提升为管理员。

### 1. 将指定用户设置为管理员

在本地 `trip_planning` 数据库中执行以下 SQL，将用户名替换为自己注册的用户名：

```sql
USE trip_planning;

UPDATE users
SET
    system_role = 'ADMIN',
    updated_at = CURRENT_TIMESTAMP
WHERE username = '替换为自己的用户名'
  AND status = 'ACTIVE'
  AND system_role = 'USER';
```

### 2. 检查管理员角色

```sql
SELECT
    user_id,
    username,
    status,
    system_role
FROM users
ORDER BY user_id;
```

确认对应用户的 `system_role` 为 `ADMIN` 后，重新登录系统即可使用管理员权限。

**注意：**

- 管理员角色保存在本地 MySQL 数据库中。
- 管理员权限只对执行上述 SQL 的本地数据库生效。
- 不要假定其他成员的用户 ID 与自己的相同。
- 不要将个人密码或真实数据库凭据提交到 GitHub。

## 十一、团队协作说明

项目采用 GitHub 进行代码版本管理。

- 仓库地址：https://github.com/yaziw233/travel-planner-system
- 当前主分支：`main`

组员可以通过以下命令获取项目：

```powershell
git clone https://github.com/yaziw233/travel-planner-system.git
```

建议团队成员在开发新功能时使用独立分支，功能完成后通过 Pull Request 合并到 `main`。

Public 仓库允许任何人查看和克隆，但直接向主仓库推送代码仍需要仓库写入权限。没有写入权限的成员可以通过 Fork 和 Pull Request 参与协作。

## 十二、常见问题

### 问题一：后端无法连接数据库

请检查：

- MySQL 服务是否已经启动。
- 是否已经按顺序执行数据库初始化脚本。
- 数据库名称是否为 `trip_planning`。
- `TRIP_DB_URL`、`TRIP_DB_USER` 和 `TRIP_DB_PASSWORD` 是否配置正确。
- 数据库账号是否具有 `trip_planning` 数据库的访问权限。
- 是否在启动后端的同一个 PowerShell 窗口中设置了环境变量。

### 问题二：前端依赖安装失败

确认 Node.js 和 npm 已正确安装，然后在 `frontend` 目录下重新执行：

```powershell
npm.cmd ci
```

### 问题三：管理员页面无法访问

请检查：

- 当前是否已经登录。
- 当前账号的 `system_role` 是否为 `ADMIN`。
- 账号状态是否为 `ACTIVE`。
- 是否已经在当前本地数据库中完成管理员角色初始化。

### 问题四：前端可以打开，但无法正常获取数据

请检查：

- 后端服务是否正常运行。
- 后端是否成功连接本地 MySQL 数据库。
- 前端 Vite 代理配置是否正确。
- 浏览器访问时，前后端服务是否都保持运行。

## 十三、注意事项

1. 请确保 MySQL 服务已经启动。
2. 请确保数据库名称、数据库用户名和密码配置正确。
3. 请先完成数据库初始化，再启动后端，最后启动前端。
4. 请勿将个人数据库密码、API 密钥或其他敏感配置提交到公开仓库。
5. 各成员应使用独立的本地数据库，不要直接覆盖其他成员的本地数据。
6. 数据库结构发生变更时，应及时同步更新数据库初始化脚本。
7. 本项目为软件工程课程项目，主要用于学习、开发和课程演示，不建议未经安全审查直接用于生产环境。

---

**项目名称：** 旅途同行——旅游行程规划与协作管理系统  
**项目类型：** 软件工程课程项目  
**项目版本：** 最终整合版  
**代码仓库：** https://github.com/yaziw233/travel-planner-system
