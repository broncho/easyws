$ErrorActionPreference = "Stop"

$DeployRoot = Split-Path -Parent $PSScriptRoot
Set-Location $DeployRoot

if (-not (Test-Path ".env")) {
    Copy-Item ".env.example" ".env"
}

New-Item -ItemType Directory -Force -Path "data\redis\data" | Out-Null
docker compose up -d
if ($LASTEXITCODE -ne 0) {
    throw "docker compose up failed"
}

Write-Host "Cluster deploy started. Open http://localhost/"
