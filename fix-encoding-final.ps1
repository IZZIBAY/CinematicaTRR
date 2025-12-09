# Fix double-encoded UTF-8 files
$templatesPath = "src\main\resources\templates"

Write-Host "Fixing double-encoded HTML files..." -ForegroundColor Green

function Fix-DoubleEncoding {
    param($filePath)
    
    $bytes = [System.IO.File]::ReadAllBytes($filePath)
    
    # Try to read as UTF-8 first (if it's double-encoded)
    $utf8 = [System.Text.Encoding]::UTF8
    $text = $utf8.GetString($bytes)
    
    # Check if it contains garbled text pattern
    if ($text -match 'Р[Р-Я]' -or $text -match 'С[С-Я]') {
        # It's double-encoded: UTF-8 text was saved as if it was Windows-1251
        # Read as Windows-1251 to get the original UTF-8 bytes
        $win1251 = [System.Text.Encoding]::GetEncoding(1251)
        $decoded = $win1251.GetString($bytes)
        
        # Now decode the decoded text as UTF-8 to get the actual text
        $utf8Bytes = $win1251.GetBytes($decoded)
        $actualText = $utf8.GetString($utf8Bytes)
        
        # Save as UTF-8 without BOM
        $utf8NoBom = New-Object System.Text.UTF8Encoding $false
        [System.IO.File]::WriteAllText($filePath, $actualText, $utf8NoBom)
        return $true
    }
    return $false
}

Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    Write-Host "Processing: $($_.Name)" -ForegroundColor Yellow
    if (Fix-DoubleEncoding $_.FullName) {
        Write-Host "  Fixed: $($_.Name)" -ForegroundColor Green
    } else {
        Write-Host "  Already OK: $($_.Name)" -ForegroundColor Gray
    }
}

Write-Host "`nDone!" -ForegroundColor Green

