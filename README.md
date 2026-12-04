# 知识库协作平台

> 四川农业大学 IOT 工作室后端招新项目

基于 Spring Boot 3 + MyBatis-Plus 构建的轻量级知识库协作平台后端，提供用户认证、文章发布、分类标签管理、评论互动等能力。

## 技术栈

| 类别 | 技术 |
| --- | --- |
| 语言 / 运行时 | JDK 21（启用虚拟线程） |
| 框架 | Spring Boot 3.2.5 |
| ORM | MyBatis-Plus 3.5.7 |
| 数据库 | MySQL 8.0 |
| 认证 | JWT（jjwt 0.11.5）+ BCrypt 密码加密 |
| 接口文档 | springdoc-openapi 2.5.0（Swagger UI / OpenAPI 3） |
| 参数校验 | Jakarta Validation |
| 其他 | Lombok |

## 功能特性

- **用户认证**：注册（用户名唯一，BCrypt 加密）、登录（签发 JWT，默认 7 天有效）、查询当前登录用户
- **文章**：创建（标签不存在时自动创建）、分页列表（支持按分类 / 标签筛选，按创建时间倒序）、详情（含作者、分类、标签、评论）、更新（仅作者本人）、删除（仅作者本人，逻辑删除并级联物理删除评论）
- **分类**：创建（名称唯一）、列表（含各分类文章数）、删除（仅创建者，分类下存在文章时拒绝删除）
- **标签**：列表（含每个标签的使用次数）
- **评论**：创建（自动维护文章冗余评论数）、删除（评论作者或文章作者可删除）
- **系统**：健康检查 `/health`、系统信息 `/api/v1/info`

## 项目结构

```
├── database/                  # 数据库脚本
│   ├── schema.sql             # 建库建表脚本
│   └── er.puml                # ER 图（PlantUML）
├── docs/
│   └── openapi.json           # OpenAPI 3.0 文档（可导入 Apifox）
├── src/main/java/com/sicau/iot/knowledgebase/
│   ├── common/                # ApiResponse、PageResult、ErrorCode、UserContext
│   ├── config/                # MyBatis-Plus 配置、拦截器注册、字段自动填充
│   ├── controller/            # REST 接口层
│   ├── dto/                   # request / response 对象
│   ├── entity/                # 数据库实体
│   ├── exception/             # 业务异常与全局异常处理
│   ├── interceptor/           # JWT 登录拦截器
│   ├── mapper/                # MyBatis-Plus Mapper
│   ├── service/               # 业务逻辑层
│   └── util/                  # JWT、BCrypt 工具类
└── src/main/resources/
    ├── mapper/                # MyBatis XML（联表查询）
    └── application*.yml       # 配置文件
```

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.8+
- MySQL 8.0+

### 1. 初始化数据库

```bash
mysql -u root -p < database/schema.sql
```

脚本会创建 `knowledge_base` 库及 `users`、`categories`、`articles`、`tags`、`article_tags`、`comments` 六张表。

### 2. 配置

方式一（本地开发推荐）：复制 `src/main/resources/application-example.yml` 为 `application-local.yml`，填入数据库密码与 JWT 密钥。该文件已被 `.gitignore` 排除，不会提交。

方式二：通过环境变量注入

| 环境变量 | 说明 |
| --- | --- |
| `DB_URL` | 数据库连接地址 |
| `DB_USERNAME` | 数据库用户名 |
| `DB_PASSWORD` | 数据库密码 |
| `JWT_SECRET` | JWT 签名密钥（至少 32 字节） |
| `SPRING_PROFILES_ACTIVE` | 激活的配置（默认 `local`） |

### 3. 启动

```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`。

### 4. 验证

- 健康检查：`GET http://localhost:8080/health`
- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI 描述：`http://localhost:8080/v3/api-docs`

## 接口一览

| 方法 | 路径 | 说明 | 需认证 |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/register` | 用户注册 | 否 |
| POST | `/api/v1/auth/login` | 用户登录 | 否 |
| GET | `/api/v1/auth/me` | 当前登录用户 | 是 |
| POST | `/api/v1/articles` | 创建文章 | 是 |
| GET | `/api/v1/articles` | 文章列表（分页，`page` / `size` / `categoryId` / `tagId`） | 是 |
| GET | `/api/v1/articles/{id}` | 文章详情 | 是 |
| PUT | `/api/v1/articles/{id}` | 更新文章 | 是 |
| DELETE | `/api/v1/articles/{id}` | 删除文章 | 是 |
| POST | `/api/v1/categories` | 创建分类 | 是 |
| GET | `/api/v1/categories` | 分类列表 | 是 |
| DELETE | `/api/v1/categories/{id}` | 删除分类 | 是 |
| GET | `/api/v1/tags` | 标签列表 | 是 |
| POST | `/api/v1/comments` | 创建评论 | 是 |
| DELETE | `/api/v1/comments/{id}` | 删除评论 | 是 |
| GET | `/api/v1/info` | 系统信息 | 是 |
| GET | `/health` | 健康检查 | 否 |

## 统一响应格式

```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "timestamp": 1764813600000
}
```

HTTP 状态码始终为 200，业务结果以 `code` 区分：

| code | 含义 |
| --- | --- |
| 0 | 成功 |
| 40001 | 参数校验失败 |
| 40100 | 未登录或 Token 无效 |
| 40300 | 无权限操作 |
| 40400 | 资源不存在 |
| 40900 | 资源冲突（如用户名、分类重名） |
| 50000 | 服务器内部错误 |

## 认证说明

- 注册、登录、健康检查接口无需认证
- 其余接口需在请求头携带：`Authorization: Bearer {token}`
- token 通过登录接口获取，默认 7 天有效

## API 调试

- **Apifox**：导入 `docs/openapi.json`（OpenAPI 3.0 格式），包含全部接口及示例数据；登录后把 token 填入 Apifox 的 Auth → Bearer Token 即可调试
- **Swagger UI**：应用启动后访问 `http://localhost:8080/swagger-ui.html`

## 设计要点

- **分层架构**：`controller → service → mapper`，Controller 只做参数接收与响应包装，业务校验集中在 Service 层
- **统一响应与异常**：`ApiResponse` 统一包装返回值，`GlobalExceptionHandler` 统一处理业务异常与参数校验异常
- **无状态认证**：JWT 拦截器校验 token 后写入 `ThreadLocal`（`UserContext`），请求结束时清理
- **逻辑删除**：文章使用 MyBatis-Plus `@TableLogic` 逻辑删除；由于逻辑删除不触发外键级联，删除文章时显式物理删除其评论
- **权限控制**：基于资源归属校验——文章仅作者可改删，分类仅创建者可删，评论作者或文章作者可删
- **冗余计数字段**：`articles.comment_count` 冗余评论数，评论创建 / 删除时同步维护，避免列表页频繁 COUNT
