# Скрипт для исправления pom.xml
# Запустите этот скрипт в PowerShell из папки проекта

Write-Host "Исправление pom.xml..." -ForegroundColor Yellow

$pomPath = Join-Path $PSScriptRoot "pom.xml"

if (Test-Path $pomPath) {
    $content = Get-Content $pomPath -Raw -Encoding UTF8
    $originalContent = $content
    
    # Заменяем неправильный тег
    $content = $content -replace '<n>cinetamica</n>', '<name>cinetamica</name>'
    
    if ($content -ne $originalContent) {
        Set-Content -Path $pomPath -Value $content -Encoding UTF8 -NoNewline
        Write-Host "✅ pom.xml успешно исправлен!" -ForegroundColor Green
    } else {
        Write-Host "⚠️  pom.xml уже исправлен или изменений не требуется" -ForegroundColor Yellow
    }
} else {
    Write-Host "❌ Файл pom.xml не найден!" -ForegroundColor Red
    Write-Host "Убедитесь, что скрипт запущен из папки проекта" -ForegroundColor Red
}

Write-Host "`nНажмите любую клавишу для выхода..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")










