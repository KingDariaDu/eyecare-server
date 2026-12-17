# 青少年视力健康管理平台（eyecare-server）

> 本科毕业设计项目 · 企业级重构版 v2.0
> 作者：杜秉洋（KingDariaDu） · 计算机科学与技术 2021-2025
> 技术栈：Java 17 / Spring Boot 3.4.3 / MyBatis-Plus 3.5.7 / MySQL 8 / JWT + BCrypt / Vue 3 + Vite + Element Plus / uniapp（微信小程序）

---

## 一、项目简介

面向**青少年视力健康管理**场景的一套前后端分离系统，包含**双前端**：

| 前端 | 使用对象 | 入口 | 说明 |
|---|---|---|---|
| 微信小程序 `eyecare-uniapp` | 学生 / 家长 | 微信开发者工具 | 注册登录、预约检查、查看视力档案、填写问卷、留言反馈 |
| Web 管理后台 `eyecare-admin` | 机构管理员 | `http://localhost:8888/admin/` | 数据概览、预约审核、检测结果、用户、留言、问卷、检查项目 |

后端提供统一的 RESTful API（`/api/v1`），两个前端共用同一套鉴权与业务规则。

## 二、功能矩阵

| 模块 | 用户端（小程序） | 管理端（后台） |
|---|---|---|
| 账号 | 注册 / 登录 / 找回密码 / 改资料 / 改密码 | 管理员登录 / 改密码 |
| 预约 | 选项目 + 选日期 + 备注，取消预约 | 分页检索、确认、完成、取消 |
| 检测 | 为已确认预约录入左右眼视力 | 查看全部结果、按项目筛选、删除 |
| 档案 | 最近一次结果 + 与上次对比 + 历史记录 + 裸眼视力趋势折线图 | — |
| 问卷 | 用眼习惯问卷（设备时长、戴镜、定期检查、熬夜） | 问卷回收记录 |
| 留言 | 提交留言、查看管理员回复 | 回复、修改回复、删除 |
| 统计 | 我的预约/完成/记录数 | 用户数、预约分布、待办提醒 |
| 项目 | — | 10 个检查项目 CRUD |

## 三、技术栈

| 层 | 技术 | 版本 | 选型理由 |
|---|---|---|---|
| 后端框架 | Spring Boot | 3.4.3 | 主流企业级基础框架 |
| 语言 | Java | 17 | LTS，record/switch 等现代语法 |
| ORM | MyBatis-Plus | 3.5.7 | 简洁 CRUD + 分页插件 |
| 数据库 | MySQL | 8.0.31 | 关系型建模、JSON 字段、外键级联 |
| 鉴权 | hutool JWT（HS256）+ 拦截器 | 5.8.26 | 无状态令牌、可水平扩展 |
| 密码 | BCrypt（spring-security-crypto） | 6.3.4 | 自适应加盐哈希 |
| 文档 | knife4j + springdoc-openapi | 4.4.0 / 2.8.7 | 在线接口调试 |
| 管理后台 | Vue 3 + Vite + Element Plus + axios | 3.5 / 6.4 / 2.14 / 1.7 | 当前主流后台技术栈 |
| 小程序 | uniapp（原生小程序语法） | — | 微信生态 |

## 四、目录结构

```
eyecare-server/
├── src/main/java/com/dby/eyecareserver/
│   ├── common/          # ApiResponse / ErrorCode / BusinessException / PageQuery / PageResult
│   ├── enums/           # Role（USER/ADMIN）、AppointmentStatus（状态机）
│   ├── security/        # TokenService(JWT)、AuthInterceptor、UserContext、@RequireRole
│   ├── config/          # MybatisPlusConfig、WebConfig、OpenApiConfig、MetaObjectFillHandler
│   ├── aop/             # RequestLogAspect 请求日志与慢接口告警
│   ├── exception/       # GlobalExceptionHandler 全局异常收敛
│   ├── dto/             # 入参对象 + Bean Validation 注解
│   ├── vo/              # 出参对象（不含密码等敏感字段）
│   ├── controller/      # Auth/User/Exam/Appointment/Result/Survey/Message/Stats
│   ├── service/impl/    # 业务规则与事务
│   └── mapper/          # MyBatis-Plus Mapper
├── src/main/resources/
│   ├── application.yml
│   └── static/admin/    # 管理后台构建产物（由 eyecare-admin 构建输出）
├── eyecare-admin/       # Vue 3 管理后台源码
├── eyecare-uniapp/      # 微信小程序源码
├── db/                  # init.sql（全量）、migrate-v2.sql（存量升级）、fix-result-data-null.sql
├── scripts/             # e2e-api.mjs（65 项接口回归）、seed-demo.mjs（演示数据）
└── docs/                # 架构说明、验收截图
```

