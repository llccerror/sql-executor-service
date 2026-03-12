# SQL Executor Service

一个安全的SQL执行服务，支持执行SQL脚本并返回查询结果。

## 功能特性

- 支持多种SQL语句类型（SELECT、INSERT、UPDATE、DELETE、CREATE TABLE、DROP TABLE）
- 完善的安全防护机制
  - SQL注入防护
  - 危险关键词过滤
  - 函数白名单校验
  - SQL脚本长度限制
- DDoS防护
  - 请求频率限制
  - 执行超时控制
  - 结果集大小限制
- 自动识别最后一条SELECT语句并返回查询结果
- 事务管理
- 日志审计

## 技术栈

- JDK 1.8+
- Spring Boot 2.7.x
- GaussDB（兼容PostgreSQL）
- Spring JDBC
- Resilience4j（限流、熔断）
- Hutool

## 项目结构

```
sql-executor-service/
├── src/main/java/com/sql/executor/
│   ├── SqlExecutorApplication.java
│   ├── aspect/
│   │   └── SqlExecutionAuditAspect.java
│   ├── config/
│   │   ├── DatabaseConfig.java
│   │   ├── SqlExecutorRateLimiterConfig.java
│   │   └── SqlExecutorProperties.java
│   ├── controller/
│   │   └── SqlExecutionController.java
│   ├── dto/
│   │   ├── QueryResult.java
│   │   ├── SqlExecutionRequest.java
│   │   └── SqlExecutionResponse.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── SqlExecutionException.java
│   │   └── SqlSecurityException.java
│   └── service/
│       ├── SqlExecutionService.java
│       ├── SqlParserService.java
│       └── SqlSecurityValidator.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

## 配置说明

### 数据库配置

在 `application.yml` 中配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/gaussdb
    username: your_username
    password: your_password
    driver-class-name: org.postgresql.Driver
```

### 安全配置

```yaml
sql:
  executor:
    max-script-length: 10000        # SQL脚本最大长度
    query-timeout: 30               # 查询超时时间（秒）
    max-result-rows: 1000           # 查询结果最大行数
    allowed-statement-types:        # 允许的语句类型
      - SELECT
      - INSERT
      - CREATE TABLE
      - DROP TABLE
      - DROP TABLE IF EXISTS
      - UPDATE
      - DELETE
    dangerous-keywords:             # 危险关键词黑名单
      - DROP DATABASE
      - TRUNCATE
      - ALTER DATABASE
      - CREATE DATABASE
    dangerous-functions:            # 危险函数黑名单
      - pg_sleep
      - system
      - exec
      - shell_exec
      - eval
      - xp_cmdshell
      - sp_oacreate
      - sp_adduser
    function-whitelist:             # 函数白名单
      - ABS
      - ACOS
      - AVG
      - COUNT
      - MAX
      - MIN
      - SUM
      # ... 更多函数
```

### 限流配置

```yaml
resilience4j:
  ratelimiter:
    instances:
      sqlExecution:
        limit-for-period: 10        # 每秒允许的请求数
        limit-refresh-period: 1s    # 限流刷新周期
        timeout-duration: 5s        # 超时时间
```

## API接口

### 执行SQL脚本

**POST** `/api/sql/execute`

**请求体：**

```json
{
  "sqlScript": "DROP TABLE IF EXISTS test_table; CREATE TABLE test_table (id INT, name VARCHAR(100)); INSERT INTO test_table VALUES (1, 'Alice'), (2, 'Bob'); SELECT * FROM test_table;"
}
```

**响应：**

```json
{
  "success": true,
  "message": "SQL script executed successfully",
  "queryResult": {
    "columns": ["id", "name"],
    "rows": [
      [1, "Alice"],
      [2, "Bob"]
    ],
    "rowCount": 2
  },
  "affectedRows": 2,
  "executionTime": 123
}
```

### 健康检查

**GET** `/api/sql/health`

