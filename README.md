# CloudChainPay Merchant

Independent merchant portal for CloudChainPay.

## Stack
- Frontend: Vue 3, TypeScript, Vite, Element Plus, Pinia, Vue Router
- Backend: Java 21, Spring Boot 3.4
- Core payment and merchant data remain owned by `cloudchainpay-api`; this portal calls its REST API.

## Development

### Backend
```bash
cd backend
export PORTAL_USERNAME=merchant
export PORTAL_PASSWORD='<strong-local-password>'
export CLOUDCHAINPAY_API_BASE_URL=http://localhost:8000
export CLOUDCHAINPAY_API_KEY='<merchant-api-key>'
mvn spring-boot:run
```
Backend health: `http://localhost:8080/api/health`

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Vite proxies `/api` to the backend at `localhost:8080`.

## Current MVP
- Dashboard and core API readiness check.
- Portal HTTP Basic authentication.
- Payment lookup by known Payment ID, including status and verification-attempt history.
- API key listing, creation (one-time secret display), and revocation through the core API.
- Receipt lookup by receipt UUID, scoped to the authenticated merchant by the core API.
- Portable receipt verification through the core API, including its explicit check statuses and limitations.

## Important integration constraints
- Core API credentials are configured only on the backend. Never put them in Vite environment variables, browser storage, or client bundles.
- The core API remains the source of truth; this portal does not duplicate merchant/payment state.
- The core API currently has no payment collection endpoint, so the portal does not fabricate a payment table.
- Payment Intent creation is not yet implemented in the portal because it requires protocol-compliant construction and merchant-side Ed25519 signing. The merchant private key must remain under merchant control.
- Receipt verification can legitimately return `INDETERMINATE`; the portal displays the upstream result without promoting it to verified.
- Receipt lookup requires the upstream API key to have `receipt:read`. Verification uses the core API receipt verifier.
- API key management is subject to the core API's `api_key:manage` scope and merchant status gates. A pending or inactive merchant may receive a 403 until the core API's own eligibility requirements are met.
- The portal's current HTTP Basic account is a single operator credential, not a finished multi-user merchant identity/session system. Do not expose this preview deployment publicly as a production merchant console.
- Merchant identity and payment verification statuses are never inferred or promoted by the portal.

See `docs/MVP-SCOPE.md` for implementation boundaries.
