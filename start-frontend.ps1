# Smart ATS - Frontend Startup Script (PowerShell)
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "frontend")
Write-Host "Starting Smart ATS Frontend on http://localhost:5173 ..." -ForegroundColor Cyan
npm run dev
