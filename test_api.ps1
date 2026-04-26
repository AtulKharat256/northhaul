# Test NorthHaul API
Write-Host "=== Step 1: Login ===" -ForegroundColor Cyan
$loginBody = '{"email":"ops@northhaul.com","password":"root123"}'
try {
    $loginResp = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method POST -ContentType 'application/json' -Body $loginBody
    Write-Host "Login SUCCESS! Token: $($loginResp.accessToken.Substring(0,30))..."
    Write-Host "Role: $($loginResp.role)"
} catch {
    Write-Host "Login FAILED: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

Write-Host "`n=== Step 2: GET /api/shipments ===" -ForegroundColor Cyan
$headers = @{Authorization="Bearer $($loginResp.accessToken)"; 'Content-Type'='application/json'}
try {
    $getResp = Invoke-WebRequest -Uri 'http://localhost:8080/api/shipments' -Headers $headers -Method GET
    Write-Host "GET SUCCESS! Status: $($getResp.StatusCode)"
    Write-Host "Body: $($getResp.Content)"
} catch {
    Write-Host "GET FAILED! Status: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== Step 3: POST /api/shipments ===" -ForegroundColor Cyan
$shipmentBody = '{"clientId":1,"pickupLocation":"Mumbai","goodsType":"Electronics","priority":"NORMAL"}'
try {
    $postResp = Invoke-WebRequest -Uri 'http://localhost:8080/api/shipments' -Headers $headers -Method POST -Body $shipmentBody
    Write-Host "POST SUCCESS! Status: $($postResp.StatusCode)"
    Write-Host "Body: $($postResp.Content)"
} catch {
    Write-Host "POST FAILED! Status: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $reader.BaseStream.Position = 0
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody" -ForegroundColor Yellow
    }
}

Write-Host "`n=== Step 4: GET /api/shipments (after create) ===" -ForegroundColor Cyan
try {
    $getResp2 = Invoke-WebRequest -Uri 'http://localhost:8080/api/shipments' -Headers $headers -Method GET
    Write-Host "GET SUCCESS! Status: $($getResp2.StatusCode)"
    Write-Host "Body: $($getResp2.Content)"
} catch {
    Write-Host "GET FAILED! Status: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
}
