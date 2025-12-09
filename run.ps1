# Скрипт для запуска Cinetamica
Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║          🎬 ЗАПУСК CINETAMICA - Домашний Кинотеатр 🎬         ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# Проверка Java
Write-Host "🔍 Проверка Java..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1 | Select-String "version"
if ($javaVersion) {
    Write-Host "✅ Java найдена: $javaVersion" -ForegroundColor Green
} else {
    Write-Host "❌ Java не найдена! Установите Java 17+" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Проверка Maven
Write-Host "🔍 Проверка Maven..." -ForegroundColor Yellow
$mavenExists = Get-Command mvn -ErrorAction SilentlyContinue
if ($mavenExists) {
    Write-Host "✅ Maven найден!" -ForegroundColor Green
    Write-Host ""
    Write-Host "🚀 Запуск Spring Boot приложения..." -ForegroundColor Cyan
    Write-Host ""
    
    # Запуск через Maven
    mvn spring-boot:run
} else {
    Write-Host "⚠️  Maven не найден!" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "📋 Используйте IntelliJ IDEA для запуска:" -ForegroundColor White
    Write-Host ""
    Write-Host "   1. Откройте IntelliJ IDEA" -ForegroundColor White
    Write-Host "   2. File → Open → Выберите папку cinetamica" -ForegroundColor White
    Write-Host "   3. Откройте: src/main/java/com/cinetamica/CinetamicaApplication.java" -ForegroundColor White
    Write-Host "   4. Нажмите зеленую кнопку ▶️ для запуска" -ForegroundColor White
    Write-Host "   5. Откройте браузер: http://localhost:8080" -ForegroundColor White
    Write-Host ""
    Write-Host "📥 Или установите Maven:" -ForegroundColor White
    Write-Host "   https://maven.apache.org/download.cgi" -ForegroundColor Cyan
    Write-Host ""
    
    # Попробовать найти IntelliJ IDEA
    Write-Host "🔍 Поиск IntelliJ IDEA..." -ForegroundColor Yellow
    
    $ideaPaths = @(
        "C:\Program Files\JetBrains\IntelliJ IDEA*\bin\idea64.exe",
        "C:\Program Files (x86)\JetBrains\IntelliJ IDEA*\bin\idea64.exe",
        "$env:LOCALAPPDATA\JetBrains\Toolbox\apps\IDEA-U\*\bin\idea64.exe"
    )
    
    $ideaFound = $false
    foreach ($path in $ideaPaths) {
        $idea = Get-Item $path -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($idea) {
            Write-Host "✅ IntelliJ IDEA найдена: $($idea.FullName)" -ForegroundColor Green
            Write-Host ""
            Write-Host "🚀 Открыть проект в IntelliJ IDEA? (Y/N)" -ForegroundColor Cyan
            $response = Read-Host
            
            if ($response -eq 'Y' -or $response -eq 'y' -or $response -eq 'д' -or $response -eq 'Д') {
                Write-Host "📂 Открываю проект..." -ForegroundColor Yellow
                Start-Process $idea.FullName -ArgumentList $PSScriptRoot
                Write-Host "✅ Проект открыт в IntelliJ IDEA!" -ForegroundColor Green
                Write-Host "   → Дождитесь загрузки зависимостей" -ForegroundColor White
                Write-Host "   → Найдите CinetamicaApplication.java" -ForegroundColor White
                Write-Host "   → Нажмите зеленую кнопку ▶️" -ForegroundColor White
            }
            $ideaFound = $true
            break
        }
    }
    
    if (-not $ideaFound) {
        Write-Host "⚠️  IntelliJ IDEA не найдена автоматически" -ForegroundColor Yellow
        Write-Host "   Откройте вручную и загрузите папку: $PSScriptRoot" -ForegroundColor White
    }
}

Write-Host ""
Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""















