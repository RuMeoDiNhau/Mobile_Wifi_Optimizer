param(
    [Parameter(Mandatory = $true)]
    [string]$Token,
    [string]$BaseUrl = "https://wlo-api.onrender.com",
    [string]$OutFile = "report/evidence/monitoring_snapshot.md"
)

$utcNow = (Get-Date).ToUniversalTime().ToString("yyyy-MM-ddTHH:mm:ssZ")
$headers = @{ Authorization = "Bearer $Token" }

Write-Host "Fetching $BaseUrl/health ..."
$health = Invoke-RestMethod "$BaseUrl/health" -TimeoutSec 30 | ConvertTo-Json -Compress

Write-Host "Fetching $BaseUrl/v1/summary ..."
$summary = Invoke-RestMethod "$BaseUrl/v1/summary" -Headers $headers -TimeoutSec 30 | ConvertTo-Json -Depth 5

Write-Host "Fetching $BaseUrl/metrics ..."
$metrics = (Invoke-WebRequest "$BaseUrl/metrics" -Headers $headers -UseBasicParsing -TimeoutSec 30).Content.Trim()

$md = @"
# Ảnh chụp số liệu Monitoring thực tế (WLO Backend)

- **Endpoint:** ``$BaseUrl``
- **Thời điểm truy xuất (UTC):** ``$utcNow``
- **Health check:** ``$health``

## 1. Tổng hợp 30 ngày UTC (``GET /v1/summary``)

````json
$summary
````

## 2. Dữ liệu Prometheus ngày hiện tại (``GET /metrics``)

````text
$metrics
````
"@

Set-Content -Path $OutFile -Value $md -Encoding UTF8
Write-Host "Saved monitoring snapshot to $OutFile at $utcNow"
