param(
    [string]$JadxDir = "$env:USERPROFILE\Downloads\hasil_jadx"
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$SrcJava = Join-Path $JadxDir "sources\id\fnatyx\musemulti"
$SrcRes = Join-Path $JadxDir "resources\res"
$SrcAssets = Join-Path $JadxDir "resources\assets"

$DstJava = Join-Path $ProjectRoot "app\src\main\java\id\fnatyx\musemulti"
$DstRes = Join-Path $ProjectRoot "app\src\main\res"
$DstAssets = Join-Path $ProjectRoot "app\src\main\assets"

if (-not (Test-Path $SrcJava)) {
    Write-Host "Folder hasil_jadx tidak ditemukan di: $JadxDir" -ForegroundColor Red
    Write-Host "Jalankan ulang dengan path yang benar, misal: .\rakit_proyek.ps1 -JadxDir 'D:\path\hasil_jadx'" -ForegroundColor Yellow
    exit 1
}

# File Java yang sudah diperbaiki dari error decompile JADX (JANGAN ditimpa)
$FixedFiles = @(
    "AppTheme.java",
    "BaseAccountActivity.java",
    "BottomNav.java",
    "BroadcastService.java",
    "MainActivity.java",
    "PremiumIntroActivity.java",
    "SesiTab.java",
    "SlotStore.java"
)

Write-Host "1. Menyalin file Java lain dari hasil_jadx..." -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path $DstJava | Out-Null
Get-ChildItem -Path $SrcJava -Filter "*.java" | ForEach-Object {
    $name = $_.Name
    if ($FixedFiles -contains $name) {
        Write-Host "   [SKIP - pakai versi perbaikan] $name" -ForegroundColor DarkGray
    } elseif ($name -like "*ExternalSyntheticLambda*" -or $name -eq "R.java" -or $name -eq "BuildConfig.java") {
        Write-Host "   [SKIP - file sintetik JADX] $name" -ForegroundColor DarkGray
    } else {
        Copy-Item $_.FullName -Destination (Join-Path $DstJava $name) -Force
    }
}

Write-Host "2. Menyalin assets (logo & 5 wallpaper bawaan)..." -ForegroundColor Cyan
if (Test-Path $SrcAssets) {
    New-Item -ItemType Directory -Force -Path $DstAssets | Out-Null
    Copy-Item -Path "$SrcAssets\*" -Destination $DstAssets -Recurse -Force
}

Write-Host "3. Menyalin ikon mipmap & audio raw..." -ForegroundColor Cyan
Get-ChildItem -Path $SrcRes -Directory | Where-Object { $_.Name -like "mipmap-*" -or $_.Name -eq "raw" } | ForEach-Object {
    $cleanName = $_.Name -replace "-v4$", ""
    $targetDir = Join-Path $DstRes $cleanName
    New-Item -ItemType Directory -Force -Path $targetDir | Out-Null
    Copy-Item -Path "$($_.FullName)\*" -Destination $targetDir -Recurse -Force
}

# Pastikan tidak ada public.xml sisa JADX yang bikin AAPT2 error
$publicXml = Join-Path $DstRes "values\public.xml"
if (Test-Path $publicXml) { Remove-Item $publicXml -Force }

$javaCount = (Get-ChildItem -Path $DstJava -Filter "*.java").Count
Write-Host "`nSELESAI! Total file Java: $javaCount" -ForegroundColor Green
Write-Host "Proyek siap di-build di Android Studio atau di-push ke GitHub (GitHub Actions otomatis build APK)." -ForegroundColor Green
