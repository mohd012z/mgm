# MGM staging backend
Source recovered directly from the deployed Cloudflare Worker on 2026-12-07.
Endpoint: https://mgm-rolls-staging.ifxhelper.workers.dev/api/rolls
Health: https://mgm-rolls-staging.ifxhelper.workers.dev/api/health
D1 schema was created and checked via Cloudflare API. Deployment ID: d75d1fb48f734800a51536f3cb80f7dc.
Set SYNC_TOKEN as a Cloudflare secret (minimum 32 characters). Do not commit the secret. Until configured, uploads return 503. Upload JSON arrays of 1–20 completed records. Use explicit source, integer d1/d2, total, nullable multiplier and confidence, unique id, session, positive seq and canonical UTC time with milliseconds.
No screenshots, external process memory or future roll logic. Do not deploy automatically.