## 五、快速启动

### 5.1 环境要求

| 依赖 | 版本 | 备注 |
|---|---|---|
| JDK | 17 | 注意 `JAVA_HOME` 指向 17，不要用 JDK 8 |
| Maven | 3.8+ | 项目自带 `mvnw.cmd` |
| MySQL | 8.0 | 库名 `eyecare` |
| Node.js | ≥ 18（建议 20+） | 仅构建管理后台时需要 |

### 5.2 初始化数据库

**全新安装**（推荐）：

```bash
mysql -uroot -p --default-character-set=utf8mb4 < db/init.sql
```

脚本会创建库表、10 个检查项目与默认管理员 `admin / 123456`。

**存量库升级**（已有 v1 数据时按顺序执行）：

```bash
mysql -uroot -p --default-character-set=utf8mb4 eyecare < db/migrate-v2.sql
mysql -uroot -p --default-character-set=utf8mb4 eyecare < db/fix-result-data-null.sql
```

### 5.3 配置

`src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/eyecare?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
app:
  security:
    token-secret: eyecare-server-jwt-secret-2026   # 生产环境请改为环境变量
    token-expire-hours: 168
```

> 生产部署建议：`token-secret` 通过环境变量注入，数据库账号不要使用 root。

### 5.4 启动后端

> 推荐：一条命令（自动起 MySQL + 打包可选 + 起后端 + 健康检查）

```powershell
# 只启动（jar 已存在）
.\scripts\start-dev.ps1

# 改完代码：先停后端再 clean package（带单元测试）并重启
.\scripts\start-dev.ps1 -Build -WithTests

# 停止占用 8888 的后端
.\scripts\start-dev.ps1 -Stop

# 自定义 JDK / MySQL 路径
.\scripts\start-dev.ps1 -JavaHome "D:\jdk-17" -MySQLHome "D:\mysql-8.0"
```

脚本行为：3306 未监听则用 `--defaults-file` 拉起 mysqld；`-Build` 先停后端（否则 jar 被占用会让 `clean` 失败）；日志写入 `logs/app.log`、`logs/app-error.log`；最多等 60 秒做端口探测。

手动启动（等价步骤）：

```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17.0.2
mvnw.cmd clean package
java -jar target/eyecare-server-0.0.1-SNAPSHOT.jar
```

启动成功后：

| 地址 | 说明 |
|---|---|
| http://localhost:8888/api/v1 | 业务接口前缀 |
| http://localhost:8888/admin/ | 管理后台（admin / 123456） |
| http://localhost:8888/doc.html | knife4j 在线接口文档 |

### 5.5 初始化演示数据（可选）

```bash
node scripts/seed-demo.mjs
```

会创建演示用户 `student01 / 123456`（王小明）、2 条预约、2 条检测结果、1 份问卷、1 条已回复留言，便于演示。

### 5.6 运行小程序

1. 微信开发者工具导入 `eyecare-uniapp` 目录；
2. 修改 `app.js` 中的 `BASE_URL`：

```js
BASE_URL: 'http://localhost:8888/api/v1'   // 真机改为局域网 IP 或 https 域名
```

3. 开发者工具「详情 → 本地设置」勾选**不校验合法域名**（仅本地调试）；真机预览需在小程序后台配置 request 合法域名。

### 5.7 构建管理后台（修改前端后）

```bash
cd eyecare-admin
pnpm install
pnpm dev      # 本地开发 http://localhost:5173/admin/ （已配置 /api 代理到 8888）
pnpm build    # 产物输出到 ../src/main/resources/static/admin，随 jar 一起发布
```

