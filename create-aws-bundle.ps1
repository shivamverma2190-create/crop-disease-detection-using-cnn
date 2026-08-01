# PowerShell script to bundle production deployment artifacts for AWS EC2 Micro Tier
$ErrorActionPreference = "Stop"

Write-Host "Bundling Crop Disease Detection AWS EC2 Package..." -ForegroundColor Cyan

$targetJar = "target\CropDiseaseDetection-1.0-SNAPSHOT.jar"
$modelZip = "crop_disease_model.zip"
$deployScript = "deploy-ec2.sh"
$outputZip = "aws-ec2-deploy.zip"

if (Test-Path $outputZip) {
    Remove-Item $outputZip -Force -ErrorAction SilentlyContinue
}

# Use fast native tar if available in Windows (prevents PowerShell Compress-Archive memory hangs)
if (Get-Command tar.exe -ErrorAction SilentlyContinue) {
    tar.exe -a -cf $outputZip $targetJar $modelZip $deployScript
} else {
    Compress-Archive -Path $targetJar, $modelZip, $deployScript -DestinationPath $outputZip -Force
}

Write-Host "SUCCESS: AWS EC2 micro-tier bundle created at aws-ec2-deploy.zip" -ForegroundColor Green
