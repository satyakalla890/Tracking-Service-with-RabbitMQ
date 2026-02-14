#!/bin/bash
# Comprehensive Test Script for Tracking Service

echo "===================================================="
echo "🚀 Starting Integration Test Flow"
echo "===================================================="

# 1. Check Health of Services
echo -e "\n🔍 Checking Service Health..."
PRODUCER_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8000/health)
CONSUMER_HEALTH=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8001/health)

if [ "$PRODUCER_HEALTH" == "200" ]; then
    echo "✅ Producer Service is UP"
else
    echo "❌ Producer Service is DOWN (Status: $PRODUCER_HEALTH)"
    exit 1
fi

if [ "$CONSUMER_HEALTH" == "200" ]; then
    echo "✅ Consumer Service is UP"
else
    echo "❌ Consumer Service is DOWN (Status: $CONSUMER_HEALTH)"
    exit 1
fi

# 2. Get initial count from DB
echo -e "\n📊 Fetching initial record count from Database..."
INITIAL_COUNT=$(docker-compose exec -T db psql -U postgres -d user_activity_db -t -c "SELECT count(*) FROM user_activities;" | xargs)
echo "Initial Count: $INITIAL_COUNT"

# 3. Send a Track Event
echo -e "\n📤 Sending test event to Producer..."
RESPONSE=$(curl -s -X POST http://localhost:8000/api/v1/events/track \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": 999,
    "event_type": "test_event",
    "timestamp": "2026-02-14T10:00:00",
    "metadata": {"source": "automated_test", "detail": "verification"}
  }')

echo "Producer Response: $RESPONSE"

# 4. Wait for processing
echo -e "\n⏳ Waiting 5 seconds for asynchronous processing..."
sleep 5

# 5. Verify record in DB
echo -e "\n📊 Fetching final record count from Database..."
FINAL_COUNT=$(docker-compose exec -T db psql -U postgres -d user_activity_db -t -c "SELECT count(*) FROM user_activities;" | xargs)
echo "Final Count: $FINAL_COUNT"

if [ "$FINAL_COUNT" -gt "$INITIAL_COUNT" ]; then
    echo -e "\n✨ SUCCESS: Record persisted in Database!"
    
    echo -e "\n📝 Latest Record Details:"
    docker-compose exec -T db psql -U postgres -d user_activity_db -c "SELECT * FROM user_activities WHERE user_id = 999 ORDER BY id DESC LIMIT 1;"
else
    echo -e "\n❌ FAILURE: Record was not persisted in Database."
    exit 1
fi

echo -e "\n===================================================="
echo "🎯 Test Flow Completed Successfully"
echo "===================================================="
