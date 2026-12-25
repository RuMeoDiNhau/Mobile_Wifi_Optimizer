# Ảnh chụp số liệu Monitoring thực tế (WLO Backend)

- **Endpoint:** `https://wlo-api.onrender.com`
- **Thời điểm truy xuất (UTC):** `2026-12-25T07:26:40Z`
- **Health check:** `{"status":"ok","api":1}`

## 1. Tổng hợp 30 ngày UTC (`GET /v1/summary`)

```json
{
    "days": {}
}
```

## 2. Dữ liệu Prometheus ngày hiện tại (`GET /metrics`)

```text
# HELP wlo_benchmark_events_today Benchmark events received for the current UTC day.
# TYPE wlo_benchmark_events_today gauge
wlo_benchmark_events_today{event="started",category="GAMING"} 0
wlo_benchmark_events_today{event="started",category="STUDY_DOWNLOAD"} 0
wlo_benchmark_events_today{event="started",category="VIDEO_CALL"} 0
wlo_benchmark_events_today{event="completed",category="GAMING"} 0
wlo_benchmark_events_today{event="completed",category="STUDY_DOWNLOAD"} 0
wlo_benchmark_events_today{event="completed",category="VIDEO_CALL"} 0
wlo_benchmark_events_today{event="degraded",category="GAMING"} 0
wlo_benchmark_events_today{event="degraded",category="STUDY_DOWNLOAD"} 0
wlo_benchmark_events_today{event="degraded",category="VIDEO_CALL"} 0
wlo_benchmark_events_today{event="failed",category="GAMING"} 0
wlo_benchmark_events_today{event="failed",category="STUDY_DOWNLOAD"} 0
wlo_benchmark_events_today{event="failed",category="VIDEO_CALL"} 0
wlo_benchmark_events_today{event="cancelled",category="GAMING"} 0
wlo_benchmark_events_today{event="cancelled",category="STUDY_DOWNLOAD"} 0
wlo_benchmark_events_today{event="cancelled",category="VIDEO_CALL"} 0
```
