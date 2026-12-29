package xyz.cloudchainpay.merchant.api;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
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

    private ResponseStatusException upstreamError(HttpClientErrorException ex, String operation) {
        if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
            return new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment was not found");
        }
        return new ResponseStatusException(ex.getStatusCode(), "Core API rejected the " + operation);
    }

    @GetMapping("/{paymentId}")
    public Map<?, ?> payment(@PathVariable String paymentId) {
        validatePaymentId(paymentId);
        try {
            Map<?, ?> result = client.get()
                .uri("/api/v1/payments/{paymentId}", paymentId)
                .retrieve()
                .body(Map.class);
            return result == null ? Map.of() : result;
        } catch (HttpClientErrorException ex) {
            throw upstreamError(ex, "payment lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @GetMapping("/{paymentId}/status")
    public Map<?, ?> paymentStatus(@PathVariable String paymentId) {
        validatePaymentId(paymentId);
        try {
            Map<?, ?> result = client.get()
                .uri("/api/v1/payments/{paymentId}/status", paymentId)
                .retrieve()
                .body(Map.class);
            return result == null ? Map.of() : result;
        } catch (HttpClientErrorException ex) {
            throw upstreamError(ex, "payment status lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @GetMapping("/{paymentId}/verifications")
    public List<?> paymentVerifications(@PathVariable String paymentId) {
        validatePaymentId(paymentId);
        try {
            List<?> result = client.get()
                .uri("/api/v1/payments/{paymentId}/verifications", paymentId)
                .retrieve()
                .body(List.class);
            return result == null ? List.of() : result;
        } catch (HttpClientErrorException ex) {
            throw upstreamError(ex, "payment verification history lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }
}
