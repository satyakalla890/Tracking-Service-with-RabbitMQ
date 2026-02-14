#!/bin/bash
# Test Script to send an event to the producer and check if it's processed

echo "Sending test event to Producer..."
curl -X POST http://localhost:8000/api/v1/events/track \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": 123,
    "event_type": "page_view",
    "timestamp": "2023-10-27T10:00:00",
    "metadata": {"page_url": "/products/item-xyz", "session_id": "abc123"}
  }'

echo -e "\n\nChecking Producer Health..."
curl http://localhost:8000/health

echo -e "\nChecking Consumer Health..."
curl http://localhost:8001/health

echo -e "\n\nTest completed. Please check the logs and database to verify persistence."
