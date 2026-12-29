# Production Monitoring Checklist

| Area | Check | Source | Alert when |
|------|-------|--------|------------|
| Availability | Application is up | `/actuator/health` checked every minute | 2 failed checks in a row |
| Availability | Unexpected restarts | `process.uptime` metric | Uptime resets outside a deploy |
| Latency | Response time | `http.server.requests` | p95 above 500 ms for 5 minutes |
| Latency | Slowest requests | `http.server.requests` max | Above 2 s |
| Errors | Server errors (5xx) | `http.server.requests` by status | Above 1% of requests for 5 minutes |
| Errors | Validation failures (4xx) | `http.server.requests` by status | Twice the usual rate |
| Errors | ERROR log lines | Application log | Any ERROR, page if more than 5 in 5 minutes |
| Resources | Heap memory | `jvm.memory.used` and `jvm.memory.max` | Above 85% for 10 minutes |
| Resources | CPU | `process.cpu.usage` | Above 80% for 10 minutes |
| Resources | Disk space for logs | `disk.free` | Below 15% free |
