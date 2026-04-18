# Gateway — Production Incidents

## Инциденты

| # | Ветка | Симптом | Сложность |
|---|-------|---------|-----------|
| 01 | `incident/01-retry-storm` | Downstream error → 3x traffic amplification → cascade | ★★★ |
| 02 | `incident/02-no-timeout` | Downstream hangs → all gateway threads blocked | ★★☆ |
| 03 | `incident/03-circuit-breaker-flap` | CB open/close every 10s, unstable | ★★★ |
| 04 | `incident/04-slow-endpoint-saturation` | One slow endpoint blocks all others | ★★☆ |
| 05 | `incident/05-death-spiral` | GC pause → timeout → retry → more GC → death | ★★★ |
| 06 | `incident/06-non-atomic-routing` | Race condition in routing table update | ★★★ |
