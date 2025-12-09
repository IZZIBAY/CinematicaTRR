# Fix encoding for all HTML files
$templatesPath = "src\main\resources\templates"

Write-Host "Fixing HTML file encoding..." -ForegroundColor Green

Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    $file = $_.FullName
    Write-Host "Processing: $($_.Name)" -ForegroundColor Yellow
    
    try {
        $bytes = [System.IO.File]::ReadAllBytes($file)
        $encoding = [System.Text.Encoding]::GetEncoding('windows-1251')
        $utf8 = New-Object System.Text.UTF8Encoding $false
        $text = $encoding.GetString($bytes)
        $utf8Bytes = $utf8.GetBytes($text)
        [System.IO.File]::WriteAllBytes($file, $utf8Bytes)
        Write-Host "  Fixed: $($_.Name)" -ForegroundColor Green
    }
    catch {
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`nDone! All files processed." -ForegroundColor Green
