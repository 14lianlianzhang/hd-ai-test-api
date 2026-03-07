# 项目开发规范 (PROJECT_RULES.md)

## 项目信息

- **项目名称**: HD AI Test Management Platform
- **项目描述**: 测试用例AI分析管理平台
- **当前版本**: 4.0.0

## 技术栈规范

### 核心框架

| 技术 | 版本 | 说明 |
|------|------|------|
| **Java** | 17 | 使用 JDK 17 LTS 版本 |
| **Spring Boot** | 3.4.0 | 最新稳定版 |
| **Spring Cloud Alibaba** | 2023.0.1.2 | 阿里云集成 |
| **Maven** | 3.9+ | 构建工具 |

### 数据层

| 技术 | 版本 | 说明 |
|------|------|------|
| **Spring Data JPA** | 3.4.0 | ORM框架 |
| **H2 Database** | 2.x | 开发环境数据库 |
| **MySQL Connector** | 9.x | 生产环境数据库 |

### 工具库

| 技术 | 版本 | 说明 |
|------|------|------|
| **Lombok** | 1.18.x | 简化代码 |
| **Gson** | 2.10.x | JSON处理 |
| **OkHttp** | 4.12.0 | HTTP客户端 |
| **Apache POI** | 5.2.5 | Excel处理 |

### AI集成

| 技术 | 版本 | 说明 |
|------|------|------|
| **阿里云通义千问** | - | 模型: qwen3.5-plus |

## 代码规范

### Java代码

1. **命名规范**
   - 类名：大驼峰（PascalCase）
   - 方法名、变量名：小驼峰（camelCase）
   - 常量：全大写下划线分隔（UPPER_SNAKE_CASE）
   - 包名：全小写，用点分隔

2. **注释规范**
   - 公共类和方法必须有JavaDoc注释
   - 复杂逻辑必须添加行内注释
   - 所有TODO/FIXME必须标记责任人

3. **异常处理**
   - 不捕获通用Exception，使用具体异常类型
   - 记录完整的异常堆栈日志
   - 自定义异常继承RuntimeException

4. **日志规范**
   - 使用SLF4J + Logback
   - 关键操作使用INFO级别
   - 异常使用ERROR级别
   - 调试使用DEBUG级别

### 数据库

1. **实体类规范**
   - 所有实体使用 `jakarta.persistence.*` (不是 javax.*)
   - 使用@PrePersist和@PreUpdate自动维护时间字段
   - 使用@Enumerated(EnumType.STRING)存储枚举

2. **Repository规范**
   - 继承JpaRepository
   - 复杂查询使用@Query注解
   - 命名规范：findBy + 字段名

### API接口

1. **RESTful规范**
   - 资源命名使用复数形式：`/api/test-cases`
   - HTTP方法语义：
     - GET：查询
     - POST：创建
     - PUT：更新
     - DELETE：删除

2. **响应格式**
   - 统一使用JSON格式
   - 成功：200 OK + 数据
   - 失败：4xx/5xx + 错误信息

3. **Controller规范**
   - 使用@RestController注解
   - 使用 `requestMatchers()` (Spring Security 6+)
   - 使用ResponseEntity包装返回值

### AI集成规范

1. **Prompt设计**
   - 明确角色设定
   - 严格的输出格式要求
   - 提供上下文信息

2. **JSON解析**
   - 使用Gson进行序列化/反序列化
   - 清洗AI返回的markdown标记
   - 添加容错和重试机制

3. **并发控制**
   - 控制API调用频率（QPS限制）
   - 使用线程池管理并发请求
   - 添加超时和熔断机制

## Git提交规范

### Commit Message格式

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Type类型

- **feat**: 新功能
- **fix**: 修复bug
- **docs**: 文档更新
- **style**: 代码格式调整
- **refactor**: 重构
- **test**: 测试相关
- **chore**: 构建/工具链

### 示例

```
feat(ai): 添加单句自动化可行性分析功能

- 新增TestCaseStepAnalysis实体
- 实现文本拆分服务TextPreprocessingService
- 集成阿里云通义千问API

Closes #123
```

## 开发流程

### 分支策略

- **main**: 生产环境分支，受保护
- **develop**: 开发主分支
- **feature/xxx**: 功能开发分支
- **bugfix/xxx**: bug修复分支
- **hotfix/xxx**: 紧急修复分支

### 代码审查

1. 所有代码必须通过Code Review
2. 自动化测试必须通过
3. SonarQube检查无严重问题
4. 必须更新相关文档

## 安全规范

1. **敏感信息**
   - API Key不提交到代码仓库
   - 使用环境变量或配置中心
   - 数据库密码加密存储

2. **输入验证**
   - 所有用户输入必须验证
   - 防止SQL注入
   - 防止XSS攻击

3. **权限控制**
   - 基于Spring Security 6
   - 实现角色权限控制
   - API接口权限校验

## 性能优化

1. **数据库优化**
   - 合理使用索引
   - 避免N+1查询
   - 使用分页查询

2. **缓存策略**
   - 热点数据缓存
   - 使用Redis作为缓存中间件
   - 合理设置缓存过期时间

3. **API优化**
   - 接口响应时间 < 500ms
   - 大数据量使用分页
   - 避免过度查询

## 测试规范

### 单元测试

- 使用JUnit 5
- 覆盖率要求 > 70%
- Mock外部依赖

### 集成测试

- 使用@SpringBootTest
- 测试关键业务流程
- 测试数据库操作

## 部署规范

### 环境区分

- **dev**: 开发环境
- **test**: 测试环境
- **uat**: 预发布环境
- **prod**: 生产环境

### 配置管理

- 使用Spring Cloud Config
- 敏感配置使用配置中心
- 环境特定配置使用profile

## 版本管理

- 使用语义化版本（Semantic Versioning）
- 格式：MAJOR.MINOR.PATCH
  - MAJOR：不兼容的API修改
  - MINOR：向下兼容的功能性新增
  - PATCH：向下兼容的问题修正

---

**更新日期**: 2026-03-07
**维护人**: 开发团队
**环境要求**: JDK 17 + Maven 3.9+