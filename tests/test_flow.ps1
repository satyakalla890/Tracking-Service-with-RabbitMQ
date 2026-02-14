Write-Host "====================================================" -ForegroundColor Cyan
Write-Host "Starting Integration Test Flow (PowerShell)" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

# Use 127.0.0.1 for better compatibility on Windows
$PRODUCER_URL = "http://127.0.0.1:8000"
$CONSUMER_URL = "http://127.0.0.1:8001"

# 1. Check Health of Services
Write-Host "`nChecking Service Health..."

function Check-Health {
    param($url, $name)
    try {
        # Try root /health first
        $resp = Invoke-WebRequest -Uri "$url/health" -UseBasicParsing -ErrorAction SilentlyContinue -TimeoutSec 5
        if ($resp.StatusCode -eq 200) {
            Write-Host "[OK] $name is UP" -ForegroundColor Green
            return $true
        }
        
        # Try alternative path for Producer
        if ($name -eq "Producer") {
            $resp = Invoke-WebRequest -Uri "$url/api/v1/events/health" -UseBasicParsing -ErrorAction SilentlyContinue -TimeoutSec 5
            if ($resp.StatusCode -eq 200) {
                Write-Host "[OK] $name is UP (legacy path)" -ForegroundColor Green
                return $true
            }
        }
        
        Write-Host "[ERROR] $name returned status $($resp.StatusCode)" -ForegroundColor Red
        return $false
    } catch {
        Write-Host "[ERROR] $name is UNREACHABLE at $url. Check if Docker container is Running." -ForegroundColor Red
        return $false
    }
}

if (-not (Check-Health $PRODUCER_URL "Producer")) { exit 1 }
if (-not (Check-Health $CONSUMER_URL "Consumer")) { exit 1 }

# Function to get count from DB safely
function Get-DBCount {
    $output = docker-compose exec -T db psql -U postgres -d user_activity_db -t -c "SELECT count(*) FROM user_activities;"
    # Filter out warnings and take the last non-empty line
    $cleanLine = $output | Where-Object { $_ -match '^\s*\d+\s*$' } | Select-Object -Last 1
    if ($null -eq $cleanLine) {
        return 0
    }
    return [int]$cleanLine.Trim()
}

# 2. Get initial count from DB
Write-Host "`nFetching initial record count from Database..."
$initialCount = Get-DBCount
Write-Host "Initial Count: $initialCount"

# 3. Send a Track Event
Write-Host "`nSending test event to Producer..."
$body = @{
    user_id = 999
    event_type = "test_event"
    timestamp = (Get-Date -Format "yyyy-MM-ddTHH:mm:ss")
    metadata = @{ source = "automated_test_ps"; detail = "verification" }
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Method Post -Uri "$PRODUCER_URL/api/v1/events/track" -ContentType "application/json" -Body $body
    Write-Host "Producer Response: $response"
} catch {
    Write-Host "[ERROR] Failed to send event to Producer: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# 4. Wait for processing
Write-Host "`nWaiting 5 seconds for asynchronous processing..."
Start-Sleep -Seconds 5

# 5. Verify record in DB
Write-Host "`nFetching final record count from Database..."
$finalCount = Get-DBCount
Write-Host "Final Count: $finalCount"

if ($finalCount -gt $initialCount) {
    Write-Host "`nSUCCESS: Record persisted in Database!" -ForegroundColor Green
    
    Write-Host "`nLatest Record Details:"
    docker-compose exec -T db psql -U postgres -d user_activity_db -c "SELECT * FROM user_activities WHERE user_id = 999 ORDER BY id DESC LIMIT 1;"
} else {
    Write-Host "`nFAILURE: Record was not persisted in Database. Check Consumer logs." -ForegroundColor Red
    exit 1
}

Write-Host "`n====================================================" -ForegroundColor Cyan
Write-Host "Test Flow Completed Successfully" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan
