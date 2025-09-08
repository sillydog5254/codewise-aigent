# CodeWise AIgent - 智能代码分析代理项目文档

## 🤖 项目身份与目标

**项目名称**: CodeWise AIgent
**项目类型**: Spring Boot + AI 智能代码分析系统
**目标读者**: 其他LLM/开发者，需快速理解项目架构并接手开发

**核心目标**:
- 构建智能代码分析代理，为Java代码提供逻辑质量和编码规范的双维度审查
- 实现RAG架构，支持知识库管理和向量检索
- 提供企业级的异步处理和容器化部署方案

## 🏗️ 系统架构总览

### 架构模式
```
单一Spring Boot应用 = MCP Host + MCP Server
```
- **MCP Host**: 应用核心，负责编排分析流程
- **MCP Server**: 工具提供方，暴露可调用工具
- **通信方式**: 应用内部HTTP/SSE调用

### 核心组件关系
```
用户请求 → Web API层 → MCP Host → MCP Client → MCP Server → 工具实现
                        ↓
                   异步处理队列 ← 文档处理服务
                        ↓
                   数据库存储 ← 向量检索
```

## 📊 技术栈详解

### 后端框架
- **Java**: 21 LTS (核心编程语言)
- **Spring Boot**: 3.4.x (应用开发框架)
- **Spring Data JPA**: 数据库ORM
- **Spring AMQP**: 消息队列集成

### 数据库与存储
- **PostgreSQL**: 16.x (主数据库)
- **pgvector**: 0.7.x (向量数据库扩展)
- **Redis**: 7.x (缓存和会话存储)

### 消息队列
- **RabbitMQ**: 3.13.x (异步任务处理)
- **Spring AMQP**: 消息生产消费

### AI与工具
- **Spring AI**: 1.0.0-M4 (AI框架)
- **OpenRouter**: LLM API服务
- **MCP协议**: 模型上下文协议

### 部署与容器化
- **Docker**: 20.10+ (容器化)
- **Docker Compose**: v2.0+ (编排)
- **Maven**: 3.9.x (构建工具)

## 🔄 核心工作流程

### 1. 代码分析流程
```mermaid
sequenceDiagram
    participant U as 用户
    participant API as Web API
    participant Host as MCP Host
    participant Client as MCP Client
    participant Server as MCP Server
    participant Tool as 分析工具

    U->>API: POST /api/v1/analysis (提交代码)
    API->>Host: 转发请求
    Host->>Client: 调用工具
    Client->>Server: 内部HTTP调用
    Server->>Tool: 执行分析
    Tool-->>Server: 返回分析结果
    Server-->>Client: 返回结果
    Client-->>Host: 返回结果
    Host-->>API: 返回综合报告
    API-->>U: 返回JSON响应
```

### 2. 知识库构建流程
```mermaid
sequenceDiagram
    participant U as 用户
    participant API as Web API
    participant MQ as RabbitMQ
    participant Worker as 异步工作者
    participant DB as 数据库

    U->>API: POST /api/v1/knowledge/upload (上传文档)
    API->>DB: 保存文档元数据
    API->>MQ: 发送处理任务
    API-->>U: 返回202 Accepted
    MQ->>Worker: 投递任务
    Worker->>DB: 读取文档
    Worker->>Worker: 文档解析分块
    Worker->>Worker: 文本向量化
    Worker->>DB: 存储向量数据
    Worker->>DB: 更新处理状态
```

## 📁 代码结构详解

