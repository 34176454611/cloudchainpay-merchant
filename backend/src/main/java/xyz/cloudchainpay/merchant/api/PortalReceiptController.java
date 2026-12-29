package xyz.cloudchainpay.merchant.api;

import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
@RequestMapping("/api/portal/receipts")
public class PortalReceiptController {
    private final RestClient client;

    public PortalReceiptController(RestClient cloudChainPayRestClient) {
        this.client = cloudChainPayRestClient;
    }

    @GetMapping("/{receiptId}")
    public Map<?, ?> getReceipt(@PathVariable String receiptId) {
        try {
            UUID.fromString(receiptId);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid receipt ID");
        }
        try {
            Map<?, ?> result = client.get()
                .uri("/api/v1/receipts/{receiptId}", receiptId)
                .retrieve()
                .body(Map.class);
            return result == null ? Map.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @PostMapping(value = "/verify", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<?, ?> verifyReceipt(@RequestBody Map<String, Object> payload) {
        if (!(payload.get("receipt") instanceof Map<?, ?>)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A receipt object is required");
        }
        try {
            Map<?, ?> result = client.post()
                .uri("/api/v1/receipts/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(Map.class);
            return result == null ? Map.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    private ResponseStatusException upstreamError(RestClientResponseException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null || status.is5xxServerError()) {
            return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API request failed");
        }
        return new ResponseStatusException(status, "Core API rejected the receipt operation");
    }
}
