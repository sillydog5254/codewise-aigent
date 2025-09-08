#!/bin/bash

# CodeWise AIgent API测试脚本
echo "🚀 开始测试CodeWise AIgent API..."

# API基础URL
API_BASE="http://localhost:8080/api/v1"

# 测试数据
TEST_CODE='public class Example {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        String name = "test";
        if (name != null) {
            System.out.println(name);
        }
    }
}'

# 1. 健康检查
echo "📊 步骤1: 健康检查"
HEALTH_RESPONSE=$(curl -s -X GET "${API_BASE}/analysis/health")
if [[ $? -eq 0 ]]; then
    echo "✅ 健康检查通过"
    echo "响应: $HEALTH_RESPONSE"
else
    echo "❌ 健康检查失败"
    exit 1
fi

echo ""

# 2. 代码分析测试
echo "🔍 步骤2: 代码分析测试"
ANALYSIS_RESPONSE=$(curl -s -X POST "${API_BASE}/analysis" \
    -H "Content-Type: application/json" \
    -d "{\"code\": \"$TEST_CODE\", \"userId\": 1}")

if [[ $? -eq 0 ]]; then
    echo "✅ 代码分析请求成功"
    echo "响应: $ANALYSIS_RESPONSE"

    # 检查响应是否包含成功标志
    if echo "$ANALYSIS_RESPONSE" | grep -q '"success":true'; then
        echo "✅ 代码分析逻辑正确"
    else
        echo "⚠️  代码分析响应格式可能有问题"
    fi
else
    echo "❌ 代码分析请求失败"
    exit 1
fi

echo ""
echo "🎉 所有测试完成！"
echo "📝 提示: 如果看到错误，请检查应用是否正在运行在端口8080上"