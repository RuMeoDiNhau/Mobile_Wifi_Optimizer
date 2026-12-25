# Wi-Fi Location Optimizer API

Node.js 24 serves advice for a measured score and collects optional aggregate benchmark events. The phone computes the score locally. When the backend URL is missing or a request fails, the Android screen continues to show the local result.

## Run and check the service

From the repository root:

```powershell
node --test backend/server.test.mjs
$env:WLO_DATA_FILE = Join-Path (Get-Location) 'backend/data/events.json'
node backend/server.mjs
```

Default address is `http://127.0.0.1:8080`. Set a long random `WLO_METRICS_TOKEN` in the server environment or secret store to enable monitoring reads.

| Method and route | Input and result |
| --- | --- |
| GET `/health` | Returns API version 1 and service status. |
| GET `/v1/advice?category=GAMING&score=75` | Accepts integer score 0–100 and `GAMING`, `STUDY_DOWNLOAD` or `VIDEO_CALL`. Returns a Vietnamese advice string and revision. |
| POST `/v1/events` | JSON with only `event` and `category`. Accepts `started`, `completed`, `degraded`, `failed` or `cancelled`. Returns HTTP 204 when the day counter is saved. |
| GET `/v1/summary` | Aggregates for the last 30 UTC calendar days, including today. Requires a bearer token. |
| GET `/metrics` | Prometheus gauges for the current UTC day, labeled by event and category. Requires a bearer token. |

## Deploy and verify

Deploy `backend/Dockerfile` on a host with HTTPS, a single process/replica, a persistent writable volume at `/srv/wlo/data`, and an injected metrics token. The container listens on port 8080. If using a different container root, point `WLO_DATA_FILE` at the persistent volume. Ensure the unprivileged container user can write to it. For direct Docker use, build with `docker build -t wlo-api backend` and attach the volume and environment at runtime. Configure the provider or reverse proxy to terminate TLS. Verify externally that `/health` and `/v1/advice` respond and anonymous metrics requests receive 401.

Set the public URL as repository variable `WLO_BACKEND_URL` before running **Build signed APK**. For Android Studio builds supply `-PwloBackendUrl=https://YOUR_HOST` or set `wloBackendUrl` in the developer's untracked Gradle properties.

## Capture monitoring evidence

Copy the Prometheus scrape job in `monitoring/prometheus.yml` into the deployed Prometheus configuration, set the actual HTTPS host, and mount the token from a protected file at the configured path. Keep the Prometheus dashboard private. Verify `up{job="wifi-optimizer"}` is 1. Use `sum by (category) (wlo_benchmark_events_today{event="started"})` for interactions. Use the authorized daily summary for a multi-day trial window because the displayed gauge resets each UTC midnight.

Compare failed plus degraded events against all received terminal events. Show cancelled counts separately. The client only sends events when the user has opted in. Metric delivery is best effort, the dataset excludes offline events, and the unauthenticated write endpoint is subject to aggregate request limiting but can still be skewed by outside traffic. Never equate these counts with unique users or crash rates. App events carry no network identifiers, device IDs, addresses or coordinates. Apply the hosting provider's own access-log and retention controls.
