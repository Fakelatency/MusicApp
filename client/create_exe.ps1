# Script to build .exe for Music App

Write-Host "Building Project..."
mvn clean package dependency:copy-dependencies

if ($LASTEXITCODE -ne 0) {
    Write-Host "Maven build failed."
    exit 1
}

Write-Host "Creating Executable with jpackage..."

# Define paths
$TARGET_DIR = "target"
$DEPS_DIR = "$TARGET_DIR\dependency"
$MAIN_JAR = "$TARGET_DIR\music-client-1.0-SNAPSHOT.jar"
$OUTPUT_DIR = "$TARGET_DIR\installer"
$APP_NAME = "MusicApp"
$MAIN_MODULE = "com.example.musicapp.client/com.example.musicapp.client.App"

# Ensure output directory exists and is clean
if (Test-Path $OUTPUT_DIR) {
    Remove-Item -Recurse -Force $OUTPUT_DIR
}
New-Item -ItemType Directory -Force -Path $OUTPUT_DIR | Out-Null

# Run jpackage
jpackage `
  --type app-image `
  --dest $OUTPUT_DIR `
  --name $APP_NAME `
  --module-path "$DEPS_DIR;$MAIN_JAR" `
  --module $MAIN_MODULE `
  --temp "$TARGET_DIR\jpackage-temp"

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build Successful!"
    Write-Host "Executable located at: $OUTPUT_DIR\$APP_NAME\$APP_NAME.exe"
} else {
    Write-Host "jpackage failed."
    exit 1
}
