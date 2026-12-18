$ErrorActionPreference = "Stop"

$DeployRoot = Split-Path -Parent $PSScriptRoot
Set-Location $DeployRoot

docker compose down
if ($LASTEXITCODE -ne 0) {
    throw "docker compose down failed"
}

Write-Host "Cluster deploy stopped"