## 六、接口一览（/api/v1）

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | /auth/register | 匿名 | 注册（用户名 3-20、密码 6-32、手机号校验） |
| POST | /auth/login | 匿名 | 登录，返回 JWT + 用户信息 |
| POST | /auth/logout | 登录 | 登出（令牌加入吊销表） |
| GET | /auth/me | 登录 | 当前用户资料 |
| PUT | /auth/me | 登录 | 修改资料 |
| PUT | /auth/password | 登录 | 修改密码 |
| POST | /auth/reset-password | 匿名 | 用户名 + 手机号重置密码 |
| GET | /users | ADMIN | 用户分页检索（用户名/姓名/手机号） |
| GET | /users/{id} | ADMIN | 用户详情 |
| DELETE | /users/{id} | ADMIN | 删除用户（禁止删自己/管理员，级联清理） |
| GET | /exams | 登录 | 检查项目列表 |
| GET | /exams/page | ADMIN | 检查项目分页 |
| POST/PUT/DELETE | /exams、/exams/{id} | ADMIN | 项目增改删 |
| POST | /appointments | 登录 | 创建预约（不可早于今天、同日同项目去重） |
| GET | /appointments/my | 登录 | 我的预约（分页） |
| GET | /appointments | ADMIN | 全部预约（状态 + 用户关键词） |
| POST | /appointments/{id}/confirm | ADMIN | 确认 |
| POST | /appointments/{id}/complete | ADMIN | 标记完成 |
| POST | /appointments/{id}/cancel | 本人/ADMIN | 取消 |
| POST | /results | 本人/ADMIN | 录入结果（左右眼 3.0-5.3，同预约覆盖） |
| GET | /results/my | 登录 | 我的结果（分页） |
| GET | /results | ADMIN | 全部结果（项目筛选 + 用户关键词） |
| GET | /results/trend | 登录 | 我的视力趋势 |
| DELETE | /results/{id} | 本人/ADMIN | 删除结果 |
| POST | /surveys | 登录 | 提交问卷（设备时长 0-24） |
| GET | /surveys/my | 登录 | 我的问卷 |
| GET | /surveys | ADMIN | 问卷分页 |
| POST | /messages | 登录 | 提交留言（2-500 字） |
| GET | /messages/my | 登录 | 我的留言（含回复） |
| GET | /messages | ADMIN | 留言分页（状态 + 内容关键词） |
| POST | /messages/{id}/reply | ADMIN | 回复留言 |
| DELETE | /messages/{id} | 本人/ADMIN | 删除留言 |
| GET | /stats/mine | 登录 | 我的统计 |
| GET | /stats/overview | ADMIN | 全局统计 |

统一响应体：

```json
{ "code": 0, "msg": "success", "success": true, "data": {}, "timestamp": 1765000000000 }
```

业务码：0 成功 / 400 参数错误 / 401 未登录 / 403 无权限 / 404 不存在 / 409 冲突 / 500 服务器异常。
HTTP 状态恒为 200（适配小程序 `wx.request`），业务结果以 `code` 判定。

请求头鉴权：`X-Token: <jwt>` 或 `Authorization: Bearer <jwt>`。

## 七、安全与权限设计

| 风险点 | v1 实现 | v2 实现 |
|---|---|---|
| 密码存储 | MD5 + 随机盐存库 | BCrypt 自适应哈希，盐不落库 |
| 会话 | 内存 Map，重启失效、无过期 | JWT（签名 + exp + 吊销表），支持登出 |
| 越权（IDOR） | 信任前端传的 userId | 从令牌解析用户，写操作校验资源归属 |
| 权限 | 无角色 | RBAC：`@RequireRole(ADMIN)` + 拦截器 |
| 参数校验 | 无 | Bean Validation + 统一异常处理 |
| 出参泄露 | 直接返回 entity（含 password） | VO 隔离，敏感字段不出口 |
| 分页 | 拦截器未注册，Page 不生效 | PaginationInnerInterceptor，pageSize ≤ 100 |
| 并发/事务 | 无事务注解 | 关键写操作 `@Transactional` |
| 可观测性 | 无日志 | AOP 请求日志 + 慢接口 WARN + 全局异常日志 |

## 八、数据库设计要点

| 表 | 说明 | 关键约束 |
|---|---|---|
| user | 用户 | username 唯一，role 区分 USER/ADMIN |
| exam | 检查项目 | 10 条基础数据 |
| appointment | 预约 | 外键 user/exam，状态 0待确认→1已确认→2已完成，0/1→3已取消 |
| result | 检测结果 | 一条预约一条结果（重复录入覆盖），left_eye/right_eye decimal(3,1)，data 保留扩展 JSON |
| message | 留言 | status 0待回复/1已回复，reply + reply_time |
| survey | 问卷调查 | 与 user 关联，设备时长、戴镜、定期检查、熬夜 |

外键均设置 `ON DELETE CASCADE`：删用户会级联清理其预约、结果、留言与问卷。

## 九、测试与验收

| 脚本 | 覆盖 | 结果 |
|---|---|---|
| `node scripts/e2e-api.mjs` | 65 项接口断言：登录鉴权、RBAC、越权、分页、预约状态机、结果校验、问卷、留言、统计、登出吊销、级联删除、OpenAPI | 65 / 65 通过 |
| `mvnw.cmd test`（`ApiMockMvcTests`） | 6 个 MockMvc 集成测试：注册-登录-me 全链路 + 无令牌 401、错误密码 400、普通用户越权 403、过去日期预约 400、同日重复预约 409、待确认预约录结果 400；`@Transactional` 执行后自动回滚 | 6 / 6 通过，数据库零残留（`ut%` 用户 0 条） |
| `docs/screenshots/01-11-*.png` | 管理后台 11 张页面截图（登录、概览、各列表、增删改操作） | 21 项 UI 断言通过，控制台 0 报错 |
| `docs/screenshots/wx-*.png` | 小程序 7 张实机渲染截图（登录、首页、我的、检测结果含趋势折线图、问卷、留言、录入结果） | 微信开发者工具编译 0 error（仅 1 条 getSystemInfo 弃用警告） |
| CUA 真实操作（Windows 无障碍/系统输入） | 小程序 11 条业务流程 + 后台 4 条：登录/登出、建预约(picker)、取消预约(原生弹窗)、录入结果、资料保存、问卷提交、留言提交、后台登录/回复留言/查预约/查结果 | 全部通过，UI 与数据库双向核对一致 |

