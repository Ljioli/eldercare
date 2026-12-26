# 养老院综合服务系统（基于大模型 API）

> 本科毕业设计项目 —— 模块 0：项目骨架与数据库设计 + 模块 1：登录、权限与三角色框架 + 模块 2：老人档案、入住申请与床位分配

基于大模型 API 的养老院综合服务系统，为管理员、家属、护工三类角色提供老人信息管理、照护服务、健康监测、膳食管理、费用管理等综合服务。

---

## 一、技术栈

| 端 | 技术 |
| --- | --- |
| 前端 | Vue 3 + Vite + Element Plus + Pinia + Axios + ECharts |
| 后端 | Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8 |
| 认证 | JWT + BCrypt（登录、权限、三角色框架） |

**角色**：管理员（ADMIN=0）、家属（FAMILY=1）、护工（CAREGIVER=2）。老人不设登录端。

**已实现**：登录、当前用户、修改密码、个人中心、管理员用户管理、JWT 拦截器、角色校验、数据范围校验工具。
**未实现**：老人/床位/照护等业务模块（模块2及以后）；不包含护工薪资、真实支付、医生端、医疗诊断。

---

## 二、目录结构

```
eldercare/
├── eldercare_backend/                     # 后端
│   ├── pom.xml
│   ├── sql/
│   │   ├── 01_schema.sql                  # 建表脚本（18 张表，幂等可重复执行）
│   │   ├── 02_data.sql                    # 演示数据脚本（幂等可重复执行）
│   │   └── 03_migration.sql               # 增量迁移脚本（旧库升级字段用）
│   ├── .env.example                       # 环境变量示例（数据库密码、JWT 密钥）
│   └── src/main/
│       ├── java/com/eldercare/
│       │   ├── EldercareApplication.java  # 启动类
│       │   ├── controller/                # 控制层（AuthController、UserController、HealthController）
│       │   ├── service/                   # 服务层（Auth、User、DataScope、OperationLog）
│       │   ├── mapper/                    # 数据访问层
│       │   ├── entity/                    # 实体（SysUser、SysOperationLog 等）
│       │   ├── dto/                       # 数据传输对象
│       │   ├── vo/                        # 视图对象
│       │   ├── config/                    # 配置（JwtInterceptor、WebMvcConfig、跨域、MyBatis-Plus、字段填充）
│       │   ├── common/                    # 通用（Result、ResultCode、异常、RequireRole、UserContext、RoleConstants）
│       │   └── util/                      # 工具（JwtUtil）
│       └── resources/
│           └── application.yml            # 配置（数据库、JWT、MyBatis-Plus、端口）
│
└── eldercare_frontend/                    # 前端
    ├── vite.config.js                     # 含 /api 代理到后端（前端固定 5174 端口）
    ├── package.json
    └── src/
        ├── main.js                        # 入口（注册 Element Plus、Pinia、Router）
        ├── App.vue
        ├── api/                           # 接口封装（auth.js、user.js）
        ├── router/index.js                # 路由 + 路由守卫（登录 + 角色校验）
        ├── store/user.js                  # Pinia 用户状态（token、角色）
        ├── utils/request.js               # Axios 封装（Token、统一错误提示）
        ├── layout/index.vue               # 主框架（按角色菜单 + 顶部栏）
        ├── views/
        │   ├── login/index.vue            # 登录页
        │   ├── dashboard/index.vue        # 首页
        │   ├── profile/index.vue          # 个人中心
        │   ├── user/index.vue             # 用户管理（仅管理员）
        │   └── placeholder/index.vue      # 业务入口占位页
        └── assets/styles/index.css        # 学术蓝主题
```

---

## 三、环境要求

| 依赖 | 版本 |
| --- | --- |
| JDK | 17 |
| Maven | 3.8+ |
| Node.js | 18+（建议 20/22） |
| npm | 9+ |
| MySQL | 8.0 |

---

## 四、建库步骤

### 4.1 配置环境变量

后端数据库密码与 JWT 密钥**不再硬编码在配置/代码中**，通过环境变量注入：

| 环境变量 | 说明 | 示例 |
| --- | --- | --- |
| `DB_USERNAME` | 数据库账号（默认 root） | `root` |
| `DB_PASSWORD` | 数据库密码（必填） | `123456` |
| `JWT_SECRET` | JWT 签名密钥（≥32 字节） | 随机字符串 |

参考 `eldercare_backend/.env.example`。Windows 下可用以下方式临时设置：

```bat
set DB_USERNAME=root
set DB_PASSWORD=123456
set JWT_SECRET=please-change-me-to-a-random-secret-at-least-32-bytes-long
```

### 4.2 执行 SQL 脚本

1. 启动 MySQL 服务。

2. 依次执行 SQL 脚本（均为**幂等**，可重复执行、不删数据、不产生重复数据）：

