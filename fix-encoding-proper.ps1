$templatesPath = "src\main\resources\templates"
Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    $file = $_.FullName
    $bytes = [System.IO.File]::ReadAllBytes($file)
    $utf8 = [System.Text.Encoding]::UTF8
    $win1251 = [System.Text.Encoding]::GetEncoding(1251)
    
    # Algorithm: File contains UTF-8 bytes that were read as Windows-1251
    # So: read as UTF-8 -> get garbled -> encode garbled as Windows-1251 -> decode as UTF-8
    $garbled = $utf8.GetString($bytes)
    $correctBytes = $win1251.GetBytes($garbled)
    $correct = $utf8.GetString($correctBytes)
    
    $utf8NoBom = New-Object System.Text.UTF8Encoding $false
    [System.IO.File]::WriteAllText($file, $correct, $utf8NoBom)
    Write-Host "Fixed: $($_.Name)"
}

