@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $p='data/google-10000-english.txt'; if(Test-Path -LiteralPath $p){Write-Host 'Dataset already exists. Keeping it.'; exit 0}; $tmp=$p+'.tmp'; try { Invoke-WebRequest -UseBasicParsing -Uri 'https://raw.githubusercontent.com/first20hours/google-10000-english/master/google-10000-english.txt' -OutFile $tmp; $seen=@{}; foreach($line in (Get-Content -LiteralPath $tmp)){ $word=$line.Trim().ToLowerInvariant(); if($word -cmatch '^[a-z]+$'){$seen[$word]=1} }; if($seen.Count -ne 10000){throw 'Expected 10000 distinct English words.'}; Move-Item -LiteralPath $tmp -Destination $p; Write-Host 'Dataset downloaded successfully.' } catch {Write-Host $_.Exception.Message; exit 1} finally {if(Test-Path -LiteralPath $tmp){Remove-Item -LiteralPath $tmp}}"
if errorlevel 1 (
 echo Download failed. Copy the original google-10000-english.txt into data manually.
 pause
 exit /b 1
)
pause
