# Merchant Portal MVP Scope

## Implemented in this increment
- Vue 3 + TypeScript + Vite merchant dashboard.
- Spring Boot health and core API readiness checks.
- Server-side core API bearer credential configuration.
- Portal HTTP Basic authentication (credentials are configured on the backend; browser memory only).
- Payment lookup by payment ID through the existing core API.
- Payment lookup and status are proxied server-side; core API credentials are never sent to browser code.

## Required runtime configuration
- `PORTAL_USERNAME`
- `PORTAL_PASSWORD` (use a unique strong password)
- `CLOUDCHAINPAY_API_BASE_URL`
- `CLOUDCHAINPAY_API_KEY`

Do not commit secrets. Do not expose the core API key in Vite variables or browser storage.

## Known limitations
- The current core API does not expose a payment collection/list endpoint; this portal therefore supports lookup by known payment ID, not a fabricated transaction table.
- Interactive user/team management and API-key lifecycle UI are not yet implemented.
- Merchant identity and payment verification states must always come from the core API; the portal must not infer or promote them.
