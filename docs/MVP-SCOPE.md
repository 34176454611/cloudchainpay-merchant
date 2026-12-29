# Merchant Portal MVP Scope

## Implemented
- Vue 3 + TypeScript + Vite dashboard.
- Spring Boot health and core API readiness checks.
- Server-side core API bearer credential configuration.
- HTTP Basic portal access; credentials are configured on the backend and held in browser memory only for the current page session.
- Payment lookup by payment ID through the existing core API.
- API key list, create, and revoke screens proxied through the backend.
- Newly created raw API keys are displayed once in component memory and are not persisted by the portal.
- Core API credentials never enter browser code.

## Required runtime configuration
- `PORTAL_USERNAME`
- `PORTAL_PASSWORD` (strong unique value; required at runtime)
- `CLOUDCHAINPAY_API_BASE_URL`
- `CLOUDCHAINPAY_API_KEY`

Do not commit secrets. Do not expose the core API key in Vite variables or browser storage.

## Known limitations
- The core API has no payment collection/list endpoint; the portal supports lookup by known payment ID, not a fabricated transaction table.
- API key management requires the upstream key to have `api_key:manage`; the core API also gates this operation on merchant status. A pending/inactive merchant may receive 403.
- The core API currently requires merchant eligibility for merchant read and API key management; the portal does not bypass those checks.
- The portal uses one HTTP Basic operator account. Per-merchant user accounts, invitation flows, roles, password reset, secure persistent sessions, CSRF protection, and audit trails remain to be implemented before production exposure.
- Merchant profile display is not yet wired because the existing API requires a merchant ID path and does not expose a self-profile endpoint.
- Merchant identity and payment verification states must always come from the core API; the portal must not infer or promote them.
