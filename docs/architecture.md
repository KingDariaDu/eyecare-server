# eyecare 企业级改造说明（答辩参考）

> 基线：git 提交 aa5aa17（毕设初版 + 若干 P0 修复）。本文件记录 v2.0 重构的**问题 → 方案 → 验证**，可直接用于答辩讲解。

## 一、总体架构

```
┌────────────────────┐        ┌────────────────────┐
│  微信小程序(用户端)  │        │ Vue3 管理后台(管理端) │
│  eyecare-uniapp     │        │ eyecare-admin       │
└─────────┬──────────┘        └─────────┬──────────┘
          │  X-Token(JWT) JSON            │  X-Token(JWT) JSON
          └───────────────┬──────────────┘
                          ▼
              Spring Boot 3.4.3 (port 8888)
      Controller → Service(事务) → Mapper(MyBatis-Plus) → MySQL 8
      横切：AuthInterceptor / @RequireRole / RequestLogAspect / GlobalExceptionHandler
```

### 后端分层

| 层 | 职责 | 关键类 |
|---|---|---|
| controller | 路由、参数绑定、权限注解 | AuthController、AppointmentController… |
| service | 业务规则、状态机、事务、VO 组装 | AppointmentServiceImpl、ResultServiceImpl… |
| mapper | 数据访问 | MyBatis-Plus BaseMapper |
| dto / vo | 入参（校验）/ 出参（脱敏） | RegisterRequest、UserVO… |
| common | 统一响应、错误码、分页 | ApiResponse、ErrorCode、PageQuery、PageResult |
| security | 令牌签发校验、上下文、角色注解 | TokenService、AuthInterceptor、UserContext、@RequireRole |
| config / aop / exception | 基础设施与横切关注点 | MybatisPlusConfig、RequestLogAspect、GlobalExceptionHandler |

## 二、发现的问题与改造

| # | 问题（改造前） | 风险/影响 | 改造方案 |
|---|---|---|---|
| 1 | 接口全部使用 query/form 参数，路径如 /user/login | 非 RESTful、与前后端分离规范不符 | 统一 `/api/v1/**`，JSON body + 语义化方法（GET/POST/PUT/DELETE），旧路径废弃 |
| 2 | 登录直接用 MD5(password+盐) | 弱哈希，易被撞库/彩虹表 | BCrypt（spring-security-crypto），保留旧 MD5 校验一次并自动升级 |
| 3 | token 存内存 Map | 重启失效、无过期、无登出 | JWT HS256（uid/username/role/iat/exp），吊销表支持登出，7 天有效期 |
| 4 | 无角色；/user/list、/exam CRUD 所有登录用户可用 | 越权 | RBAC：`@RequireRole(Role.ADMIN)` + 拦截器校验，普通用户 403 |
| 5 | 接口信任前端传 userId / id | 横向越权（IDOR）：改他人资料、给他人预约录结果 | 身份一律来自令牌 `UserContext`；资源归属在 Service 层校验 |
| 6 | 无参数校验 | 脏数据、SQL 异常 | Bean Validation（@NotBlank/@Size/@Pattern/@DecimalMin…），全局异常统一返回 400 |
| 7 | 返回 entity（含 password/token） | 敏感信息泄露 | VO 隔离（UserVO 等），密码字段不出接口 |
| 8 | 分页未注册拦截器 | Page 不加 LIMIT，全表返回；PageResult 未使用 | MybatisPlusConfig 注册 PaginationInnerInterceptor，pageSize 上限 100，统一 PageResult |
| 9 | code 语义混乱（0/-1/-2/-401） | 前端误判、异常码不统一 | ErrorCode 枚举 0/400/401/403/404/409/500，`ApiResponse` 统一结构 |
| 10 | 无事务、无日志、无异常收敛 | 数据不一致、难排查 | `@Transactional`；RequestLogAspect 记录 method/uri/uid/耗时（>1s WARN）；GlobalExceptionHandler 兜底不泄露堆栈 |
| 11 | 问卷复用 result 且 appointment_id NOT NULL | 问卷实际写不进去 | 独立 survey 表 + 字段（设备时长、戴镜、定期检查、熬夜） |
| 12 | exam id=9 缺失，id=10 是“问卷调查” | 检查项目列表不完整 | 补 id=9 角膜曲率检查；id=10 改名双眼视觉综合评估；问卷独立 |
| 13 | 检测结果 data 为 JSON 字符串，无法查询/统计 | 不能按视力筛选、趋势价值低 | 结构化 left_eye/right_eye decimal(3,1)，data 保留扩展；回填历史 JSON |
| 14 | 列表不能按用户检索 | 管理员无法定位 | 用户/预约/结果/问卷/留言均支持 keyword 过滤（预约/问卷通过用户子查询） |
| 15 | 预约状态语义混乱（2=已取消） | 状态机不完整 | 0待确认 1已确认 2已完成 3已取消，服务层状态机校验 + 冲突返回 409 |

## 三、小程序端修复（全部页面重写）

