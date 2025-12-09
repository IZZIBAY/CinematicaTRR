# Correct fix for double-encoded UTF-8 files
$templatesPath = "src\main\resources\templates"

Write-Host "Fixing double-encoded HTML files (correct method)..." -ForegroundColor Green

Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    $file = $_.FullName
    Write-Host "Processing: $($_.Name)" -ForegroundColor Yellow
    
    try {
        # Read file as bytes
        $bytes = [System.IO.File]::ReadAllBytes($file)
        
        # The file contains UTF-8 text that was incorrectly interpreted as Windows-1251
        # So we need to:
        # 1. Read bytes as if they are Windows-1251 (to get the garbled text)
        # 2. Get the bytes of that garbled text
        # 3. Those bytes are actually the original UTF-8 text
        
        $win1251 = [System.Text.Encoding]::GetEncoding(1251)
        $utf8 = [System.Text.Encoding]::UTF8
        
        # Step 1: Interpret bytes as Windows-1251 (this gives us garbled text)
        $garbledText = $win1251.GetString($bytes)
        
        # Step 2: Get bytes of garbled text (these are the original UTF-8 bytes)
        $originalUtf8Bytes = $win1251.GetBytes($garbledText)
        
        # Step 3: Decode those bytes as UTF-8 to get the correct text
        $correctText = $utf8.GetString($originalUtf8Bytes)
        
        # Save as UTF-8 without BOM
        $utf8NoBom = New-Object System.Text.UTF8Encoding $false
        [System.IO.File]::WriteAllText($file, $correctText, $utf8NoBom)
        
        Write-Host "  Fixed: $($_.Name)" -ForegroundColor Green
    }
    catch {
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`nDone! All files processed." -ForegroundColor Green

