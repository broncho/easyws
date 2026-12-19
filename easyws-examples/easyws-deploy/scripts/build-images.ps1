$ErrorActionPreference = "Stop"

$DeployRoot = Split-Path -Parent $PSScriptRoot
Set-Location $DeployRoot

if (-not (Test-Path (Join-Path $DeployRoot "dist\easyws-server-example.jar"))) {
    throw "Missing dist/easyws-server-example.jar. Run package.ps1 first."
}
if (-not (Test-Path (Join-Path $DeployRoot "client\index.html"))) {
    throw "Missing client static files. Run package.ps1 first."
}
if (-not (Test-Path (Join-Path $DeployRoot "site\index.html"))) {
    throw "Missing documentation site files. Run package.ps1 first."
}

docker build -f docker/server/Dockerfile -t easyws-server-example:local .
if ($LASTEXITCODE -ne 0) {
    throw "Server image build failed"
}

docker build -f docker/nginx/Dockerfile -t easyws-nginx:local .
if ($LASTEXITCODE -ne 0) {
    throw "Nginx image build failed"
}

Write-Host "Built easyws-server-example:local and easyws-nginx:local"
