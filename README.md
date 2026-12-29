# CloudChainPay Merchant

Independent merchant portal for CloudChainPay.

## Stack
- Frontend: Vue 3, TypeScript, Vite, Element Plus, Pinia, Vue Router
- Backend: Java 21, Spring Boot 3.4
- Core payment and merchant data remain owned by `cloudchainpay-api`; this portal calls its REST API.

## Local Docker preview

The merchant portal can be started separately from the core API:

```bash
cp .env.example .env
```

Edit `.env` and set a unique `PORTAL_PASSWORD`. If the core API is running locally on port 8000, set its merchant API key and exact Merchant ID in the same file. Then run:

```bash
docker compose up --build
```

Open `http://localhost:3000`. The frontend is bound to localhost only; the backend is reachable through the internal Compose network and is not published as a host port. The default core API URL uses `host.docker.internal:8000` to reach an API running on the host. If the API is unavailable or its credentials are blank, the portal shell and health endpoint can start, but upstream merchant/payment operations will not work.

Stop with `docker compose down`. This preview setup does not deploy the core API, PostgreSQL, or any public internet service.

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
- Merchant profile read-only view sourced from the core API.
- Payment Intent creation: browser-side protocol v0.1 construction, profile hashing, Payment ID and recipient commitment derivation, JCS hashing, and Ed25519 signing; only the signed envelope is sent to the backend.
- Payment lookup by known Payment ID, including status and verification-attempt history.
- API key listing, creation (one-time secret display), and revocation through the core API.
- Receipt lookup by receipt UUID, scoped to the authenticated merchant by the core API.
- Portable receipt verification through the core API, including its explicit check statuses and limitations.

## Payment signing requirements
- Configure `CLOUDCHAINPAY_MERCHANT_ID` to the exact Merchant ID registered with the core API.
- The upstream API key needs `merchant:read`, `payment_intent:create`, and `payment_intent:read`; the merchant must meet the core API's status gates.
- The browser accepts a Base64 Ed25519 32-byte private seed or PKCS#8 DER private key. It must match the public key registered for the merchant and the signing key ID shown in Merchant Profile.
- Private key material is imported into Web Crypto in the browser, is never sent to the portal backend, and is not written to localStorage. It is cleared after successful creation or when leaving the page.
- Use HTTPS in any non-local environment. Browser Ed25519 Web Crypto support is required.
- The bundled Ethereum and TRON USDT chain/asset profiles are current candidate profiles from the core API repository. Their hash is computed from the bundled profile documents. Candidate profiles are not frozen; successful Intent creation does not imply verified settlement.
- The merchant must keep a secure offline backup of the signing private key. The portal does not recover or rotate signing keys.

## Important integration constraints
- Core API credentials are configured only on the backend. Never put them in Vite environment variables, browser storage, or client bundles.
- The core API remains the source of truth; this portal does not duplicate merchant/payment state.
- The core API currently has no payment collection endpoint, so the portal does not fabricate a payment table.
- Receipt verification can legitimately return `INDETERMINATE`; the portal displays the upstream result without promoting it to verified.
- Receipt lookup requires the upstream API key to have `receipt:read`. Verification uses the core API receipt verifier.
- API key management is subject to the core API's `api_key:manage` scope and merchant status gates. A pending or inactive merchant may receive a 403 until the core API's own eligibility requirements are met.
- The portal's current HTTP Basic account is a single operator credential, not a finished multi-user merchant identity/session system. Do not expose this preview deployment publicly as a production merchant console.
- Merchant identity and payment verification statuses are never inferred or promoted by the portal.

See `docs/MVP-SCOPE.md` for implementation boundaries.