```bash
# 建表（CREATE TABLE IF NOT EXISTS）
mysql -uroot -p123456 < eldercare_backend/sql/01_schema.sql

# 演示数据（INSERT ... ON DUPLICATE KEY UPDATE）
mysql -uroot -p123456 < eldercare_backend/sql/02_data.sql

# （仅旧库升级时）增量迁移：为已存在的老表补充/调整字段
mysql -uroot -p123456 < eldercare_backend/sql/03_migration.sql
```

> - `01_schema.sql`：`CREATE TABLE IF NOT EXISTS`，不会删除已有数据。
> - `02_data.sql`：显式主键 + `ON DUPLICATE KEY UPDATE`，连续执行两次不产生重复数据。
> - `03_migration.sql`：基于 `INFORMATION_SCHEMA` 判断列/索引是否存在后再 ALTER，可安全重复执行。

---

## 五、启动命令

### 后端（默认端口 8081）

```bash
# 先设置环境变量（见 4.1）
cd eldercare_backend
mvn spring-boot:run
# 或打包后运行
# mvn clean package -DskipTests
# java -jar target/eldercare-backend-1.0.0.jar
```

启动成功后访问健康检查接口：

```bash
curl http://localhost:8081/api/health
# 返回：{"code":200,"message":"操作成功","data":{"status":"UP",...}}
```

### 前端（默认端口 5174）

```bash
cd eldercare_frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5174，登录后进入主框架（菜单按角色显示）。

---

## 六、演示账号

> 所有演示账号密码均为：**`123456`**（BCrypt 加密存储）

| 角色 | 账号 | 姓名 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | 系统管理员 | 可访问全部菜单，含用户管理 |
| 家属 | `family01` | 张伟 | 绑定老人：张建国、赵桂兰；仅首页+个人中心 |
| 家属 | `family02` | 李娜 | 绑定老人：王秀英、李德全 |
| 护工 | `caregiver01` | 王芳 | 负责老人：张建国、王秀英；仅首页+个人中心 |
| 护工 | `caregiver02` | 刘洋 | 负责老人：李德全、赵桂兰 |

> 所有人物信息均为虚构，仅用于开发演示。

### 模块1 接口一览

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | 登录 | 公开 |
| GET | `/api/auth/me` | 当前用户信息 | 登录 |
| PUT | `/api/auth/password` | 修改密码（校验原密码） | 登录 |
| PUT | `/api/auth/profile` | 修改姓名/手机号 | 登录 |
| GET | `/api/user/page` | 分页查询家属/护工 | 仅管理员 |
| POST | `/api/user` | 新增家属/护工 | 仅管理员 |
| PUT | `/api/user/{id}` | 编辑用户 | 仅管理员 |
| PUT | `/api/user/{id}/status` | 禁用/启用 | 仅管理员 |
| PUT | `/api/user/{id}/password` | 重置密码 | 仅管理员 |
| GET | `/api/health` | 健康检查 | 公开 |

### 模块2 接口一览

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/admission/apply` | 提交入住申请 | 仅家属 |
| GET | `/api/admission/my` | 我的申请列表 | 仅家属 |
| GET | `/api/admission/page` | 全部申请列表 | 仅管理员 |
| POST | `/api/admission/review/{id}` | 审核（通过/拒绝） | 仅管理员 |
| GET | `/api/elder/page` | 老人档案分页（不含身份证） | 仅管理员 |
| GET | `/api/elder/{id}` | 老人档案详情（含身份证） | 仅管理员 |
| PUT | `/api/elder/{id}` | 编辑老人档案 | 仅管理员 |
| PUT | `/api/elder/{id}/status` | 变更老人状态 | 仅管理员 |
| GET | `/api/room/list` | 房间列表 | 仅管理员 |
| POST | `/api/room` | 新增房间 | 仅管理员 |
| PUT | `/api/room/{id}` | 编辑房间 | 仅管理员 |
| DELETE | `/api/room/{id}` | 删除房间 | 仅管理员 |
| GET | `/api/room/bed/list` | 床位列表 | 仅管理员 |
| POST | `/api/room/bed` | 新增床位 | 仅管理员 |
| DELETE | `/api/room/bed/{id}` | 删除床位 | 仅管理员 |
| POST | `/api/room/bed/assign` | 分配床位 | 仅管理员 |
| POST | `/api/room/bed/change` | 换床 | 仅管理员 |

---

## 七、数据库设计（18 张表）

### 表关系总览

```
sys_user（系统用户，含管理员/家属/护工）
   │
   ├─(1:N) family_elder ───── elder（老人）◄──(1:N) caregiver_assignment ── sys_user(护工)
   │              │                  │
   │              │                  ├─(1:N) care_record、health_record、health_alert
   │              │                  ├─(1:N) admission_application、service_application、bill
   │              └──────────────────┘
   │
   ├─(1:N) leave_application（护工请假，caregiver_user_id → sys_user）
   ├─(1:N) announcement（管理员发布）
   ├─(1:N) ai_chat_record（user_id → sys_user；elder_id 可空 → elder）
   └─(1:N) sys_operation_log

room（房间）──(1:N) bed（床位）──(1:N) elder（入住）
meal_plan（周食谱，全院统一，不绑定老人）
```

