# Fix encoding for all HTML files - Version 2
$templatesPath = "src\main\resources\templates"

Write-Host "Fixing HTML file encoding (v2)..." -ForegroundColor Green

Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    $file = $_.FullName
    Write-Host "Processing: $($_.Name)" -ForegroundColor Yellow
    
    try {
        # Read as Windows-1251 (where the garbled text is)
        $bytes = [System.IO.File]::ReadAllBytes($file)
        $win1251 = [System.Text.Encoding]::GetEncoding(1251)
        $text = $win1251.GetString($bytes)
        
        # Remove BOM if present
        if ($text.StartsWith([char]0xFEFF)) {
            $text = $text.Substring(1)
        }
        
        # Save as UTF-8 without BOM
        $utf8NoBom = New-Object System.Text.UTF8Encoding $false
        [System.IO.File]::WriteAllText($file, $text, $utf8NoBom)
        
        Write-Host "  Fixed: $($_.Name)" -ForegroundColor Green
    }
    catch {
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`nDone! All files processed." -ForegroundColor Green

