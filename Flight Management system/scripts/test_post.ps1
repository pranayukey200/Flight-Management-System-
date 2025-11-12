$body = @{
    flightNumber = 'TEST-999'
    origin = 'DEL'
    destination = 'MUM'
    departureTime = '2025-12-01T09:00'
    arrivalTime = '2025-12-01T11:00'
    seatsTotal = '50'
    price = '149.99'
}

try {
    $res = Invoke-RestMethod -Uri 'http://localhost:8080/api/flights' -Method Post -Body $body -ContentType 'application/x-www-form-urlencoded'
    Write-Host 'Response:' ($res | ConvertTo-Json -Compress)
} catch {
    Write-Host 'Error:' $_.Exception.Message
}
