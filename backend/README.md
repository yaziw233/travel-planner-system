# 旅游行程规划与协作管理系统 · 核心后端

本模块提供 Spring Boot 公共工程、用户登录、旅行项目、景点收藏和每日行程管理，关联成员 C 的 #21 至 #28。后端基础包为 `com.tripplanning`。成员邀请、费用与分享接口由 D 的模块提供。

## 1. 准备数据库

准备 Java 21、Maven 和 MySQL。首次运行建议使用空的开发库。已有数据的库请保留原表，先核对结构，不要重新执行建表脚本。启动应用不会自动建表。

在仓库根目录打开终端，运行 `mysql --default-character-set=utf8mb4 -u <本机用户名> -p`。进入 MySQL 后执行下列命令。也可以在 DBeaver 中选择相同的库，按照顺序打开并执行对应的 SQL 文件。

```sql
CREATE DATABASE IF NOT EXISTS trip_planning CHARACTER SET utf8mb4;
USE trip_planning;
SOURCE backend/db/c-dev-schema.sql
```

上一步创建用户、旅行、景点、收藏、行程活动和操作日志共 6 张表。下一步只选择一行执行。

| 使用场景 | 在 MySQL 客户端执行 | 结果 |
|---|---|---|
| 仅运行当前 C 分支 | `SOURCE backend/db/c-standalone-members.sql` | 补充成员表，共 7 张表 |
| C 和 D 已合并，仓库中已有 D 的脚本 | `SOURCE database/database_D_only.sql` | 增加成员、邀请、费用、分摊和分享表，共 11 张表 |

两种方式都需要 `trip_members`，创建项目时会同步写入创建者的成员记录。D 的脚本固定使用 `trip_planning`。如果之前建过独立测试成员表，`IF NOT EXISTS` 不会更新已有约束和索引。完整联调建议选择新库或先与 D 核对迁移方案。

最后执行景点脚本并核对结果。

```sql
SOURCE backend/db/c-seed-10-cities.sql
SELECT city, COUNT(*) AS poi_count FROM pois GROUP BY city ORDER BY city;
```

空库导入后有 10 个城市，每城 3 条景点。脚本按城市和名称跳过已有记录。地图标记可用北京故宫和北海公园验证，其他 28 条暂无坐标，仍能搜索和关联活动。无需再导入旧的三条样例数据。

## 2. 启动服务

MySQL 账号需要具备目标库的读写权限。在仓库根目录用 PowerShell 7 运行下列命令。账号和密码只在本机设置。

```powershell
$env:TRIP_DB_USER = Read-Host 'MySQL 用户名'
$env:TRIP_DB_PASSWORD = Read-Host 'MySQL 密码' -MaskInput
Set-Location backend
mvn spring-boot:run
```

| 环境变量 | 默认值或用途 |
|---|---|
| `TRIP_DB_URL` | `jdbc:mysql://127.0.0.1:3306/trip_planning` |
| `TRIP_DB_USER` | `trip_app`，也可使用本机已授权的开发账号 |
| `TRIP_DB_PASSWORD` | 本机数据库密码 |
| `TRIP_PORT` | `8080` |
| `TRIP_SESSION_COOKIE_SECURE` | 默认 `false`，HTTPS 环境设置为 `true` |

## 3. 前端联调

- 前端请求以 `/api` 开头。使用 B 分支的 Vite 代理时，目标地址为 `http://127.0.0.1:8080`。登录后连续使用同一前端地址，浏览器通过 `JSESSIONID` 保持登录状态。
- 成功响应为 `{"code":0,"message":"ok","data":...}`。失败时读取 HTTP 状态与 `message`。未登录为 401，无权限为 403，数据不存在为 404，重复、时间或版本冲突为 409。
- A 在创建项目后读取响应中的 `data.tripId`。B 用同一个数字 ID 加载每日行程。项目创建页接入前，可先用 Postman 注册、登录并创建项目，再用同一账号在网页上登录。
- 需要保留项目供前端使用时，到创建项目这一步即可。完整测试集合的末尾会归档、逻辑删除本次创建的项目并退出登录。

## 4. 核心接口

