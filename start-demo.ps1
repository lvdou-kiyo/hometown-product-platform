param(
    [string]$DbPassword = $env:DB_PASSWORD
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$uiDir = Join-Path $root 'hometown-market-ui'
$nodeDir = 'D:\codex\nodejs'
$cloudflared = 'D:\codex\.tools\cloudflared.exe'
$jar = Join-Path $root 'web\target\web-1.0.0.jar'

function Test-PortOpen([int]$port) {
    return [bool](Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue)
}

if (-not $DbPassword) {
    $DbPassword = Read-Host '请输入本机 MySQL root 密码'
}

if (-not (Test-PortOpen 8080)) {
    Write-Host '启动后端 8080 ...'
    $env:DB_PASSWORD = $DbPassword
    Start-Process -FilePath 'java' -ArgumentList '-jar', $jar -WorkingDirectory $root -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $root '.backend.out.log') `
        -RedirectStandardError (Join-Path $root '.backend.err.log')
}

if (-not (Test-PortOpen 5173)) {
    Write-Host '启动前端 5173 ...'
    $env:Path = "$nodeDir;$env:Path"
    Start-Process -FilePath (Join-Path $nodeDir 'npm.cmd') -ArgumentList 'run', 'dev' -WorkingDirectory $uiDir -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $uiDir '.vite.out.log') `
        -RedirectStandardError (Join-Path $uiDir '.vite.err.log')
}

$deadline = (Get-Date).AddSeconds(90)
while (-not (Test-PortOpen 8080) -or -not (Test-PortOpen 5173)) {
    if ((Get-Date) -gt $deadline) { throw '后端或前端在 90 秒内未启动，请查看 .backend.out.log 和 .vite.out.log' }
    Start-Sleep -Seconds 2
}
Write-Host '后端和前端已就绪。'

$tunnelOut = Join-Path $root '.tunnel.out.log'
$tunnelErr = Join-Path $root '.tunnel.err.log'
Start-Process -FilePath $cloudflared -ArgumentList 'tunnel', '--url', 'http://127.0.0.1:5173', '--no-autoupdate' -WindowStyle Hidden `
    -RedirectStandardOutput $tunnelOut -RedirectStandardError $tunnelErr

$url = $null
$deadline = (Get-Date).AddSeconds(60)
while (-not $url) {
    if ((Get-Date) -gt $deadline) { throw '未拿到公网地址，请查看 .tunnel.err.log' }
    Start-Sleep -Seconds 2
    if (Test-Path $tunnelErr) {
        $match = Select-String -Path $tunnelErr -Pattern 'https://[a-z0-9-]+\.trycloudflare\.com' | Select-Object -Last 1
        if ($match) { $url = $match.Matches[0].Value }
    }
}

$url | Set-Content -Path (Join-Path $root 'share-url.txt') -Encoding utf8
Write-Host ''
Write-Host '公网地址（手机或队友直接打开）：' -ForegroundColor Green
Write-Host $url -ForegroundColor Green
Write-Host ''
Write-Host '演示账号密码均为 123456：customer01 / seller01 / admin01'
