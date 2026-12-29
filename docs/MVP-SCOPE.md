# Merchant Portal MVP Scope

## Implemented
- Vue 3 + TypeScript + Vite dashboard.
- Spring Boot health and core API readiness checks.
- Server-side core API bearer credential configuration.
- HTTP Basic portal access; credentials are configured on the backend and held in browser memory only for the current page session.
- Payment lookup by known Payment ID, including Payment Intent details, current status, and persisted verification-attempt history.
- API key list, create, and revoke screens proxied through the backend.
- Newly created raw API keys are displayed once in component memory and are not persisted by the portal.
- Receipt lookup by UUID through `GET /api/v1/receipts/{receipt_id}`; ownership is enforced by the core API and requires `receipt:read`.
- Portable receipt verification through `POST /api/v1/receipts/verify`; the complete receipt JSON is submitted to the core API and its result is displayed without changing any status.

## Required runtime configuration
- `PORTAL_USERNAME`
- `PORTAL_PASSWORD` (strong unique value; required at runtime)
- `CLOUDCHAINPAY_API_BASE_URL`
- `CLOUDCHAINPAY_API_KEY`

Do not commit secrets. Do not expose the core API key in Vite variables or browser storage.

## Known limitations
- The core API has no payment collection/list endpoint; the portal supports lookup by known Payment ID, not a fabricated transaction table.
- Payment Intent creation is not yet exposed in the portal. The core API requires a protocol-conformant Intent, deterministic Payment ID and recipient commitments, exact profile references, RFC 8785 JCS hashing, and an Ed25519 signature. The merchant private signing key must remain under merchant control and must never be sent to or stored by the portal backend.
- Receipt lookup is restricted by the core API to the merchant owning the receipt. Missing receipt records return 404.
- Receipt verification is not a universal trust verdict. The current core API may return `INDETERMINATE`, including because issuer authority, merchant identity, candidate chain/asset profile eligibility, registry claims, or finality are not independently established.
- API key management requires the upstream key to have `api_key:manage`; the core API also gates this operation on merchant status. A pending/inactive merchant may receive 403.
- The core API currently requires merchant eligibility for merchant read and API key management; the portal does not bypass those checks.
- The portal uses one HTTP Basic operator account. Per-merchant user accounts, invitation flows, roles, password reset, secure persistent sessions, CSRF protection, and audit trails remain to be implemented before production exposure.
- Merchant identity and payment verification states must always come from the core API; the portal must not infer or promote them.
