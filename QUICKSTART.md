# 🚀 CodeWise AIgent 快速启动指南

## 📋 前置要求

- **Java**: JDK 21+
- **Docker**: 20.10+
- **Docker Compose**: v2.0+
- **Git**: 用于版本控制

## ⚡ 一键启动（推荐）

### Windows用户
```bash
# 1. 启动所有服务
./scripts/start.ps1

# 2. 验证启动状态
docker-compose ps

# 3. 测试API
./test-api.bat
```

### Linux/Mac用户
```bash
# 1. 启动所有服务
docker-compose up -d

# 2. 验证启动状态
docker-compose ps

# 3. 测试API
chmod +x test-api.sh
./test-api.sh
```

## 🔍 手动启动步骤

### 步骤1: 启动基础设施
```bash
# 启动PostgreSQL, Redis, RabbitMQ
docker-compose up -d postgres redis rabbitmq

# 等待服务启动完成
docker-compose ps
```

### 步骤2: 编译应用
```bash
# 编译Spring Boot应用
mvn clean compile

# 打包应用
mvn package -DskipTests
```

### 步骤3: 启动应用
```bash
# 本地开发模式
mvn spring-boot:run

# 或使用Docker模式
docker-compose up -d app
```

### 步骤4: 验证服务
```bash
# 检查应用健康状态
curl http://localhost:8080/api/v1/analysis/health

# 测试代码分析API
curl -X POST http://localhost:8080/api/v1/analysis \
  -H "Content-Type: application/json" \
  -d '{"code": "public class Test { }", "userId": 1}'
```

## 📊 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| **Spring Boot应用** | 8080 | 主应用端口 |
| **PostgreSQL** | 5432 | 数据库端口 |
| **Redis** | 6379 | 缓存端口 |
| **RabbitMQ** | 5672 | 消息队列端口 |
| **RabbitMQ管理界面** | 15672 | Web管理界面 |

## 🔧 常见问题

### 问题1: Docker服务启动失败
```bash
# 检查Docker是否运行
docker info

# 重新启动Docker服务
docker-compose down
docker-compose up -d
```

### 问题2: 数据库连接失败
```bash
# 检查PostgreSQL容器状态
docker-compose logs postgres

# 验证数据库连接
docker-compose exec postgres pg_isready -U postgres
```

### 问题3: 应用启动失败
```bash
# 查看应用日志
docker-compose logs app

# 检查端口是否被占用
netstat -ano | findstr :8080
```

### 问题4: API测试失败
```bash
# 确认应用正在运行
curl http://localhost:8080/api/v1/analysis/health

# 检查防火墙设置
# 确保端口8080没有被防火墙阻止
```

## 📈 性能监控

### 查看服务状态
```bash
# 所有服务状态
docker-compose ps

# 应用日志
docker-compose logs -f app

# 数据库日志
docker-compose logs -f postgres
```

### 健康检查端点
- **应用健康**: `GET /api/v1/analysis/health`
- **数据库健康**: 检查PostgreSQL容器状态
- **消息队列健康**: 检查RabbitMQ管理界面

## 🎯 功能验证清单

- [ ] PostgreSQL数据库连接正常
- [ ] Redis缓存服务运行正常
- [ ] RabbitMQ消息队列运行正常
- [ ] Spring Boot应用启动成功
- [ ] 健康检查端点响应正常
- [ ] 代码分析API返回正确结果
- [ ] 日志输出正常，无错误信息

## 📞 获取帮助

如果遇到问题，请：

1. **检查日志**: `docker-compose logs`
2. **验证配置**: 确认所有环境变量正确
3. **重启服务**: `docker-compose restart`
4. **查看文档**: 参考 `README.md` 和 `agent.md`

---

**🎉 恭喜！如果所有检查都通过，您的CodeWise AIgent项目已经成功部署并可以正常使用了！**