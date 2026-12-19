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
Copy-Item (Join-Path $ExamplesRoot "easyws-client-example\logo.png") $client -Force
Copy-Item (Join-Path $ExamplesRoot "easyws-client-example\favicon.png") $client -Force

$npm = Get-Command npm -ErrorAction SilentlyContinue
if (-not $npm) {
    throw "npm not found. Install Node.js 18 or later to build the documentation site."
}

$siteRoot = Join-Path $RepoRoot "site"
Set-Location $siteRoot
if (Test-Path (Join-Path $siteRoot "package-lock.json")) {
    npm ci
} else {
    npm install
}
if ($LASTEXITCODE -ne 0) {
    throw "Documentation site dependency install failed"
}
npm run build
if ($LASTEXITCODE -ne 0) {
    throw "Documentation site build failed"
}

$siteDist = Join-Path $siteRoot "docs\.vuepress\dist"
if (-not (Test-Path (Join-Path $siteDist "index.html"))) {
    throw "Documentation site build output not found"
}

$siteOut = Join-Path $DeployRoot "site"
if (Test-Path $siteOut) {
    Remove-Item $siteOut -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $siteOut | Out-Null
Copy-Item (Join-Path $siteDist "*") $siteOut -Recurse -Force

Write-Host "Packaged server JAR, client static files and documentation site into $DeployRoot"
