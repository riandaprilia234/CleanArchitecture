# Script Otomatis untuk Mempersiapkan Pengumpulan Tugas ke MyBrilian
# Format file: Project_Firebase_24410100014_Rianda.zip

$rootPath = $PSScriptRoot
$zipName = "Project_Firebase_24410100014_Rianda.zip"
$outputPath = Join-Path (Split-Path $rootPath -Parent) $zipName

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "  Mempersiapkan Arsip Pengumpulan: $zipName" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# Pastikan google-services.json ada di folder app
$googleServices = Join-Path $rootPath "app\google-services.json"
if (-not (Test-Path $googleServices)) {
    Write-Warning "File app\google-services.json tidak ditemukan! Pastikan Anda sudah mengunduhnya dari Firebase Console."
} else {
    Write-Host "[OK] app\google-services.json ditemukan." -ForegroundColor Green
}

# Hapus folder build dan cache sementara agar ukuran zip kecil
$foldersToClean = @(
    (Join-Path $rootPath ".gradle"),
    (Join-Path $rootPath "build"),
    (Join-Path $rootPath "app\build")
)

foreach ($folder in $foldersToClean) {
    if (Test-Path $folder) {
        Write-Host "Membersihkan folder build/cache: $folder ..." -ForegroundColor Yellow
        Remove-Item -Path $folder -Recurse -Force -ErrorAction SilentlyContinue
    }
}

# Kompresi folder proyek ke file .zip
if (Test-Path $outputPath) {
    Remove-Item -Path $outputPath -Force
}

Write-Host "Mengompresi proyek ke: $outputPath ..." -ForegroundColor Green
Compress-Archive -Path "$rootPath\*" -DestinationPath $outputPath -CompressionLevel Optimal

Write-Host "`nSELESAI! File siap diunggah ke MyBrilian:" -ForegroundColor Cyan
Write-Host "$outputPath" -ForegroundColor Yellow
