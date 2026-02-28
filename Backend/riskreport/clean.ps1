# Windows-safe clean script for Maven projects in OneDrive/AV environments
# Deletes the Maven target folder with retries to avoid transient file locks.

$ErrorActionPreference = 'SilentlyContinue'

$target = Join-Path $PSScriptRoot 'target'

function Remove-WithRetry([string]$path, [int]$retries = 10, [int]$sleepMs = 300) {
    for ($i = 1; $i -le $retries; $i++) {
        if (-not (Test-Path -LiteralPath $path)) { return $true }

        # Clear attributes (R/S/H) that may block deletes
        cmd /c "attrib -R -S -H `"$path`" /S /D" | Out-Null

        try {
            Remove-Item -LiteralPath $path -Recurse -Force -ErrorAction Stop
        } catch {
            # ignore and retry
        }

        Start-Sleep -Milliseconds $sleepMs
    }

    return -not (Test-Path -LiteralPath $path)
}

function Show-Remaining([string]$path, [int]$max = 50) {
    if (-not (Test-Path -LiteralPath $path)) { return }
    Write-Host "Remaining items under $path:" -ForegroundColor Yellow
    try {
        Get-ChildItem -LiteralPath $path -Recurse -Force | Select-Object -First $max FullName,Length,LastWriteTime | Format-Table -AutoSize
    } catch {
        Write-Host "(Could not enumerate remaining items.)" -ForegroundColor Yellow
    }
}

# Best-effort: stop Maven/Java processes that may keep file locks (IDE builds, test forks)
# We don't kill IntelliJ here, but we do clean up obvious build forks.
Get-Process -ErrorAction SilentlyContinue | Where-Object {
    $_.ProcessName -in @('java','mvn','mvnw','surefirebooter')
} | ForEach-Object {
    # Don't hard-kill; just print info for the user.
    # If you want auto-kill, we can make it an option.
    # Write-Host "Process running: $($_.ProcessName) (Id=$($_.Id))" -ForegroundColor DarkYellow
} | Out-Null

if (Test-Path -LiteralPath $target) {
    $ok = Remove-WithRetry -path $target -retries 20 -sleepMs 500
    if (-not $ok) {
        Show-Remaining -path $target -max 50
        Write-Host ""
        Write-Host "WARNING: Could not fully delete $target." -ForegroundColor Yellow
        Write-Host "This is almost always due to a Windows file lock (IntelliJ indexing/build, OneDrive sync, or antivirus)." -ForegroundColor Yellow
        Write-Host "Try: (1) Stop the running Spring Boot app, (2) close IntelliJ, (3) pause OneDrive sync, then re-run clean.ps1." -ForegroundColor Yellow
        exit 2
    }
}

Write-Host "Cleaned: $target" -ForegroundColor Green
