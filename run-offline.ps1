$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker Desktop is required to start the local PostgreSQL database."
}

docker image inspect postgres:latest > $null 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "The postgres:latest image must already exist locally; load it before running this offline launcher."
}

$env:OPENMMO_DB_URL = "jdbc:postgresql://127.0.0.1:5432/mmo_db"
$env:OPENMMO_DB_USER = "openmmo"
$env:OPENMMO_DB_PASSWORD = "12345678"
$env:OPENMMO_REDIS_ENABLED = "false"

docker compose up -d db
if ($LASTEXITCODE -ne 0) {
    throw "Failed to start PostgreSQL. Check Docker Desktop and the local image cache."
}

$databaseReady = $false
$readyChecks = 0
for ($attempt = 0; $attempt -lt 60; $attempt++) {
    $result = docker compose exec -T db psql -U openmmo -d mmo_db -tAc `
        "SELECT to_regclass('public.account') IS NOT NULL AND to_regclass('public.character') IS NOT NULL AND to_regclass('public.death_save') IS NOT NULL" 2> $null
    if ($LASTEXITCODE -eq 0 -and $result.Trim() -eq "t") {
        $readyChecks++
        if ($readyChecks -ge 3) {
            $databaseReady = $true
            break
        }
    } else {
        $readyChecks = 0
    }
    Start-Sleep -Seconds 2
}
if (-not $databaseReady) {
    throw "PostgreSQL schema did not become ready within 120 seconds."
}

Start-Process -FilePath $env:ComSpec -ArgumentList @("/k", ".\gradlew.bat --offline :server.login:run") -WorkingDirectory $root

$loginReady = $false
for ($attempt = 0; $attempt -lt 60; $attempt++) {
    if (Test-NetConnection -ComputerName "127.0.0.1" -Port 2106 -InformationLevel Quiet -WarningAction SilentlyContinue) {
        $loginReady = $true
        break
    }
    Start-Sleep -Seconds 2
}
if (-not $loginReady) {
    throw "Login server did not start listening on 127.0.0.1:2106 within 120 seconds; game server was not started."
}

Start-Process -FilePath $env:ComSpec -ArgumentList @("/k", ".\gradlew.bat --offline :server.game:run") -WorkingDirectory $root

Write-Host "Local login (:2106) and game (:7777) servers started. Default account: admin / admin."
Write-Host "PostgreSQL data persists in the openmmo-postgres-data Docker volume."
