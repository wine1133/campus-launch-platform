$ErrorActionPreference = 'Continue'
$root = Split-Path -Parent $PSScriptRoot
$runtimeDir = Join-Path $root '.runtime'
$publicUrlFile = Join-Path $runtimeDir 'public-url.txt'
$logFile = Join-Path $runtimeDir 'watchdog.log'
$pagesDir = Join-Path $root '.gh-pages'
$startScript = Join-Path $PSScriptRoot 'start-public.ps1'

New-Item -ItemType Directory -Force -Path $runtimeDir | Out-Null

function Write-Log([string]$message) {
    $line = "[$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')] $message"
    Add-Content -Path $logFile -Value $line -Encoding UTF8
}

function Publish-ApiUrl([string]$publicUrl) {
    if (-not (Test-Path $pagesDir)) {
        Write-Log "未找到 .gh-pages，不更新 GitHub Pages 配置。"
        return
    }
    $config = "window.__CAMPUS_CONFIG__ = {`r`n  apiBase: '$publicUrl'`r`n}`r`n"
    Set-Content -Path (Join-Path $pagesDir 'config.js') -Value $config -Encoding UTF8
    Push-Location $pagesDir
    try {
        git add config.js 2>&1 | Out-Null
        git diff --cached --quiet
        if ($LASTEXITCODE -ne 0) {
            git commit -m 'deploy: refresh API tunnel' 2>&1 | Out-Null
            git push origin gh-pages 2>&1 | Out-Null
            Write-Log "GitHub Pages API 地址已更新：$publicUrl"
        }
    } finally {
        Pop-Location
    }
}

$lastUrl = ''
Write-Log '公网守护进程启动。'
while ($true) {
    try {
        $currentUrl = if (Test-Path $publicUrlFile) { (Get-Content -Raw $publicUrlFile).Trim() } else { '' }
        $healthy = $false
        if ($currentUrl) {
            try {
                $response = Invoke-RestMethod -Uri "$currentUrl/api/health" -TimeoutSec 20
                $healthy = $response.data.status -eq 'UP'
            } catch {
                $healthy = $false
            }
        }

        if (-not $healthy) {
            Write-Log '隧道不可用，正在重连。'
            & $startScript 2>&1 | ForEach-Object { Write-Log $_ }
            $currentUrl = if (Test-Path $publicUrlFile) { (Get-Content -Raw $publicUrlFile).Trim() } else { '' }
        }

        if ($currentUrl -and $currentUrl -ne $lastUrl) {
            Publish-ApiUrl $currentUrl
            $lastUrl = $currentUrl
            Write-Log "当前公网接口：$currentUrl"
        }
    } catch {
        Write-Log "守护循环异常：$($_.Exception.Message)"
    }
    Start-Sleep -Seconds 45
}
