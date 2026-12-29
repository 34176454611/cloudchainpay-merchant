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
mvn spring-boot:run
```
Backend health: `http://localhost:8080/api/health`

Optional core API integration (configure on the backend only; never expose API keys to browser code):
```bash
export CLOUDCHAINPAY_API_BASE_URL=http://localhost:8000
export CLOUDCHAINPAY_API_KEY='<merchant-api-key>'
```
Upstream readiness: `http://localhost:8080/api/upstream/status`

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Vite proxies `/api` to the backend at `localhost:8080`.

## Current MVP boundary
The initial dashboard and service connectivity checks are implemented. Payment records, merchant profile, API-key lifecycle UI, and interactive merchant login are not yet enabled. No mock payment data or fabricated identity status is displayed. The existing core API remains the source of truth.
