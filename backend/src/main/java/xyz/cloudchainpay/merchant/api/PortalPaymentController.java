package xyz.cloudchainpay.merchant.api;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/portal/payments")
public class PortalPaymentController {
    private final RestClient client;

    public PortalPaymentController(RestClient cloudChainPayRestClient) {
        this.client = cloudChainPayRestClient;
    }

    private String validatePaymentId(String paymentId) {
        if (paymentId == null || !paymentId.matches("[A-Za-z0-9:_-]{1,128}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid payment ID");
        }
        return paymentId;
    }

    private ResponseStatusException upstreamError(RestClientResponseException ex, String operation) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == HttpStatus.NOT_FOUND) {
            return new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment was not found");
        }
        if (status == null || status.is5xxServerError()) {
            return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API " + operation + " failed");
        }
        return new ResponseStatusException(status, "Core API rejected the " + operation);
    }

    @PostMapping("/intents")
    public Map<?, ?> createIntent(@RequestBody Map<String, Object> envelope) {
        if (!envelope.keySet().equals(java.util.Set.of("intent", "signature"))
            || !(envelope.get("intent") instanceof Map<?, ?>)
            || !(envelope.get("signature") instanceof Map<?, ?>)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected intent and signature objects");
        }
        try {
            Map<?, ?> result = client.post()
                .uri("/api/v1/payments/intents")
                .body(envelope)
                .retrieve()
                .body(Map.class);
            return result == null ? Map.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex, "Payment Intent creation");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @GetMapping("/{paymentId}")
    public Map<?, ?> payment(@PathVariable String paymentId) {
        validatePaymentId(paymentId);
        try {
            Map<?, ?> result = client.get().uri("/api/v1/payments/{paymentId}", paymentId)
                .retrieve().body(Map.class);
            return result == null ? Map.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex, "payment lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @GetMapping("/{paymentId}/status")
    public Map<?, ?> paymentStatus(@PathVariable String paymentId) {
        validatePaymentId(paymentId);
        try {
            Map<?, ?> result = client.get().uri("/api/v1/payments/{paymentId}/status", paymentId)
                .retrieve().body(Map.class);
            return result == null ? Map.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex, "payment status lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @GetMapping("/{paymentId}/verifications")
    public List<?> paymentVerifications(@PathVariable String paymentId) {
        validatePaymentId(paymentId);
        try {
            List<?> result = client.get().uri("/api/v1/payments/{paymentId}/verifications", paymentId)
                .retrieve().body(List.class);
            return result == null ? List.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex, "payment verification history lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }
}
