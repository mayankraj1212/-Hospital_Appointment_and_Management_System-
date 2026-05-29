$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$mvn  = "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.5\plugins\maven\lib\maven3\bin\mvn.cmd"

$services = @(
    "hams-discovery",
    "hams-auth",
    "hams-medical",
    "doctor-schedule-service",
    "profile-management-service",
    "appointment-scheduling-service",
    "notification-service",
    "hams-gateway"
)

foreach ($svc in $services) {
    Write-Host "Starting $svc..." -ForegroundColor Cyan
    Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/k", "title $svc && `"$mvn`" -pl $svc -am spring-boot:run" `
        -WorkingDirectory $root
    Start-Sleep -Seconds 8
}

Write-Host "All services launched. Watch Eureka at http://localhost:8761" -ForegroundColor Green
