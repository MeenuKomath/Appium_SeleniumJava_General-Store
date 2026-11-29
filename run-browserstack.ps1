# 1. Set BrowserStack Credentials (replace with your actual keys, or keep if already set globally)
$env:BROWSERSTACK_USERNAME = "meenukomath_FX8sl0"
$env:BROWSERSTACK_ACCESS_KEY = "NKBjeh4Bxo1L5rykAFyK"

# 2. Construct Upload URL safely
$bsHost = "api-cloud" + ".browserstack.com"
$bsUploadUrl = "https://" + $bsHost + "/app-automate/upload"

Write-Host "Uploading General-Store.apk to BrowserStack..." -ForegroundColor Cyan
$rawResponse = curl.exe -s -u "$($env:BROWSERSTACK_USERNAME):$($env:BROWSERSTACK_ACCESS_KEY)" `
  -X POST $bsUploadUrl `
  -F "file=@src/test/resources/apps/General-Store.apk"

# 3. Parse and validate App ID
try {
    $response = $rawResponse | ConvertFrom-Json
    $env:BROWSERSTACK_ANDROID_APP_ID = $response.app_url
} catch {
    Write-Host "Failed to parse JSON response: $rawResponse" -ForegroundColor Red
    exit 1
}

if ([string]::IsNullOrWhiteSpace($env:BROWSERSTACK_ANDROID_APP_ID)) {
    Write-Host "Upload failed! Raw response: $rawResponse" -ForegroundColor Red
    exit 1
}


Write-Host "Uploaded App ID: $env:BROWSERSTACK_ANDROID_APP_ID" -ForegroundColor Green

# 4. Run Maven Parallel TestNG Suite
Write-Host "Starting Maven parallel suite on BrowserStack..." -ForegroundColor Cyan
mvn clean test "-DrunMode=browserstack" "-DsuiteXmlFile=testng-browserstack.xml"

