$templatesPath = "src\main\resources\templates"
$utf8 = [System.Text.Encoding]::UTF8
$win1251 = [System.Text.Encoding]::GetEncoding(1251)
$utf8NoBom = New-Object System.Text.UTF8Encoding $false

Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    $file = $_.FullName
    Write-Host "Processing: $($_.Name)"
    
    $bytes = [System.IO.File]::ReadAllBytes($file)
    
    # Read as UTF-8 to get garbled text
    $garbled = $utf8.GetString($bytes)
    
    # Encode garbled text as Windows-1251 to get correct UTF-8 bytes
    $correctBytes = $win1251.GetBytes($garbled)
    
    # Decode correct bytes as UTF-8 to get proper text
    $correct = $utf8.GetString($correctBytes)
    
    # Save as UTF-8 without BOM
    [System.IO.File]::WriteAllText($file, $correct, $utf8NoBom)
    Write-Host "  Fixed: $($_.Name)"
}

Write-Host "`nAll files fixed!"

