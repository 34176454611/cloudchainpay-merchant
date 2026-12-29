# Merchant Portal MVP Scope

## Implemented
- Vue 3 + TypeScript + Vite dashboard.
- Spring Boot health and core API readiness checks.
- Server-side core API bearer credential configuration.
- HTTP Basic portal access; credentials are configured on the backend and held in browser memory only for the current page session.
- Merchant profile read-only proxy to `GET /api/v1/merchants/{merchant_id}`.
- Browser-side Payment Intent v0.1 builder for Ethereum Mainnet USDT and TRON Mainnet USDT candidate profiles.
- Deterministic CP-ENC-1 Payment ID and recipient commitment derivation, profile content hashes, JCS Intent hash, and Ed25519 signature envelope generated locally in the browser.
- Signed Intent submission through the backend to `POST /api/v1/payments/intents`; the backend never receives the private key.
- Payment lookup by known Payment ID, including Payment Intent details, current status, and persisted verification-attempt history.
- API key list, create, and revoke screens proxied through the core API.
- Newly created raw API keys are displayed once in component memory and are not persisted by the portal.
- Receipt lookup by UUID through `GET /api/v1/receipts/{receipt_id}`; ownership is enforced by the core API and requires `receipt:read`.
- Portable receipt verification through `POST /api/v1/receipts/verify`; the complete receipt JSON is submitted to the core API and its result is displayed without changing any status.

## Required runtime configuration
- `PORTAL_USERNAME`
- `PORTAL_PASSWORD` (strong unique value; required at runtime)
- `CLOUDCHAINPAY_API_BASE_URL`
- `CLOUDCHAINPAY_API_KEY`
- `CLOUDCHAINPAY_MERCHANT_ID` (exact registered Merchant ID; required for merchant profile and Intent creation)

Do not commit secrets. Do not expose the core API key in Vite variables or browser bundles.

## Security boundaries
- The merchant Ed25519 private key is entered only into the Payment Intent page and imported by browser Web Crypto. It is not sent to the portal backend, stored in localStorage, or included in application logs.
- The portal accepts Base64 32-byte Ed25519 seed material or PKCS#8 DER. The key must match the public key already registered with the core API.
- The backend receives only the signed Intent envelope and forwards it using the server-side merchant API key.
- Use HTTPS outside localhost. This preview portal is not a hardened custody or key-management product.

## Known limitations
- The core API has no payment collection/list endpoint; the portal supports lookup by known Payment ID, not a fabricated transaction table.
- Ethereum and TRON chain/asset profiles are currently `candidate`, not frozen. Intent creation may be accepted, but chain payment verification can return `INDETERMINATE`; no verified settlement support is claimed.
- The browser-side canonicalizer uses the ECMAScript JSON serialization model for the current protocol data shape. Changes to the protocol or profile document types require RFC 8785 conformance vectors before release.
- Browser Ed25519 Web Crypto support is required. Browser compatibility and signature interoperability need integration testing against the registered merchant public key.
- Receipt lookup is restricted by the core API to the merchant owning the receipt. Missing receipt records return 404.
- Receipt verification is not a universal trust verdict. The current core API may return `INDETERMINATE`, including because issuer authority, merchant identity, candidate chain/asset profile eligibility, registry claims, or finality are not independently established.
- API key management requires the upstream key to have `api_key:manage`; the core API also gates this operation on merchant status. A pending/inactive merchant may receive 403.
- The portal uses one HTTP Basic operator account. Per-merchant user accounts, invitation flows, roles, password reset, secure persistent sessions, CSRF protection, and audit trails remain to be implemented before production exposure.
- Merchant identity and payment verification states must always come from the core API; the portal must not infer or promote them.
