#!/bin/bash
BASE_URL=${1:-http://localhost:8080}
DURATION=${2:-60}
CONCURRENCY=${3:-10}
echo "Gateway load test: $BASE_URL for ${DURATION}s with $CONCURRENCY workers"
END=$((SECONDS + DURATION))
for w in $(seq 1 $CONCURRENCY); do
  (while [ $SECONDS -lt $END ]; do
    ep=$((RANDOM % 4))
    case $ep in
      0) curl -s -o /dev/null "$BASE_URL/api/users/$((RANDOM % 100))" ;;
      1) curl -s -o /dev/null "$BASE_URL/api/orders/$((RANDOM % 100))" ;;
      2) curl -s -o /dev/null "$BASE_URL/api/products/$((RANDOM % 100))" ;;
      3) curl -s -o /dev/null "$BASE_URL/api/aggregate" ;;
    esac
    sleep 0.05
  done) &
done
while [ $SECONDS -lt $END ]; do echo "[$(date +%H:%M:%S)] running..."; sleep 5; done
wait
echo "Done"
