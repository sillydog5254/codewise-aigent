@echo off
REM CodeWise AIgent API测试脚本 (Windows版本)
echo 🚀 开始测试CodeWise AIgent API...

REM API基础URL
set API_BASE=http://localhost:8080/api/v1

REM 测试数据
set TEST_CODE="public class Example { public static void main(String[] args) { System.out.println(\"Hello, World!\"); String name = \"test\"; if (name != null) { System.out.println(name); } } }"

echo.
echo 📊 步骤1: 健康检查
curl -s -X GET "%API_BASE%/analysis/health" > temp_health.txt
if %errorlevel% equ 0 (
    echo ✅ 健康检查通过
    type temp_health.txt
) else (
    echo ❌ 健康检查失败
    goto :cleanup
)

echo.
echo 🔍 步骤2: 代码分析测试
curl -s -X POST "%API_BASE%/analysis" ^
    -H "Content-Type: application/json" ^
    -d "{\"code\": %TEST_CODE%, \"userId\": 1}" > temp_analysis.txt

if %errorlevel% equ 0 (
    echo ✅ 代码分析请求成功
    type temp_analysis.txt

    REM 检查响应是否包含成功标志
    findstr /C:"\"success\":true" temp_analysis.txt >nul
    if %errorlevel% equ 0 (
        echo ✅ 代码分析逻辑正确
    ) else (
        echo ⚠️  代码分析响应格式可能有问题
    )
) else (
    echo ❌ 代码分析请求失败
    goto :cleanup
)

echo.
echo 🎉 所有测试完成！
echo 📝 提示: 如果看到错误，请检查应用是否正在运行在端口8080上
goto :cleanup

:cleanup
del temp_health.txt 2>nul
del temp_analysis.txt 2>nul
pause