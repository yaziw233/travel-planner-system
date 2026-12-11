# 成员 B 前端开发与联调说明

本次交付在 A 搭建的 Vue 3 项目中完成了六项前端业务功能，开发分支为 `B-Vue`。页面已按 C 的 Spring Boot 接口实现，前端构建、类型检查和模拟接口测试已通过。真实 MySQL 数据持久化、多账号权限和前后端完整流程需在联调环境验收。

## 功能与入口

| 功能 | 页面入口 | 可验证的操作 |
| --- | --- | --- |
| 账号 | `/register`、`/login`、`/app/profile` | 注册后登录，点击右上角头像查看或修改昵称、邮箱、电话，退出登录 |
| 景点搜索与筛选 | `/app/pois` | 输入景点名称，可叠加城市和类别筛选，重置后恢复列表 |
| 景点详情与收藏 | 点击景点名称进入详情；收藏列表在 `/app/favorites` | 查看地址和建议游览时长，收藏、取消收藏，刷新后核对结果 |
| 每日行程 | `/app/itinerary` | 选择账号中的旅行，切换日期，查看按时间排序的活动、地点及备注 |
| 活动管理 | 进入某天的时间轴 | 添加、修改、跨日调整及确认删除活动；可关联景点，时间重叠时保留输入并显示冲突原因 |
| 每日地点分布 | `/app/itinerary?view=map` | 选择旅行和日期，点击停靠点定位，点击「查看全程」恢复全览。虚线表示游览顺序；无坐标的活动保留在清单中 |

## 本地启动

1. C、D 准备 MySQL 开发库并启动 C 的后端。使用 C 压缩包独立联调时，可按包内 README 在**空开发库**导入 `db/c-dev-schema.sql` 和 `db/c-dev-pois.sql`。后端默认监听 `127.0.0.1:8080`。
2. 安装满足项目要求的 Node.js（22.x 从 22.18.0 起，或 24.12.0 及以上）。从仓库根目录运行以下命令。

   ```powershell
   cd frontend
   npm ci
   npm run dev
   ```

3. 打开 Vite 输出的本地地址，默认是 `http://localhost:5173`。前端请求同源的 `/api`，Vite 将其转发至后端。登录态由后端的 `JSESSIONID` Cookie 维持。地图底图需要联网访问 OpenStreetMap。

## 接口对照

以下路径均以 `/api` 为前缀。实现分别在 [账号接口](src/api/account.ts)、[景点接口](src/api/pois.ts) 和 [行程接口](src/api/itinerary.ts)。

| 业务 | 请求及要点 |
| --- | --- |
| 账号 | `POST /auth/register`、`POST /auth/login`、`GET /auth/me`、`PATCH /users/me`、`POST /auth/logout` |
| 景点 | `GET /pois` 接受 `keyword`、`city`、`category`；`GET /pois/{poiId}` 读取详情 |
| 收藏 | `GET /users/me/favorites` 读取列表；对 `/users/me/favorites/{poiId}` 使用 `PUT` 收藏、`DELETE` 取消 |
| 旅行与日期 | `GET /trips` 和 `GET /trips/{tripId}` 读取账号中的项目；`GET /trips/{tripId}/itinerary?date=YYYY-MM-DD` 获取某日活动，省略日期时返回第一天 |
| 活动与地图 | 在 `/trips/{tripId}/items` 使用 `POST` 新增；在 `/items/{itemId}`（同一旅行下）使用 `PUT` 更新、`DELETE` 删除。更新在请求体传当前 `version`，删除在查询参数传当前 `version`。地图直接使用每日活动返回的经纬度 |

## 团队联调

- **A 与 B**对接旅行入口。A 当前创建页使用浏览器本地 UUID，C 的接口需要后端数字 `tripId`。第一轮请使用 C 的接口或 Postman 创建旅行，再从「每日行程 → 账号中的旅行」进入。前端新建旅行到地图的整条流程，待 A 接通项目创建接口后验收。
- **B 与 C**核对页面请求、返回字段和异常处理。可先用样例中的「北海公园」测试搜索、收藏，再把它关联到旅行活动，验证地图标记与切日更新。
- **B 与 D**核对成员和权限。用创建者和只读成员分别尝试修改活动，确认后端拒绝未授权操作。按完整分工，成员管理、费用和分享的后端与数据库由 D 负责，对应前端页面由 B 与 D 后续对接，本次六项交付不包含这些页面。

建议至少完成一次「登录 → 收藏景点 → 添加活动 → 切到地图 → 刷新核对 → 修改并删除」的验收，再覆盖时间重叠、多人同时修改同一版本、只读成员写入三种情况。前端检查可在 `frontend` 下运行 `npm run build` 和 `npm run test:unit -- --run`。

## 项目目录说明

Vue 应用位于 `frontend/`。下表路径均相对于 `frontend/`，点击目录可查看对应源码。

| 位置 | 内容与用途 |
| --- | --- |
| [index.html](index.html)、[src/main.ts](src/main.ts)、[src/App.vue](src/App.vue) | 页面入口。浏览器载入 HTML 后，`main.ts` 初始化 Vue、Pinia 和路由，`App.vue` 渲染当前页面。 |
| [src/router/](src/router/)、[src/layouts/](src/layouts/)、[src/components/](src/components/) | `router/index.ts` 定义页面地址和嵌套路由；`MainLayout.vue` 组织工作台布局，`AppHeader.vue`、`AppSidebar.vue` 和 `BrandLogo.vue` 提供顶栏、侧栏与标识。 |
| [src/views/](src/views/) | 该目录顶层包括游客首页、目的地详情和工作台。旅行项目的列表、创建和详情分别在 `TripsView.vue`、`TripCreateView.vue` 和 `TripDetailView.vue`。 |
| [src/views/account/](src/views/account/) | `AuthView.vue` 共用注册与登录表单，`ProfileView.vue` 展示并编辑个人信息，`DestinationCover.vue` 管理封面轮播。 |
| [src/views/pois/](src/views/pois/) | `PoiView.vue` 根据路由展示景点搜索、详情或收藏列表；`pois.css` 定义这些页面的样式。 |
| [src/views/itinerary/](src/views/itinerary/) | `ItineraryView.vue` 管理旅行选择、日期切换和时间轴；`ActivityEditor.vue` 负责活动表单；`DayMap.vue` 绘制地点与游览顺序；`MapGuide.vue` 展示地图入口的读图说明。 |
| [src/api/](src/api/)、[src/utils/](src/utils/)、[src/stores/](src/stores/) | 三个 API 文件分别封装账号、景点和行程请求，共用 `utils/request.ts` 的 Axios 配置。`stores/account.ts` 保存当前用户资料；`utils/tripStorage.ts` 读写浏览器本地旅行记录。 |
| [src/assets/](src/assets/)、[public/](public/) | `main.css` 为全局样式；`account/` 存放目的地照片；`discover-terraces.jpg` 和 `favorites-lake.jpg` 分别用于景点发现和收藏页。`public/favicon.ico` 为浏览器标签页图标。 |
| [src/__tests__/](src/__tests__/) | Vitest 测试按应用入口、账号、景点、每日行程和活动操作划分。活动测试还覆盖地图标记与未定位地点的展示。 |
| [package.json](package.json)、[vite.config.ts](vite.config.ts)、[vitest.config.ts](vitest.config.ts) | `package.json` 定义依赖和运行命令，`package-lock.json` 固定依赖版本。Vite 配置开发服务器及 `/api` 代理，Vitest 配置测试环境，`tsconfig*.json` 配置类型检查。 |
