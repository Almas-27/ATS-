# Smart ATS - Backend Startup Script (PowerShell)
# Loads environment variables from c:\ATS\.env if present.
# Uses JDK 24 (required for Java 21 target) and Maven 3.9.14 if installed.

$ErrorActionPreference = "Stop"

# Load .env file if it exists
$envFile = Join-Path $PSScriptRoot ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith("#") -and $line.Contains("=")) {
            $parts = $line.Split("=", 2)
            $key = $parts[0].Trim()
            $val = $parts[1].Trim()
            if ($val -and -not [Environment]::GetEnvironmentVariable($key, "Process")) {
                [Environment]::SetEnvironmentVariable($key, $val, "Process")
            }
        }
    }
    Write-Host "Loaded configuration from .env" -ForegroundColor Green
}

# Pick JDK 24 / 21 automatically (this machine's User JAVA_HOME points to JDK 17)
$jdk24 = "C:\Program Files\Java\jdk-24"
if (Test-Path $jdk24) {
    $env:JAVA_HOME = $jdk24
    $env:PATH = "$jdk24\bin;$env:PATH"
}

# Resolve Maven
$mvn = (Get-Command mvn -ErrorAction SilentlyContinue).Source
if (-not $mvn) {
    $fallbackMvn = "$env:USERPROFILE\.maven\maven-3.9.14\bin\mvn.cmd"
    if (Test-Path $fallbackMvn) {
        $mvn = $fallbackMvn
    } else {
        throw "Maven (mvn) not found on PATH or at $fallbackMvn"
    }
}

# Prompt for required secrets only if not already set in env / .env
if (-not $env:DB_USERNAME) {
    $env:DB_USERNAME = Read-Host "Enter MySQL username (e.g. root)"
}
if (-not $env:DB_PASSWORD) {
    $sec = Read-Host "Enter MySQL password" -AsSecureString
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
    )
}
if (-not $env:JWT_SECRET) {
    $bytes = New-Object byte[] 32
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
    Write-Host "Generated session JWT_SECRET (set JWT_SECRET in .env to persist across restarts)." -ForegroundColor Yellow
}

Write-Host "Starting Smart ATS Backend on http://localhost:8080 ..." -ForegroundColor Cyan
Set-Location (Join-Path $PSScriptRoot "backend")
& $mvn spring-boot:run
