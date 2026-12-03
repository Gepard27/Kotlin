$headers = @{
    Authorization = 'Bearer change-me-admin-key'
    'Content-Type' = 'application/json'
}
$suffix = [guid]::NewGuid().ToString().Substring(0, 8)
$equipment = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/equipment' -Headers $headers -Body (@{
    inventoryNumber = "SMOKE-$suffix"
    name = 'Smoke laptop'
    category = 'Laptop'
    location = 'Room 1'
} | ConvertTo-Json)
$start = (Get-Date).ToUniversalTime().AddDays(2).ToString('o')
$end = (Get-Date).ToUniversalTime().AddDays(2).AddHours(2).ToString('o')
$request = @{
    equipmentId = $equipment.id
    startsAt = $start
    endsAt = $end
    purpose = 'Smoke test'
}
$first = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/bookings' -Headers $headers -Body ($request | ConvertTo-Json)
$second = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/bookings' -Headers $headers -Body ($request | ConvertTo-Json)
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/bookings/$($first.id)/approve" -Headers $headers | Out-Null
try {
    Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/bookings/$($second.id)/approve" -Headers $headers | Out-Null
    throw 'Expected HTTP 409 was not returned'
} catch {
    if ([int]$_.Exception.Response.StatusCode -ne 409) {
        throw
    }
}
Write-Output 'Smoke test passed: gRPC availability and booking conflict are working.'
