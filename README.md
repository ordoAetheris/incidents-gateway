# incidents-gateway

API Gateway with downstream service simulation. Routes /api/* to internal downstream endpoints.

## Quick Start
```bash
docker-compose up -d --build
./load.sh
open http://localhost:3000
```

## Architecture
- Gateway proxies /api/users, /api/orders, /api/products → downstream simulator
- /api/aggregate → calls all 3 downstream services
- /downstream/* — configurable simulator (latency, error rate)
