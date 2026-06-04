$urls = @(
    "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-api/5.10.2/junit-jupiter-api-5.10.2.jar",
    "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-engine/5.10.2/junit-jupiter-engine-5.10.2.jar",
    "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-commons/1.10.2/junit-platform-commons-1.10.2.jar",
    "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-engine/1.10.2/junit-platform-engine-1.10.2.jar",
    "https://repo1.maven.org/maven2/org/opentest4j/opentest4j/1.3.0/opentest4j-1.3.0.jar",
    "https://repo1.maven.org/maven2/org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.jar",
    "https://repo1.maven.org/maven2/org/testfx/testfx-core/4.0.18/testfx-core-4.0.18.jar",
    "https://repo1.maven.org/maven2/org/testfx/testfx-junit5/4.0.18/testfx-junit5-4.0.18.jar",
    "https://repo1.maven.org/maven2/org/hamcrest/hamcrest/2.2/hamcrest-2.2.jar",
    "https://repo1.maven.org/maven2/org/junit/jupiter/junit-jupiter-params/5.10.2/junit-jupiter-params-5.10.2.jar",
    "https://repo1.maven.org/maven2/org/junit/platform/junit-platform-launcher/1.10.2/junit-platform-launcher-1.10.2.jar"
)

# Ensure lib directory exists
if (-not (Test-Path "lib")) {
    New-Item -ItemType Directory -Path "lib"
}

foreach ($url in $urls) {
    $filename = Split-Path $url -Leaf
    $dest = "lib/$filename"
    if (-not (Test-Path $dest)) {
        Write-Host "Downloading $filename..."
        Invoke-WebRequest -Uri $url -OutFile $dest
    } else {
        Write-Host "$filename already exists."
    }
}
