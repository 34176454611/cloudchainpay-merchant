# CloudChainPay Merchant

Independent merchant portal for CloudChainPay. Frontend: Vue 3 + TypeScript + Vite. Backend: Java 21 + Spring Boot. See the `develop` branch for active MVP development.

## Project-wide requirements

The canonical cross-repository requirements are maintained in the [CloudChainPay Master Project Specification](https://github.com/34176454611/cloudchainpay/blob/main/docs/MASTER_PROJECT_SPEC.md). This repository owns the merchant-facing operations portal. The portal must use the Core API as its source of truth, enforce merchant identity and authorization gates, avoid fabricated payment or receipt data, and preserve the API contract. Follow the specification for authentication boundaries, security, Docker-first development, integration testing, and release acceptance.

Related repositories: [Website](https://github.com/34176454611/cloudchainpay) · [Core API](https://github.com/34176454611/cloudchainpay-api) · [Protocol](https://github.com/34176454611/cloudchainpay-protocol).
