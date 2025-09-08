# CodeWise AIgent Windows启动脚本
# 用于在Windows环境下启动整个系统

param(
    [string]$ApiKey = $env:OPENROUTER_API_KEY
)

Write-Host "🚀 启动 CodeWise AIgent 系统..." -ForegroundColor Green

# 检查Docker是否安装
if (!(Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Docker 未安装，请先安装 Docker Desktop" -ForegroundColor Red
    exit 1
}

# 检查Docker Compose是否可用
$dockerComposeAvailable = $false
if (Get-Command docker-compose -ErrorAction SilentlyContinue) {
    $dockerComposeAvailable = $true
} elseif (docker compose version 2>$null) {
    $dockerComposeAvailable = $true
}

if (!$dockerComposeAvailable) {
    Write-Host "❌ Docker Compose 未安装或不可用" -ForegroundColor Red
    exit 1
}

# 创建必要的目录
Write-Host "📁 创建必要的目录..." -ForegroundColor Yellow
if (!(Test-Path "uploads")) {
    New-Item -ItemType Directory -Path "uploads" -Force
}
if (!(Test-Path "uploads/documents")) {
    New-Item -ItemType Directory -Path "uploads/documents" -Force
}
if (!(Test-Path "logs")) {
    New-Item -ItemType Directory -Path "logs" -Force
}

# 检查API Key
if ([string]::IsNullOrEmpty($ApiKey)) {
    Write-Host "⚠️  未设置 OPENROUTER_API_KEY 环境变量" -ForegroundColor Yellow
    Write-Host "   请设置环境变量或使用参数: .\start.ps1 -ApiKey 'your-api-key'" -ForegroundColor Yellow
    Write-Host "   或者在系统环境变量中设置 OPENROUTER_API_KEY" -ForegroundColor Yellow
}

# 设置环境变量
$env:OPENROUTER_API_KEY = $ApiKey

# 启动服务
Write-Host "🐳 启动 Docker 服务..." -ForegroundColor Yellow
try {
    if (Get-Command docker-compose -ErrorAction SilentlyContinue) {
        docker-compose up -d --build
    } else {
        docker compose up -d --build
    }
} catch {
    Write-Host "❌ 启动服务失败: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# 等待服务启动
Write-Host "⏳ 等待服务启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

# 检查服务状态
Write-Host "🔍 检查服务状态..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/analysis/health" -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Write-Host "✅ 应用服务启动成功" -ForegroundColor Green
    } else {
        Write-Host "❌ 应用服务启动失败" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ 应用服务启动失败: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "🎉 CodeWise AIgent 系统启动完成！" -ForegroundColor Green
Write-Host ""
Write-Host "📋 服务信息:" -ForegroundColor Cyan
Write-Host "   应用服务: http://localhost:8080" -ForegroundColor White
Write-Host "   API文档: http://localhost:8080/swagger-ui.html" -ForegroundColor White
Write-Host "   RabbitMQ管理: http://localhost:15672 (guest/guest)" -ForegroundColor White
Write-Host ""
Write-Host "🛠️  常用命令:" -ForegroundColor Cyan
Write-Host "   查看日志: docker-compose logs -f app" -ForegroundColor White
Write-Host "   停止服务: docker-compose down" -ForegroundColor White
Write-Host "   重启服务: docker-compose restart" -ForegroundColor White
Write-Host ""
Write-Host "📖 使用说明:" -ForegroundColor Cyan
Write-Host "   代码分析: POST http://localhost:8080/api/v1/analysis" -ForegroundColor White
Write-Host "   文档上传: POST http://localhost:8080/api/v1/knowledge/upload" -ForegroundColor White
Write-Host ""
Write-Host "💡 提示: 首次启动可能需要等待pgvector扩展安装完成" -ForegroundColor Yellow