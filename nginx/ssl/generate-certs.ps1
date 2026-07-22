$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
if ([string]::IsNullOrEmpty($scriptDir)) {
    $scriptDir = Get-Location
}
$sslDir = Join-Path $scriptDir ""
if (!(Test-Path $sslDir)) {
    New-Item -ItemType Directory -Path $sslDir -Force
}

$crtPath = Join-Path $sslDir "nginx.crt"
$keyPath = Join-Path $sslDir "nginx.key"

Write-Host "Generating self-signed SSL certificate for localhost at $sslDir..."
openssl req -x509 -nodes -days 365 -newkey rsa:2048 -keyout $keyPath -out $crtPath -subj "/CN=localhost"

if (Test-Path $crtPath) {
    Write-Host "SSL certificates generated successfully!"
} else {
    Write-Error "Failed to generate SSL certificates. Please verify openssl is installed and in your PATH."
}