### 表清单与关系

| # | 表名 | 说明 | 关联关系 |
| --- | --- | --- | --- |
| 1 | sys_user | 系统用户 | 主表，角色 0-管理员/1-家属/2-护工 |
| 2 | elder | 老人信息 | 独立主表（含 care_level、diet_taboo） |
| 3 | family_elder | 家属-老人绑定 | 多对多关联 sys_user 与 elder |
| 4 | caregiver_assignment | 护工-老人分配 | 多对多关联 sys_user 与 elder |
| 5 | room | 房间 | 独立主表 |
| 6 | bed | 床位 | 外键 room_id → room |
| 7 | admission_application | 入住申请 | elder_id → elder；applicant_id → sys_user |
| 8 | service_application | 服务申请 | elder_id → elder；applicant_id → sys_user（含老人外出/退住） |
| 9 | care_record | 护理记录 | elder_id → elder；caregiver_id → sys_user |
| 10 | health_record | 健康档案 | elder_id → elder |
| 11 | health_alert | 健康预警 | elder_id → elder |
| 12 | meal_plan | 周食谱 | 全院统一，不绑定老人 |
| 13 | announcement | 公告 | publisher_id → sys_user |
| 14 | leave_application | 护工请假 | caregiver_user_id → sys_user |
| 15 | bill | 账单 | elder_id → elder（含费用明细） |
| 16 | payment_record | 支付记录 | bill_id → bill；payer_id → sys_user |
| 17 | ai_chat_record | AI 对话记录 | user_id → sys_user；elder_id 可空 → elder |
| 18 | sys_operation_log | 操作日志 | user_id → sys_user |

### 关键字段说明（本模块复核修订）

- **elder**：`status` 枚举 0-待入住/1-在住/2-外出/3-退住，默认值 0（待入住）；`care_level` 护理等级（1-4 级）；`diet_taboo` 饮食禁忌。
- **leave_application**：护工请假表，字段 `caregiver_user_id`、`leave_type`（1-事假/2-病假/3-年假/4-调休/5-其他）、`start_time`、`end_time`、`reason`、`status`、`reviewer_id`、`review_remark`。老人外出/退住走 `service_application`。
- **meal_plan**：周食谱表，字段 `week_start`、`weekday`、`meal_type`、`menu`、`note`，不绑定单个老人。
- **bill**：费用明细字段 `bed_fee`（床位费）、`care_fee`（护理费）、`meal_fee`（餐饮费）、`other_fee`（其他费）、`total`（总额 = 各项之和）。
- **ai_chat_record**：`elder_id`（可空）、`role`（提问角色）、`data_scope`（本次回答使用的数据范围）、`feedback`（1-满意/2-不满意）。

### 通用设计约定

- 每张表均含 `id`（BIGINT 自增主键）、`create_time`、`update_time`。
- 状态字段统一为 `TINYINT`，取值与含义在字段 `COMMENT` 中注明（枚举式注释）。
- `elder_id`、`user_id`、`status`、时间类字段均建立索引。
- 关联表通过外键约束体现表间关系（`family_elder`、`bed`、`caregiver_assignment`、`admission_application`）。

---

## 八、统一接口约定

后端统一返回结构：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

| code | 含义 |
| --- | --- |
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录/登录过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 系统异常 |

---

## 九、遗留问题 / 后续工作

- [x] 登录、当前用户、修改密码、个人中心、管理员用户管理（模块1 已完成）。
- [x] JWT 拦截器（401）、角色校验（403）、数据范围校验工具（模块1 已完成）。
- [x] 入住申请（提交/审核/建档）、老人档案（列表/详情/编辑/状态流转）、房间床位管理（模块2 已完成）。
- [ ] 老人/照护/费用/公告等业务模块待后续模块实现（管理员菜单已预留占位入口）。
- [ ] 数据范围校验工具已就绪，但尚未接入具体业务接口（业务接口在后续模块实现）。
- [ ] 大模型 API 调用、ECharts 数据看板等业务功能后续实现（**API Key 不写入代码**）。
- [ ] JWT 签名密钥通过环境变量 `JWT_SECRET` 注入，本地需自行设置（见 4.1）。

---

## 十、注意事项

- 数据库账号密码（`root` / `123456`）仅用于本地开发，通过环境变量 `DB_USERNAME` / `DB_PASSWORD` 配置，生产环境请修改。
- JWT 密钥通过环境变量 `JWT_SECRET` 注入，代码与配置文件中**不包含任何真实密钥**。
- 项目中**不包含任何真实 API Key** 与真实个人信息，演示数据均为虚构。
