<#
.SYNOPSIS
    Đồng bộ tọa độ GPS của Android Studio Emulator về vị trí thực tế tại Việt Nam (thay cho mặc định Googleplex).

.EXAMPLE
    .\scripts\set_emulator_location.ps1
    (Mặc định: ĐH Bách Khoa TP.HCM - Cơ sở 1, 268 Lý Thường Kiệt, Q.10)

.EXAMPLE
    .\scripts\set_emulator_location.ps1 -Preset bk_cs2
    (ĐH Bách Khoa TP.HCM - Cơ sở 2, Làng ĐH Thủ Đức / Dĩ An)

.EXAMPLE
    .\scripts\set_emulator_location.ps1 -Lat 10.7769 -Lon 106.7009
    (Đặt tọa độ tùy chỉnh)
#>
param(
    [ValidateSet("bk_cs1", "bk_cs2", "q1")]
    [string]$Preset = "bk_cs1",
    [double]$Lat = [double]::NaN,
    [double]$Lon = [double]::NaN,
    [string]$Serial = ""
)

$ErrorActionPreference = "Stop"

$presets = @{
    "bk_cs1" = @{ Name = "DH Bach Khoa TP.HCM - CS1 (268 Ly Thuong Kiet, Q.10)"; Lat = 10.7721095; Lon = 106.6578910 }
    "bk_cs2" = @{ Name = "DH Bach Khoa TP.HCM - CS2 (Lang DH Thu Duc / Di An)"; Lat = 10.8805585; Lon = 106.8053863 }
    "q1"     = @{ Name = "Trung tam Quan 1, TP.HCM"; Lat = 10.7772000; Lon = 106.7018000 }
}

if (-not [double]::IsNaN($Lat) -and -not [double]::IsNaN($Lon)) {
    $targetName = "Toa do tuy chinh"
    $targetLat = $Lat
    $targetLon = $Lon
} else {
    $selected = $presets[$Preset]
    $targetName = $selected.Name
    $targetLat = $selected.Lat
    $targetLon = $selected.Lon
}

# Tìm adb.exe
$adbPath = $null
$adbCmd = Get-Command adb -ErrorAction SilentlyContinue
if ($adbCmd) {
    $adbPath = $adbCmd.Source
} else {
    $candidates = @(
        "E:\SDK\platform-tools\adb.exe",
        "$env:ANDROID_HOME\platform-tools\adb.exe",
        "$env:ANDROID_SDK_ROOT\platform-tools\adb.exe",
        "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
    )
    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path $candidate)) {
            $adbPath = $candidate
            break
        }
    }
}

if (-not $adbPath) {
    Write-Error "Khong tim thay adb.exe. Hay kiem tra Android SDK (E:\SDK\platform-tools) hoac bien moi truong PATH."
    exit 1
}

# Kiểm tra thiết bị emulator đang chạy (ép kiểu mảng @() để tránh lỗi string indexing khi chỉ có 1 thiết bị)
$devicesOutput = & $adbPath devices
$emulatorLines = @($devicesOutput | Where-Object { $_ -match "^emulator-\d+\s+device$" })
if ($emulatorLines.Count -eq 0) {
    Write-Host "Chua co Android Emulator nao dang chay. Hay khoi dong Emulator trong Android Studio truoc." -ForegroundColor Yellow
    exit 1
}

$targetSerial = if ($Serial) { $Serial } else { ($emulatorLines[0] -split "\s+")[0] }

# Lưu ý: adb emu geo fix nhận <longitude> trước, <latitude> sau!
$lonStr = $targetLon.ToString("F6", [System.Globalization.CultureInfo]::InvariantCulture)
$latStr = $targetLat.ToString("F6", [System.Globalization.CultureInfo]::InvariantCulture)

Write-Host "Dang dat toa do GPS cho $targetSerial -> $targetName ($latStr, $lonStr)..." -ForegroundColor Cyan
& $adbPath -s $targetSerial emu geo fix $lonStr $latStr
if ($LASTEXITCODE -ne 0) {
    Write-Error "Khong the gui lenh geo fix toi $targetSerial."
    exit $LASTEXITCODE
}

Write-Host "Hoan tat! Hay bam nut dinh vi (icon ghim goc phai tren Ban do) trong app de cap nhat ngay." -ForegroundColor Green
