#!/bin/bash

# CodeWise AIgent 启动脚本
# 用于在Linux/Mac环境下启动整个系统

set -e

echo "🚀 启动 CodeWise AIgent 系统..."

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null && ! docker compose version &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装 Docker Compose"
    exit 1
fi

# 创建必要的目录
echo "📁 创建必要的目录..."
mkdir -p uploads/documents
mkdir -p logs

# 设置环境变量
if [ -z "$OPENROUTER_API_KEY" ]; then
    echo "⚠️  未设置 OPENROUTER_API_KEY 环境变量"
    echo "   请设置环境变量: export OPENROUTER_API_KEY=your-api-key"
    echo "   或者在 .env 文件中设置"
fi

# 启动服务
echo "🐳 启动 Docker 服务..."
if command -v docker-compose &> /dev/null; then
    docker-compose up -d --build
else
    docker compose up -d --build
fi

# 等待服务启动
echo "⏳ 等待服务启动..."
sleep 30

# 检查服务状态
echo "🔍 检查服务状态..."
if curl -f http://localhost:8080/api/v1/analysis/health &> /dev/null; then
    echo "✅ 应用服务启动成功"
else
    echo "❌ 应用服务启动失败"
    exit 1
fi

echo ""
echo "🎉 CodeWise AIgent 系统启动完成！"
echo ""
echo "📋 服务信息:"
echo "   应用服务: http://localhost:8080"
echo "   API文档: http://localhost:8080/swagger-ui.html"
echo "   RabbitMQ管理: http://localhost:15672 (guest/guest)"
echo ""
echo "🛠️  常用命令:"
echo "   查看日志: docker-compose logs -f app"
echo "   停止服务: docker-compose down"
echo "   重启服务: docker-compose restart"
echo ""
echo "📖 使用说明:"
echo "   代码分析: POST http://localhost:8080/api/v1/analysis"
echo "   文档上传: POST http://localhost:8080/api/v1/knowledge/upload"