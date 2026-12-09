# Smoke test of the /api/transport-modes endpoints.
# Usage (app and database must be running):
#   powershell -ExecutionPolicy Bypass -File testing\test-transport-modes.ps1
# Optional: pass another base URL as first argument.

param([string]$BaseUrl = "http://localhost:8080")

$url = "$BaseUrl/api/transport-modes"
$tmp = Join-Path $env:TEMP "s3c-test-body.json"
$passed = 0
$failed = 0

# Sends one request with curl.exe and returns the HTTP status and the body.
function Send-Request {
    param([string]$Method, [string]$Uri, [string]$Body)
    $curlArgs = @("-s", "-o", "$tmp.out", "-w", "%{http_code}", "-X", $Method, $Uri)
    if ($Body) {
        Set-Content -Path $tmp -Value $Body -Encoding ascii -NoNewline
        $curlArgs += @("-H", "Content-Type: application/json", "--data-binary", "@$tmp")
    }
    $status = [int](& curl.exe @curlArgs)
    $content = Get-Content -Path "$tmp.out" -Raw -ErrorAction SilentlyContinue
    return [pscustomobject]@{ Status = $status; Body = $content }
}

function Assert-Status {
    param([string]$Name, $Response, [int]$Expected)
    if ($Response.Status -eq $Expected) {
        Write-Host "[PASS] $Name -> $($Response.Status)" -ForegroundColor Green
        $script:passed++
    } else {
        Write-Host "[FAIL] $Name -> got $($Response.Status), expected $Expected" -ForegroundColor Red
        Write-Host "       body: $($Response.Body)"
        $script:failed++
    }
}

function Assert-Contains {
    param([string]$Name, $Response, [string]$Text)
    if ($Response.Body -like "*$Text*") {
        Write-Host "[PASS] $Name contains '$Text'" -ForegroundColor Green
        $script:passed++
    } else {
        Write-Host "[FAIL] $Name should contain '$Text'" -ForegroundColor Red
        Write-Host "       body: $($Response.Body)"
        $script:failed++
    }
}

Write-Host "Testing $url`n"

# --- Create and read ---
$r = Send-Request POST $url '{"transportType":"REFRIGERATED_TRUCK","coldChain":true}'
Assert-Status "POST valid mode" $r 201
$id = ($r.Body | ConvertFrom-Json).id
Write-Host "       created id = $id"

Assert-Status "GET list" (Send-Request GET $url) 200
$r = Send-Request GET "$url/$id"
Assert-Status "GET by id" $r 200
Assert-Contains "GET by id" $r "REFRIGERATED_TRUCK"

# --- Update ---
$r = Send-Request PUT "$url/$id" '{"transportType":"COURIER","coldChain":false}'
Assert-Status "PUT valid" $r 200
$r = Send-Request GET "$url/$id"
Assert-Contains "GET after PUT" $r "COURIER"

# --- Errors ---
$r = Send-Request POST $url '{"coldChain":true}'
Assert-Status "POST missing transportType" $r 400
Assert-Contains "POST missing transportType" $r "Validation failed"

Assert-Status "POST unknown enum value" (Send-Request POST $url '{"transportType":"BATEAU","coldChain":false}') 400
Assert-Status "POST broken JSON" (Send-Request POST $url '{"transportType":') 400
Assert-Status "GET unknown id" (Send-Request GET "$url/999999") 404
Assert-Status "PUT unknown id" (Send-Request PUT "$url/999999" '{"transportType":"COURIER","coldChain":false}') 404
Assert-Status "PUT missing transportType" (Send-Request PUT "$url/$id" '{"coldChain":true}') 400
Assert-Status "DELETE not allowed" (Send-Request DELETE $url) 405
Assert-Status "Unknown URL" (Send-Request GET "$BaseUrl/api/nothing-here") 404

# --- Result ---
Remove-Item "$tmp", "$tmp.out" -ErrorAction SilentlyContinue
Write-Host "`n$passed passed, $failed failed"
if ($failed -gt 0) { exit 1 }
