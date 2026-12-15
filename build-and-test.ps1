param([string]$MavenSettings = $env:MAVEN_SETTINGS)
$ErrorActionPreference = 'Stop'
$repository = Join-Path $env:USERPROFILE '.m2\repository'
$modules = @('commons', 'eureka', 'driver', 'order', 'gateway')
foreach ($module in $modules) {
    Push-Location (Join-Path $PSScriptRoot $module)
    try {
        $mavenArgs = @('-Dmaven.repo.local=' + $repository)
        if ($MavenSettings) { $mavenArgs += @('-s', $MavenSettings) }
        if ($module -eq 'commons') { $mavenArgs += @('install') }
        else { $mavenArgs += @('verify') }
        & mvn @mavenArgs
        if ($LASTEXITCODE -ne 0) { throw "Maven failed for module $module with exit code $LASTEXITCODE" }
    }
    finally { Pop-Location }
}
Write-Host 'All modules compiled and all unit tests passed.'
