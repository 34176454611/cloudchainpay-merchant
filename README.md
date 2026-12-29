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
export CLOUDCHAINPAY_MERCHANT_ID='dns:merchant.example.com'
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
- Payment lookup by payment ID.
- API key listing, creation (one-time secret display), and revocation through the core API.
- Receipt lookup by receipt UUID and portable receipt verification.
- Read-only merchant profile and account/identity status, using a server-configured merchant ID.

## Important integration constraints
- Core API credentials and merchant ID are configured only on the backend. Never put the core API key in Vite environment variables, browser storage, or client bundles.
- The core API remains the source of truth; this portal does not duplicate merchant/payment state.
- The core API currently has no payment collection endpoint, so the portal does not fabricate a payment table.
- Receipt verification can legitimately return `INDETERMINATE`; the portal displays the upstream result without promoting it to verified.
- Receipt lookup requires the upstream API key to have `receipt:read`.
- Merchant profile lookup requires `merchant:read` and `CLOUDCHAINPAY_MERCHANT_ID`. The core API does not expose a self-profile endpoint.
- API key management is subject to the core API's `api_key:manage` scope and merchant status gates. A pending or inactive merchant may receive a 403 until the core API's own eligibility requirements are met.
- The portal's current HTTP Basic account is a single operator credential, not a finished multi-user merchant identity/session system. Do not expose this preview deployment publicly as a production merchant console.
- Merchant identity and payment verification statuses are never inferred or promoted by the portal.

See `docs/MVP-SCOPE.md` for implementation boundaries.
