# Merchant Portal MVP Scope

## Implemented
- Vue 3 + TypeScript + Vite dashboard.
- Spring Boot health and core API readiness checks.
- Server-side core API bearer credential configuration.
- HTTP Basic portal access; credentials are configured on the backend and held in browser memory only for the current page session.
- Payment lookup by payment ID through the existing core API.
- API key list, create, and revoke screens proxied through the backend.
- Newly created raw API keys are displayed once in component memory and are not persisted by the portal.
- Receipt lookup by UUID and portable receipt verification through the core API.
- Read-only merchant profile lookup through `GET /api/v1/merchants/{merchant_id}`; merchant ID is configured server-side using `CLOUDCHAINPAY_MERCHANT_ID`.

## Required runtime configuration
- `PORTAL_USERNAME`
- `PORTAL_PASSWORD` (strong unique value; required at runtime)
- `CLOUDCHAINPAY_API_BASE_URL`
- `CLOUDCHAINPAY_API_KEY`
- `CLOUDCHAINPAY_MERCHANT_ID` (exact merchant ID returned by the core API, e.g. `dns:merchant.example.com`)

Do not commit secrets. Do not expose the core API key in Vite variables or browser storage.

## Known limitations
- The core API has no payment collection/list endpoint; the portal supports lookup by known payment ID, not a fabricated transaction table.
- Receipt lookup is restricted by the core API to the merchant owning the receipt. Missing receipt records return 404.
- Receipt verification is not a universal trust verdict. The current core API may return `INDETERMINATE`; unresolved issuer trust, merchant identity, candidate chain/asset profile eligibility, registry claims, and finality are not represented as passed.
- Merchant profile lookup uses the explicit merchant ID environment variable because the API does not expose a self-profile route. The configured API key must have `merchant:read`; the core API also enforces its merchant status gates.
- API key management requires the upstream key to have `api_key:manage`; the core API also gates this operation on merchant status. A pending/inactive merchant may receive 403.
- The portal uses one HTTP Basic operator account. Per-merchant user accounts, invitation flows, roles, password reset, secure persistent sessions, CSRF protection, and audit trails remain to be implemented before production exposure.
- Merchant identity and payment verification states must always come from the core API; the portal must not infer or promote them.
