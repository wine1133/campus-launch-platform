param(
    [int]$Port = 8080
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $root 'backend'
$runtimeDir = Join-Path $root '.runtime'
$jar = Join-Path $backendDir 'target\campus-launch-1.0.0.jar'
$java = 'D:\java\jdk-17\bin\java.exe'
$publicUrlFile = Join-Path $runtimeDir 'public-url.txt'

New-Item -ItemType Directory -Force -Path $runtimeDir | Out-Null

if (-not (Test-Path $jar)) {
    throw "找不到后端 Jar：$jar。请先在 backend 目录执行 mvn -DskipTests package。"
}
if (-not (Test-Path $java)) {
    $java = (Get-Command java).Source
}

$listener = Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue
if (-not $listener) {
    $backendOut = Join-Path $runtimeDir 'backend.out.log'
    $backendErr = Join-Path $runtimeDir 'backend.err.log'
    $backendProcess = Start-Process -FilePath $java -ArgumentList @('-jar', $jar) -WorkingDirectory $backendDir -WindowStyle Hidden -RedirectStandardOutput $backendOut -RedirectStandardError $backendErr -PassThru
    $backendProcess.Id | Set-Content -Encoding UTF8 (Join-Path $runtimeDir 'backend.pid')
    Write-Host "Spring Boot 已启动，PID: $($backendProcess.Id)"
} else {
    Write-Host "端口 $Port 已有服务在运行。"
}

$healthy = $false
for ($i = 0; $i -lt 40; $i++) {
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:$Port/api/health" -TimeoutSec 2
        if ($response.code -eq 0) { $healthy = $true; break }
    } catch {
        Start-Sleep -Milliseconds 500
    }
}
if (-not $healthy) {
    throw "Spring Boot 未能通过健康检查，请查看 .runtime/backend.err.log"
}

$existingUrl = if (Test-Path $publicUrlFile) { (Get-Content -Raw $publicUrlFile).Trim() } else { '' }
if ($existingUrl) {
    try {
        $check = Invoke-WebRequest -Uri "$existingUrl/api/health" -UseBasicParsing -TimeoutSec 8
        if ($check.StatusCode -eq 200) {
            Write-Host "公网地址已在线：$existingUrl"
            exit 0
        }
    } catch {}
}

foreach ($pidName in @('ssh', 'cloudflared')) {
    $pidFile = Join-Path $runtimeDir "$pidName.pid"
    if (Test-Path $pidFile) {
        $oldPid = (Get-Content -Raw $pidFile).Trim()
        if ($oldPid) { Stop-Process -Id ([int]$oldPid) -Force -ErrorAction SilentlyContinue }
        Remove-Item -Path $pidFile -Force -ErrorAction SilentlyContinue
    }
}

$tunnelOut = Join-Path $runtimeDir 'localhost-run.out.log'
$tunnelErr = Join-Path $runtimeDir 'localhost-run.err.log'
Remove-Item -Path $tunnelOut, $tunnelErr -Force -ErrorAction SilentlyContinue

$sshArgs = @(
    '-T',
    '-o', 'StrictHostKeyChecking=no',
    '-o', 'ServerAliveInterval=30',
    '-o', 'ServerAliveCountMax=3',
    '-o', 'ExitOnForwardFailure=yes',
    '-R', "80:localhost:$Port",
    'nokey@localhost.run'
)
$tunnel = Start-Process -FilePath 'ssh' -ArgumentList $sshArgs -WindowStyle Hidden -RedirectStandardOutput $tunnelOut -RedirectStandardError $tunnelErr -PassThru
$tunnel.Id | Set-Content -Encoding UTF8 (Join-Path $runtimeDir 'ssh.pid')

$publicUrl = $null
for ($i = 0; $i -lt 80; $i++) {
    Start-Sleep -Milliseconds 500
    $logs = @()
    if (Test-Path $tunnelOut) { $logs += Get-Content -Raw $tunnelOut -ErrorAction SilentlyContinue }
    if (Test-Path $tunnelErr) { $logs += Get-Content -Raw $tunnelErr -ErrorAction SilentlyContinue }
    $match = [regex]::Match(($logs -join "`n"), 'https://[a-z0-9]+\.app\.lhr\.life')
    if ($match.Success) { $publicUrl = $match.Value; break }
}

if (-not $publicUrl) {
    throw "localhost.run 未生成公网地址，请查看 .runtime/localhost-run.err.log"
}

$publicUrl | Set-Content -Encoding UTF8 $publicUrlFile
Write-Host "公网地址：$publicUrl"
Write-Host "地址已写入：$publicUrlFile"
