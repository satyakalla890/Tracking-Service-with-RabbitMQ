Write-Host "====================================================" -ForegroundColor Cyan
Write-Host "🚀 Starting Integration Test Flow (PowerShell)" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

# 1. Check Health of Services
Write-Host "`n🔍 Checking Service Health..."
try {
    $producerHealth = Invoke-WebRequest -Uri "http://localhost:8000/health" -UseBasicParsing -ErrorAction SilentlyContinue
    if ($producerHealth.StatusCode -eq 200) {
        Write-Host "✅ Producer Service is UP" -ForegroundColor Green
    } else {
        Write-Host "❌ Producer Service is DOWN (Status: $($producerHealth.StatusCode))" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ Producer Service is UNREACHABLE" -ForegroundColor Red
    exit 1
}

try {
    $consumerHealth = Invoke-WebRequest -Uri "http://localhost:8001/health" -UseBasicParsing -ErrorAction SilentlyContinue
    if ($consumerHealth.StatusCode -eq 200) {
        Write-Host "✅ Consumer Service is UP" -ForegroundColor Green
    } else {
        Write-Host "❌ Consumer Service is DOWN (Status: $($consumerHealth.StatusCode))" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ Consumer Service is UNREACHABLE" -ForegroundColor Red
    exit 1
}

# 2. Get initial count from DB
Write-Host "`n📊 Fetching initial record count from Database..."
$initialCountStr = docker-compose exec -T db psql -U postgres -d user_activity_db -t -c "SELECT count(*) FROM user_activities;"
$initialCount = [int]$initialCountStr.Trim()
Write-Host "Initial Count: $initialCount"

# 3. Send a Track Event
Write-Host "`n📤 Sending test event to Producer..."
$body = @{
    user_id = 999
    event_type = "test_event"
    timestamp = (Get-Date -Format "yyyy-MM-ddTHH:mm:ss")
    metadata = @{ source = "automated_test_ps"; detail = "verification" }
} | ConvertTo-Json

$response = Invoke-RestMethod -Method Post -Uri "http://localhost:8000/api/v1/events/track" -ContentType "application/json" -Body $body
Write-Host "Producer Response: $response"

# 4. Wait for processing
Write-Host "`n⏳ Waiting 5 seconds for asynchronous processing..."
Start-Sleep -Seconds 5

# 5. Verify record in DB
Write-Host "`n📊 Fetching final record count from Database..."
$finalCountStr = docker-compose exec -T db psql -U postgres -d user_activity_db -t -c "SELECT count(*) FROM user_activities;"
$finalCount = [int]$finalCountStr.Trim()
Write-Host "Final Count: $finalCount"

if ($finalCount -gt $initialCount) {
    Write-Host "`n✨ SUCCESS: Record persisted in Database!" -ForegroundColor Green
    
    Write-Host "`n📝 Latest Record Details:"
    docker-compose exec -T db psql -U postgres -d user_activity_db -c "SELECT * FROM user_activities WHERE user_id = 999 ORDER BY id DESC LIMIT 1;"
} else {
    Write-Host "`n❌ FAILURE: Record was not persisted in Database." -ForegroundColor Red
    exit 1
}

Write-Host "`n====================================================" -ForegroundColor Cyan
Write-Host "🎯 Test Flow Completed Successfully" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan
