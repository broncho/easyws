$ErrorActionPreference = "Stop"

$DeployRoot = Split-Path -Parent $PSScriptRoot
$RepoRoot = (Resolve-Path (Join-Path $DeployRoot "..\..")).Path
$ExamplesRoot = Join-Path $RepoRoot "easyws-examples"

Set-Location $RepoRoot
mvn -pl easyws-examples/easyws-server-example -am -DskipTests package
if ($LASTEXITCODE -ne 0) {
    throw "Maven package failed"
}

$jar = Get-ChildItem (Join-Path $ExamplesRoot "easyws-server-example\target\easyws-server-example-*.jar") |
    Where-Object { $_.Name -notlike "*.original" } |
    Select-Object -First 1
if (-not $jar) {
    throw "Server JAR not found"
}

$dist = Join-Path $DeployRoot "dist"
$client = Join-Path $DeployRoot "client"
New-Item -ItemType Directory -Force -Path $dist, $client | Out-Null
Copy-Item $jar.FullName (Join-Path $dist "easyws-server-example.jar") -Force
Copy-Item (Join-Path $ExamplesRoot "easyws-client-example\index.html") $client -Force
Copy-Item (Join-Path $ExamplesRoot "easyws-client-example\easyws.js") $client -Force
Copy-Item (Join-Path $ExamplesRoot "easyws-client-example\style.css") $client -Force

Write-Host "Packaged server JAR and client static files into $DeployRoot"
