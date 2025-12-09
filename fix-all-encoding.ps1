$templatesPath = "src\main\resources\templates"
Get-ChildItem -Path $templatesPath -Recurse -Filter "*.html" | ForEach-Object {
    $file = $_.FullName
    $bytes = [System.IO.File]::ReadAllBytes($file)
    $utf8 = [System.Text.Encoding]::UTF8
    $win1251 = [System.Text.Encoding]::GetEncoding(1251)
    
    # Try triple decode
    $text1 = $utf8.GetString($bytes)
    if ($text1 -match 'Р[Р-Я]') {
        $text2 = $win1251.GetString($bytes)
        $bytes2 = $win1251.GetBytes($text2)
        $text3 = $utf8.GetString($bytes2)
        if ($text3 -match 'Р[Р-Я]') {
            $bytes3 = $win1251.GetBytes($text3)
            $final = $utf8.GetString($bytes3)
        } else {
            $final = $text3
        }
    } else {
        $final = $text1
    }
    
    $utf8NoBom = New-Object System.Text.UTF8Encoding $false
    [System.IO.File]::WriteAllText($file, $final, $utf8NoBom)
    Write-Host "Fixed: $($_.Name)"
}