### 目录结构
```
src/main/java/io/codewise/aigent/
├── config/                 # 配置类
│   ├── AiConfig.java      # AI组件配置
│   ├── RabbitMQConfig.java # 消息队列配置
│   └── ...
├── controller/            # REST控制器
│   ├── AnalysisController.java    # 代码分析接口
│   └── KnowledgeController.java   # 知识库管理接口
├── entity/                # JPA实体类
│   ├── User.java          # 用户实体
│   ├── Document.java      # 文档实体
│   ├── DocumentChunk.java # 文档分块实体
│   └── AnalysisHistory.java # 分析历史实体
├── repository/            # 数据访问层
│   ├── UserRepository.java
│   ├── DocumentRepository.java
│   ├── DocumentChunkRepository.java
│   └── AnalysisHistoryRepository.java
├── service/               # 业务服务层
│   ├── CodeAnalysisService.java        # 代码分析服务
│   ├── DocumentProcessingService.java  # 文档处理服务
│   ├── DocumentProcessingProducer.java # 消息生产者
│   └── DocumentProcessingConsumer.java # 消息消费者
├── tool/                  # 分析工具
│   ├── CodeLogicAndQualityTool.java    # 逻辑质量检查
│   └── CodeStyleAndStandardTool.java   # 规范风格检查
├── dto/                   # 数据传输对象
│   └── DocumentProcessingMessage.java  # 消息DTO
└── exception/             # 自定义异常
    └── DocumentProcessingException.java
```

### 关键类说明

#### 配置类 (config/)
- **AiConfig**: AI组件配置，目前为占位符，预留Spring AI集成
- **RabbitMQConfig**: 消息队列配置，定义队列、交换机和绑定

#### 实体类 (entity/)
- **User**: 用户信息，包含用户名和密码哈希
- **Document**: 文档元数据，包含文件名、类型、处理状态
- **DocumentChunk**: 文档分块，包含文本内容和向量嵌入
- **AnalysisHistory**: 分析记录，存储请求和响应

#### 控制器 (controller/)
- **AnalysisController**: `/api/v1/analysis` - 代码分析接口
- **KnowledgeController**: `/api/v1/knowledge/*` - 知识库管理接口

#### 服务层 (service/)
- **CodeAnalysisService**: 核心分析服务，整合多个工具
- **DocumentProcessingService**: 文档处理服务，解析和分块
- **DocumentProcessingProducer**: 消息生产者，发送异步任务
- **DocumentProcessingConsumer**: 消息消费者，处理异步任务

#### 工具类 (tool/)
- **CodeLogicAndQualityTool**: 逻辑质量分析工具
- **CodeStyleAndStandardTool**: 规范风格检查工具

## 🗄️ 数据库设计

### 表结构关系
```sql
-- 用户表
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- 文档表
CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    user_id BIGINT REFERENCES users(id)
);

-- 文档分块表
CREATE TABLE document_chunks (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL REFERENCES documents(id),
    chunk_text TEXT NOT NULL,
    embedding VECTOR(1536) NOT NULL,
    metadata TEXT
);

-- 分析历史表
CREATE TABLE analysis_history (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    request_code TEXT NOT NULL,
    report_content JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL
);
```

### 向量搜索支持
```sql
-- 启用pgvector扩展
CREATE EXTENSION IF NOT EXISTS vector;

-- 向量相似度搜索示例
SELECT * FROM document_chunks
ORDER BY embedding <=> CAST(:query_embedding AS vector)
LIMIT 10;
```

## 🔌 API接口文档

### 代码分析接口

**端点**: `POST /api/v1/analysis`
**描述**: 提交Java代码进行智能分析

**请求体**:
```json
{
  "code": "public class Example { public static void main(String[] args) { System.out.println(\"Hello\"); } }",
  "userId": 1
}
```

**响应体**:
```json
{
  "success": true,
  "summary": "代码分析综合报告...",
  "logicAndQualityReport": {
    "content": "逻辑分析详细报告..."
  },
  "standardAndStyleReport": {
    "content": "规范分析详细报告..."
  }
}
```

### 知识库管理接口

**文档上传**: `POST /api/v1/knowledge/upload`
**描述**: 上传规范文档到知识库

**请求**: multipart/form-data
- `file`: 文档文件 (md, txt, pdf)
- `userId`: 用户ID (可选)

**响应**:
```json
{
  "documentId": 123,
  "fileName": "alibaba-java-style-guide.md",
  "status": "PROCESSING",
  "message": "文件已接收，正在后台进行异步处理。"
}
```

**状态查询**: `GET /api/v1/knowledge/documents/{documentId}/status`
```json
{
  "documentId": 123,
  "status": "COMPLETED",
  "message": "文档处理完成"
}
```