| 问题 | 修复 |
|---|---|
| 登录后 `wx.switchTab('/pages/eyecare/eyecare')` 目标不是 tabBar 页 → 登录卡死 | 改为 `/eyecare`；tabBar 页跳转用 switchTab |
| 残留 testConnection 硬编码 admin/123456 | 删除 |
| 预约页 picker 重复 mode、无 range-key（显示 [object Object]）、input 用 bindchange 不触发 | 单 mode + `range-key="name"`；统一 bindinput；表单状态集中在 data |
| 让用户手输“用户ID” | 用户 ID 从登录态 / 令牌获取 |
| user.js 无 id 字段导致保存资料失败；性别 range 为字符串字面量 | 资料来自 /auth/me；性别用数组 + genderIndex |
| result.js 拉全部用户结果，隐私泄露 | 改调 /results/my（仅本人） |
| 首页 JS 空实现、死链 /pages/home/home | 首页展示问候、统计、最近预约、四宫格入口 |
| survey.js 硬编码 appointmentId=1 | 独立问卷接口，无需预约 |
| 无 401 处理 / loading / 防重复提交 | app.js 统一 request 封装：X-Token、loading、401 清登录并 reLaunch 登录页、`submitting` 锁 |
| WXML 中调用 `.substring()`（微信模板表达式不支持函数调用） | 在 JS 侧计算 avatar 字段 |

新增：utils/api.js（24 个接口封装）、auth.js、format.js、validate.js；app.wxss 设计变量。

## 四、Web 管理后台（新建）

- **技术栈**：Vue 3.5 `<script setup>` + Vite 6 + Vue Router 4（hash 模式）+ Element Plus 2.14 + axios
- **页面**：登录、数据概览（统计卡 + 状态分布 + 待办 + 最近预约）、预约管理、检测结果、用户管理、留言反馈、问卷记录、检查项目
- **请求层**：`src/api/http.js` 统一注入 X-Token、业务码分流、401 跳登录、已提示错误标记避免重复弹窗
- **权限**：路由守卫校验 token + 角色 ADMIN；非管理员登录提示并拦截
- **部署**：`pnpm build` 输出到 `src/main/resources/static/admin`，Spring Boot 静态托管，`/admin` 重定向至 `/admin/index.html`

## 五、验证证据

| 验证 | 方式 | 结果 |
|---|---|---|
| 后端接口回归 | Node fetch 脚本 `scripts/e2e-api.mjs`，65 项断言 | 65/65 通过 |
| 管理后台 UI | Playwright + Edge headless，21 项断言（登录/错误密码/统计/6 个菜单/新增删除项目/回复留言/确认预约/刷新保持登录） | 21/21 通过，console error 0，page error 0 |
| 小程序编译 | 微信开发者工具 Stable 1.06.2412050，lib 3.18.2 | 编译 0 error，仅 1 条 getSystemInfo 弃用提示 |
| 小程序界面（CUA） | CUA Windows 系统输入（click useSystemInput / paste / pressKey）+ 窗口截图，真实操作 13 步 | 见 README「CUA 实际操作验收清单」：建预约/取消预约/录结果/保存资料/问卷/留言/退出登录/重登 全部通过；页面截图 7 张 docs/screenshots/wx-*.png |
| 单元/集成测试 | `mvnw.cmd test` → `ApiMockMvcTests` 6 个 @SpringBootTest + MockMvc + @Transactional 用例 | 6/6 通过；执行后回滚核验：`ut%` 用户 0 条、appointment 35/36 0 条 |
| 趋势折线图 | Canvas 2d（`#trendCanvas`）无第三方依赖；开发者工具实测（2 条裸眼视力记录） | 图例（左眼 #1E90FF / 右眼 #00B578）、4 条网格线、纵轴 5.3→4.4、横轴 12-16 → 12-17 均正确渲染；截图 docs/screenshots/wx-result.png |
| 一键启动脚本 | `powershell -File scripts\start-dev.ps1 [-Build -WithTests|-Stop]` | `-Stop` 后 8888 不可达；`-Build -WithTests` → BUILD SUCCESS（27.1s）→ 自动重启 PID 99700；再次 `e2e-api.mjs` 65/65 通过 |
| 数据迁移 | db/migrate-v2.sql 在存量库执行 | 成功（role、索引、survey 表、回填 left_eye/right_eye） |

> CUA 验收中的两条事实更正：① tabBar 图标曾整体糊掉——根源是 81px 资源被缩放到实测 19px 显示（4.26 倍非整数缩放），已改为 57px（=19×3）像素对齐资源；② picker 未回显的原因是 CUA 只点了「确定」没有滚动滚轮（change 由滚动触发），同时把 `value` 的 -1 非法默认值改成合法索引属于健壮性修正。`switch` 组件在模拟器里 CUA 点击未生效（真机/人工点选正常），问卷以默认值 0 提交完成链路验证。

## 六、可扩展方向（答辩问答）

1. **缓存与分布式会话**：JWT 吊销表可换 Redis，令牌黑名单 TTL 自动过期。
2. **并发控制**：预约去重目前「查重 + 唯一业务校验」，高并发可加分布式锁（Redis SETNX）或数据库唯一索引（用户+项目+日期+有效状态）。
3. **文件与头像**：接入对象存储（OSS/COS），小程序端上传检查报告。
4. **通知**：管理员确认预约、回复留言后通过订阅消息通知用户。
5. **统计可视化**：接入 ECharts 展示月度预约量、视力趋势。
6. **审计**：操作日志表 + 管理员操作留痕。
7. **测试**：补充 JUnit + MockMvc 单元测试纳入 CI。
8. **安全加固**：接口限流、登录失败锁定、HTTPS、token-secret 环境变量化。