| 请求 | 用途 |
|---|---|
| `POST /api/auth/login` | JSON 字段 `username`、`password`，登录成功后建立会话 |
| `GET /api/auth/me` | 返回当前登录用户可查看的个人资料 |
| `POST /api/auth/logout` | 结束当前会话 |

注册、创建项目和创建活动成功时返回 HTTP 201，其余正常操作返回 200。各接口沿用 `code`、`message`、`data`。`400` 表示请求参数不合法，`401` 表示需要登录，`403` 表示无权操作，`404` 表示资源不存在，`409` 表示业务冲突。

| 模块 | 方法和路径 | 参数与返回 |
|---|---|---|
| 注册 | `POST /api/auth/register` | `username`、`password`、可选 `email`。用户名或邮箱重复返回 409 |
| 个人资料 | `PATCH /api/users/me` | `nickname`、`email`、`phone` 可分别更新。省略或传 `null` 会保留原值，空字符串清除对应资料 |
| 创建项目 | `POST /api/trips` | 提交项目表单。项目和 OWNER 关系一起创建 |
| 项目列表和详情 | `GET /api/trips`、`GET /api/trips/{tripId}` | 列表可传 `keyword` 搜索，`status` 默认 `ACTIVE`，可用 `ARCHIVED` 查已归档项目 |
| 编辑、归档或删除项目 | `PUT /api/trips/{tripId}`、`PATCH /api/trips/{tripId}/archive`、`DELETE /api/trips/{tripId}` | 创建者操作。编辑沿用项目表单。删除将状态改为 `DELETED`，其后该项目不可访问 |
| 景点查询 | `GET /api/pois`、`GET /api/pois/{poiId}` | 可用 `keyword`、`city`、`category` 筛选。`suggestedDuration` 单位为分钟 |
| 景点收藏 | `GET /api/users/me/favorites`、`PUT /api/users/me/favorites/{poiId}`、`DELETE /api/users/me/favorites/{poiId}` | 登录用户管理自己的收藏。重复收藏或重复取消可安全重试 |
| 每日行程 | `GET /api/trips/{tripId}/itinerary` | 可传 `date`，默认查看项目第一天。返回 `tripId`、`activityDate`、`dates`、`items` |
| 创建活动 | `POST /api/trips/{tripId}/items` | 传活动表单，成功返回 `itemId` 和初始版本 `version=0` |
| 更新活动 | `PUT /api/trips/{tripId}/items/{itemId}` | 传活动表单和当前 `version`，成功后版本加一。通过调整时段改变显示顺序 |
| 删除活动 | `DELETE /api/trips/{tripId}/items/{itemId}?version=0` | 将 `0` 换成页面读到的当前版本。由页面执行删除二次确认 |

项目表单包含 `name`、`destination`、`startDate`、`endDate`、`plannedPeople`，可选 `description` 和 `budget`。旅行日期用 `yyyy-MM-dd`，最多 90 天。日期调整导致已有活动超出范围时，返回 409。

活动表单包含 `name`、`activityDate`、`startTime`、`endTime`。`activityType`、`poiId`、`locationName`、`locationAddress`、`notes` 可省略。活动使用目的地当地时间 `HH:mm`，每个项目最多 500 项。关联景点时，活动返回可用的地点、地址及坐标。无坐标的活动仍在列表里。

项目有效成员可查看行程。创建者有编辑权限，普通成员获授权后可编辑。时间重叠返回 409，`message` 包含冲突活动名称和时段。版本不符时同样返回 409，页面可以刷新再提交。

## 5. 权限和测试

- 私有接口通过 `AuthContext.requireUserId()` 取得当前用户 ID。创建项目时由 `TripMemberMapper.insertOwner` 写入 `OWNER`。项目访问与行程编辑权限统一通过 `TripAccessService` 验证。
- 导入 [Postman 测试集合](postman/成员C核心后端.postman_collection.json)。填写测试账号、密码和有效的 `poiId`，默认地址为 `http://localhost:8080`。首次使用从注册开始，已有账号从登录开始。集合会自动保存项目 ID、活动 ID 和版本号。
- 建议用第二个账号检查非成员无法查看、普通成员可查看但不能编辑、授予编辑权限后可以增删活动。项目删除后再次读取应返回 404。
- 本分支的项目和活动变更会写入 `operation_logs`。合并协作模块时保留成员查询与权限方法，并检查日志仍可写入。
