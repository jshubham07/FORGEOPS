param(
    [Parameter(Mandatory = $true)]
    [ValidateSet('discovery-server', 'auth-service', 'asset-service', 'maintenance-service', 'api-gateway')]
    [string]$Service,

    [ValidateRange(1, 65535)]
    [int]$Port
)

$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot

$jarPaths = @{
    'discovery-server' = 'infrastructure/discovery-server/target/discovery-server-0.1.0-SNAPSHOT.jar'
    'auth-service' = 'auth-service/target/auth-service-0.1.0-SNAPSHOT.jar'
    'asset-service' = 'asset-service/target/asset-service-0.1.0-SNAPSHOT.jar'
    'maintenance-service' = 'maintenance-service/target/maintenance-service-0.1.0-SNAPSHOT.jar'
    'api-gateway' = 'infrastructure/api-gateway/target/api-gateway-0.1.0-SNAPSHOT.jar'
}

if ($Port -and $Service -ne 'asset-service')
{
    throw 'The -Port override is only supported for an additional Asset Service instance.'
}

$jarPath = Join-Path $projectRoot $jarPaths[$Service]
if (-not (Test-Path -LiteralPath $jarPath -PathType Leaf))
{
    throw "Application JAR not found: $jarPath. Build the project first with .\mvnw.cmd package."
}

if (-not (Get-Command java -ErrorAction SilentlyContinue))
{
    throw 'Java was not found on PATH. Install/configure JDK 25 before starting FORGEOPS.'
}

$arguments = @('-jar', $jarPath)
if ($Port)
{
    $arguments += "--server.port=$Port"
}

Write-Host "Starting $Service with the values hardcoded in application.yml. Keep this terminal open; press Ctrl+C to stop it."
& java @arguments
