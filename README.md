# CodeWise AIgent - 智能代码分析代理

[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.x-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue)](https://www.docker.com/)

`CodeWise AIgent` 是一个基于 Spring AI MCP 架构的智能代码分析代理。它能够自主规划并协同多个内部分析工具，为 Java 代码提供逻辑质量和编码规范两个维度的深度审查。

## ✨ 核心特性

- **🤖 智能代理架构**: 基于Spring AI MCP的多工具协作系统
- **📊 深度代码分析**: 逻辑质量 + 编码规范双维度分析
- **🧠 RAG增强**: 基于向量数据库的知识库检索
- **⚡ 异步处理**: RabbitMQ消息队列支持高并发
- **🐳 容器化部署**: Docker一键启动完整环境
- **🔧 企业级架构**: 分层设计，高内聚低耦合

## 🏗️ 系统架构

```mermaid
graph TD
    subgraph "用户空间"
        User("👨‍💻 用户")
    end

    subgraph "CodeWise AIgent"
        WebAPI["Web API层 (/api/v1)"]
        HostLogic["MCP Host (核心逻辑)"]
        McpClient["MCP Client"]
        McpServer["MCP Server"]
        Tools["分析工具"]
        AsyncWorker["异步工作者"]
    end

    subgraph "基础设施"
        LLM["🤖 OpenRouter"]
        Postgres["PostgreSQL + pgvector"]
        Redis["Redis"]
        RabbitMQ["RabbitMQ"]
    end

    User --> WebAPI
    WebAPI --> HostLogic
    HostLogic --> McpClient
    McpClient --> McpServer
    McpServer --> Tools
    Tools --> Postgres
    HostLogic --> RabbitMQ
    RabbitMQ --> AsyncWorker
    AsyncWorker --> Postgres
    HostLogic --> Redis
```

## 🚀 快速开始

### 环境要求

- **操作系统**: Windows 10/11, macOS, Linux
- **Java**: JDK 21+
- **Docker**: 20.10+
- **Docker Compose**: v2.0+

### 一键启动

#### Windows (PowerShell)
```powershell
# 设置API Key（必需）
$env:OPENROUTER_API_KEY = "your-openrouter-api-key"

# 启动系统
.\scripts\start.ps1
```

#### Linux/macOS (Bash)
```bash
# 设置API Key（必需）
export OPENROUTER_API_KEY="your-openrouter-api-key"

# 启动系统
chmod +x scripts/start.sh
./scripts/start.sh
```

### 手动启动

```bash
# 1. 启动基础设施服务
docker-compose up -d postgres redis rabbitmq

# 2. 等待服务就绪
sleep 30

# 3. 启动应用
./mvnw spring-boot:run
```

## 📖 API 使用指南

### 代码分析接口

**端点**: `POST /api/v1/analysis`

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/v1/analysis \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Example {\n  public static void main(String[] args) {\n    System.out.println(\"Hello, World!\");\n  }\n}",
    "userId": 1
  }'
```

**响应示例**:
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

```bash
curl -X POST http://localhost:8080/api/v1/knowledge/upload \
  -F "file=@alibaba-java-style-guide.md" \
  -F "userId=1"
```

**查询状态**: `GET /api/v1/knowledge/documents/{documentId}/status`

## 🛠️ 技术栈

| 组件 | 版本 | 用途 |
|------|------|------|
| **Java** | 21 LTS | 核心编程语言 |
| **Spring Boot** | 3.4.x | 应用开发框架 |
| **Spring AI** | 1.0.0-M4 | AI能力框架 |
| **PostgreSQL** | 16 | 关系型数据库 |
| **pgvector** | 0.7.x | 向量数据库扩展 |
| **Redis** | 7 | 缓存和会话存储 |
| **RabbitMQ** | 3.13 | 消息队列 |
| **Docker** | 最新 | 容器化部署 |

## 📁 项目结构

```
codewise-aigent/
├── src/main/java/io/codewise/aigent/
│   ├── config/           # 配置类
│   ├── controller/       # REST控制器
│   ├── entity/          # JPA实体类
│   ├── repository/      # 数据访问层
│   ├── service/         # 业务服务层
│   ├── tool/            # 分析工具
│   └── dto/             # 数据传输对象
├── src/main/resources/   # 配置文件
├── init-scripts/        # 数据库初始化脚本
├── scripts/             # 启动脚本
├── Dockerfile           # Docker镜像构建
├── docker-compose.yml   # Docker编排配置
└── README.md           # 项目文档
```

## 🔧 配置说明

### 环境变量

| 变量名 | 必需 | 默认值 | 说明 |
|--------|------|--------|------|
| `OPENROUTER_API_KEY` | 是 | - | OpenRouter API密钥 |
| `SPRING_PROFILES_ACTIVE` | 否 | default | Spring配置文件 |

### 数据库配置

系统使用PostgreSQL + pgvector存储结构化数据和向量嵌入：

- **用户表**: 存储用户信息
- **文档表**: 存储上传的规范文档
- **文档分块表**: 存储向量化后的文档片段
- **分析历史表**: 存储代码分析记录

## 🧪 测试

```bash
# 运行单元测试
./mvnw test

# 运行集成测试
./mvnw verify

# 查看测试覆盖率
./mvnw jacoco:report
```

## 📊 监控和日志

### 日志配置
- **控制台输出**: 实时日志查看
- **文件输出**: 日志文件存储在 `logs/` 目录
- **日志级别**: 可通过 `application.yml` 配置

### 健康检查
- **应用健康**: `GET /api/v1/analysis/health`
- **数据库连接**: 自动监控
- **消息队列**: 连接状态监控

## 🚀 部署

### 生产环境部署

1. **构建镜像**:
```bash
docker build -t codewise-aigent:latest .
```

2. **使用生产配置**:
```bash
docker-compose -f docker-compose.prod.yml up -d
```

3. **配置反向代理**:
   - Nginx配置SSL
   - 设置适当的超时时间
   - 配置负载均衡

### 扩展部署

- **水平扩展**: 增加应用实例
- **数据库集群**: PostgreSQL主从复制
- **缓存集群**: Redis Cluster
- **消息队列集群**: RabbitMQ集群

## 🤝 贡献指南

1. Fork 项目
2. 创建特性分支: `git checkout -b feature/amazing-feature`
3. 提交更改: `git commit -m 'Add amazing feature'`
4. 推送分支: `git push origin feature/amazing-feature`
5. 提交 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 🙏 致谢

- [Spring AI](https://spring.io/projects/spring-ai) - AI框架支持
- [pgvector](https://github.com/pgvector/pgvector) - PostgreSQL向量扩展
- [OpenRouter](https://openrouter.ai/) - LLM API服务

## 📞 联系方式

- **项目主页**: [GitHub Repository]
- **问题反馈**: [Issues]
- **邮箱**: your-email@example.com

---

**⭐ 如果这个项目对你有帮助，请给它一个星标！**