## ⚙️ 配置详解

### 应用配置 (application.yml)

```yaml
server:
  port: 8080

spring:
  application:
    name: codewise-aigent

  # 数据库配置
  datasource:
    url: jdbc:postgresql://localhost:5432/codewise_db
    username: postgres
    password: postgres

  # JPA配置
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

  # Redis配置
  data:
    redis:
      host: localhost
      port: 6379

  # RabbitMQ配置
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

# 自定义配置
app:
  document:
    chunk-size: 1000      # 文档分块大小
    overlap-size: 200     # 分块重叠大小
  analysis:
    timeout: 30000        # 分析超时时间(ms)
  rabbitmq:
    queue:
      document-processing: document.processing.queue
    exchange:
      document: document.exchange
    routing-key:
      process: document.process
```

### 环境变量
```bash
# 必需的环境变量
OPENROUTER_API_KEY=your-openrouter-api-key

# 可选的环境变量
DB_PASSWORD=your-db-password
REDIS_PASSWORD=your-redis-password
```

## 🐳 部署运行指南

### Docker Compose部署
```yaml
version: '3.8'
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: codewise_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./init-scripts:/docker-entrypoint-initdb.d

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  rabbitmq:
    image: rabbitmq:3.13-management-alpine
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
    ports:
      - "5672:5672"
      - "15672:15672"
```

### 启动命令
```bash
# 1. 启动基础设施
docker-compose up -d

# 2. 编译应用
./mvnw clean compile

# 3. 启动应用
./mvnw spring-boot:run
```

### 健康检查
```bash
# 应用健康检查
curl http://localhost:8080/api/v1/analysis/health

# 数据库连接检查
curl http://localhost:8080/api/v1/analysis/db-health

# 消息队列检查
curl http://localhost:8080/api/v1/analysis/mq-health
```

## 🔧 扩展开发指南

### 添加新的分析工具
1. 在 `tool/` 包下创建新的工具类
2. 实现分析逻辑方法
3. 在 `CodeAnalysisService` 中集成新工具
4. 更新API响应格式

### 集成Spring AI
1. 更新 `pom.xml` 添加Spring AI依赖
2. 修改 `AiConfig.java` 配置ChatClient和EmbeddingClient
3. 在工具类中集成LLM调用
4. 实现RAG检索逻辑

### 添加新的API端点
1. 在 `controller/` 包下添加新控制器
2. 定义请求/响应DTO
3. 实现业务逻辑服务
4. 添加必要的配置

### 数据库扩展
1. 创建新的实体类
2. 定义Repository接口
3. 更新数据库初始化脚本
4. 修改相关服务类

## 🚨 注意事项

### 当前限制
- AI功能暂未完全集成（Spring AI依赖问题）
- 向量搜索功能预留但未实现
- 用户认证暂未实现
- 文件上传大小限制10MB

### 安全考虑
- 默认数据库密码仅用于开发环境
- 生产环境必须修改所有默认密码
- API接口暂无认证机制
- 文件上传需要安全检查

### 性能优化
- 考虑添加Redis缓存
- 数据库连接池配置
- 异步任务队列优化
- 向量搜索性能调优

## 🎯 快速上手任务

如果你是新接手的LLM，请按以下优先级进行：

### Phase 1: 理解项目 (1-2天)
1. 阅读本文档和README.md
2. 运行项目，测试现有API
3. 查看关键类的实现逻辑

### Phase 2: 核心功能完善 (3-5天)
1. 修复Spring AI集成问题
2. 实现完整的向量搜索功能
3. 添加用户认证和权限控制

### Phase 3: 扩展开发 (1-2周)
1. 添加更多编程语言支持
2. 实现完整的RAG流程
3. 优化性能和监控

### Phase 4: 生产就绪 (1周)
1. 添加完整的测试覆盖
2. 配置CI/CD流水线
3. 编写部署和运维文档

---

**文档版本**: 1.0
**最后更新**: 2025-09-08
**维护者**: CodeWise AIgent Team

这个文档提供了项目的所有关键信息，其他LLM应该能够基于此文档快速理解项目架构并开始开发工作。