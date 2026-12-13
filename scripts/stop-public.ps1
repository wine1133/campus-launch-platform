$root = Split-Path -Parent $PSScriptRoot
$runtimeDir = Join-Path $root '.runtime'

foreach ($name in @('watchdog', 'ssh', 'cloudflared', 'backend')) {
    $pidFile = Join-Path $runtimeDir "$name.pid"
    if (Test-Path $pidFile) {
        $processId = (Get-Content -Raw $pidFile).Trim()
        if ($processId) {
            Stop-Process -Id ([int]$processId) -Force -ErrorAction SilentlyContinue
            Write-Host "已停止 $name，PID: $processId"
        }
        Remove-Item -Path $pidFile -Force -ErrorAction SilentlyContinue
    }
}

Remove-Item -Path (Join-Path $runtimeDir 'public-url.txt') -Force -ErrorAction SilentlyContinue
Write-Host '公网预览已停止。MySQL 服务未被关闭。'