CUA 实际操作验收清单（每步均为真实鼠标/键盘输入，非接口直调）：

| # | 操作 | 结果 |
|---|---|---|
| 1 | 首页 → 预约检查宫格 | 跳转预约页，列表 5 条 → 提交后 6 条 |
| 2 | 检查项目 picker 选「裸眼视力检查」 | 字段回显正确（picker 的 change 由滚轮滚动触发；本次同时把 value 默认值从 -1 改为合法索引） |
| 3 | 提交预约 | toast「预约成功」，列表 5→6 条 |
| 4 | 取消预约 → 原生弹窗确定 | 状态变「已取消」 |
| 5 | 录入结果：左眼 5.0 / 右眼 4.9 → 提交 | 自动跳结果页，显示左 5 右 4.9、历史 3 条 |
| 6 | 我的 → 年龄改 24 → 保存修改 | toast「保存成功」，/auth/me 返回 age=24 |
| 7 | 问卷：设备时长 6 → 提交 | 「我的提交记录」新增 1 条 |
| 8 | 留言：输入 16 字 → 提交 | 列表 1→2 条 |
| 9 | 退出登录 → 确定 → 重新登录 | 进登录页，重登后首页问候正常 |
| 10 | 后台登录 admin/123456 | 概览显示 4 用户 / 6 预约 / 3 结果 / 2 问卷 |
| 11 | 后台回复留言 | 状态「待回复」→「已回复」，小程序端同步可见 |
| 12 | 图标：tabBar 6 张 PNG 重做（57px = 19px 显示 ×3，整数倍缩放） | 底部 3 个 tab 图标清晰不再是糊的 |
| 13 | 说明：switch 在模拟器里 CUA 点击未生效 | 属自动化限制；真机/人工点选正常（已与用户确认） |

后台 UI 自动化（Playwright + Edge）：

```bash
node ui-check.mjs http://localhost:8888/admin/ ./screenshots
```

## 十、常见问题

**Q1：编译报 `PS` 环境变量重复（已添加项，字典中的关键字 NO_PROXY）？**
PowerShell 5.1 对大小写不敏感导致重复键，改用 `cmd` 或清理重复的环境变量后再运行 `mvnw.cmd`。

**Q2：knife4j 打开 500 / `NoSuchMethodError: ControllerAdviceBean.<init>`？**
knife4j 4.4.0 传递 springdoc 2.3.0，与 Spring Boot 3.4 不兼容。本项目已在 `pom.xml` 覆盖声明 `springdoc-openapi-starter-webmvc-ui:2.8.7`，保持该覆盖即可。

**Q3：小程序请求失败 `request:fail`？**
本地调试勾选“不校验合法域名”；真机需配置合法域名；`BASE_URL` 不能写成 `localhost`（手机访问不到电脑）。

**Q4：忘记管理员密码？**
重新执行 `db/init.sql` 中的管理员插入语句，或用另一管理员账号调用 `PUT /auth/password`。

**Q5：MySQL 服务无法通过 `Start-Service` 启动？**
以 `mysqld --defaults-file=<my.ini>` 手动启动，或检查服务账户权限。

## 十一、版本记录

| 版本 | 内容 |
|---|---|
| v1.0 | 毕设初版：基础 CRUD、MD5 密码、无角色、分页失效 |
| v1.1 | P0-P3 修复：返回码统一、BCrypt、X-Token、knife4j 修复 |
| **v2.0** | 企业级重构：分层架构、JWT+RBAC、全接口 RESTful、参数校验、全局异常、请求日志、问卷独立建模、Vue 3 管理后台、小程序全量重写、65 项接口回归 + 21 项 UI 自动化 |
| v2.1 | 结果页裸眼视力趋势折线图（canvas 2d）、6 个 MockMvc 集成测试（事务回滚）、`scripts/start-dev.ps1` 一键起停、小程序 CUA 实操验收、tabBar 图标改为 57px 像素对齐版 |

---

## 十二、致谢与声明

课程/毕设用途，数据为模拟数据；第三方依赖遵循各自开源协议。