**响应：**

```
OK
```

## 安全防护说明

### 1. SQL注入防护

- SQL脚本执行前进行语句解析和安全校验
- 检测常见的SQL注入模式
- 过滤危险操作和关键词

### 2. 函数白名单校验

只允许白名单中的函数使用，包括：
- 数学函数：ABS、ACOS、ASIN、ATAN、CEIL、COS、EXP、FLOOR、LOG、POWER、ROUND、SIN、SQRT、TAN等
- 聚合函数：AVG、COUNT、MAX、MIN、SUM、ARRAY_AGG、STRING_AGG等
- 字符串函数：CONCAT、LENGTH、LOWER、UPPER、LTRIM、RTRIM、TRIM、SUBSTRING、REPLACE等
- 日期函数：NOW、CURRENT_DATE、CURRENT_TIME、CURRENT_TIMESTAMP、DATE_PART、DATE_TRUNC、EXTRACT等
- 类型转换：CAST、CONVERT等
- JSON函数：JSON_BUILD_OBJECT、JSON_BUILD_ARRAY、JSON_OBJECT、JSON_ARRAY等

### 3. 危险操作过滤

禁止以下操作：
- DROP DATABASE
- TRUNCATE TABLE
- ALTER DATABASE
- CREATE DATABASE
- 危险函数调用（pg_sleep、system、exec等）

### 4. DDoS防护

- 请求频率限制：每秒最多10个请求
- SQL脚本长度限制：最多10000字符
- 查询超时控制：30秒
- 结果集大小限制：最多1000行

## 使用示例

### 示例1：创建表并查询

```bash
curl -X POST http://localhost:8080/api/sql/execute \
  -H "Content-Type: application/json" \
  -d '{
    "sqlScript": "DROP TABLE IF EXISTS users; CREATE TABLE users (id INT PRIMARY KEY, name VARCHAR(100), age INT); INSERT INTO users VALUES (1, \"Alice\", 25), (2, \"Bob\", 30); SELECT * FROM users WHERE age > 20;"
  }'
```

### 示例2：仅执行非查询语句

```bash
curl -X POST http://localhost:8080/api/sql/execute \
  -H "Content-Type: application/json" \
  -d '{
    "sqlScript": "INSERT INTO users VALUES (3, \"Charlie\", 35); UPDATE users SET age = age + 1 WHERE id = 1;"
  }'
```

### 示例3：使用聚合函数

```bash
curl -X POST http://localhost:8080/api/sql/execute \
  -H "Content-Type: application/json" \
  -d '{
    "sqlScript": "SELECT COUNT(*) as total, AVG(age) as avg_age FROM users;"
  }'
```

## 错误处理

### 安全违规（403）

```json
{
  "success": false,
  "message": "Security violation: Dangerous keyword detected: DROP DATABASE"
}
```

### 执行错误（500）

```json
{
  "success": false,
  "message": "Execution error: relation \"users\" does not exist"
}
```

### 限流（429）

```json
{
  "success": false,
  "message": "Too many requests. Please try again later."
}
```

### 验证错误（400）

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "sqlScript": "SQL script cannot be blank"
  }
}
```

## 运行项目

1. 配置数据库连接信息
2. 运行主类 `SqlExecutorApplication`
3. 访问 `http://localhost:8080/api/sql/execute` 执行SQL

## 日志

日志文件位于 `logs/sql-executor.log`，包含：
- SQL执行审计日志（SQL_AUDIT）
- 应用日志
- JDBC调试日志

## 监控

Spring Boot Actuator提供以下监控端点：
- `/actuator/health` - 健康检查
- `/actuator/metrics` - 指标
- `/actuator/info` - 应用信息

## 注意事项

1. 数据库用户应具有最小必要权限
2. 生产环境建议启用HTTPS
3. 根据实际需求调整限流参数
4. 定期检查日志文件
5. 函数白名单可根据实际需求扩展