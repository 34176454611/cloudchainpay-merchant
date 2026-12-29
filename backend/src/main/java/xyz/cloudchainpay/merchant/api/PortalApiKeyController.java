package xyz.cloudchainpay.merchant.api;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/portal/api-keys")
public class PortalApiKeyController {
    private final RestClient client;

    public PortalApiKeyController(RestClient cloudChainPayRestClient) {
        this.client = cloudChainPayRestClient;
    }

    @GetMapping
    public List<?> list() {
        try {
            List<?> result = client.get()
                .uri("/api/v1/merchants/me/api-keys")
                .retrieve()
                .body(List.class);
            return result == null ? List.of() : result;
        } catch (RestClientResponseException ex) {
            throw upstreamError(ex);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }

    @PostMapping
    public Map<?, ?> create(@RequestBody Map<String, Object> payload) {
        Object scopes = payload.get("scopes");
        Object expiry = payload.get("expires_in_seconds");
        if (!(scopes instanceof List<?> requestedScopes) || requestedScopes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one API scope is required");
        }
        if (requestedScopes.size() > 16 || requestedScopes.stream().anyMatch(s -> !(s instanceof String))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid API key scopes");
        }
        if (expiry != null && (!(expiry instanceof Number n) || n.longValue() < 60 || n.longValue() > 31_536_000)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expiry must be between 60 and 31536000 seconds");
        }
        try {
            Map<?, ?> result = client.post()
                .uri("/api/v1/merchants/me/api-keys")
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

    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<Void> revoke(@PathVariable String apiKeyId) {
        if (apiKeyId == null || !apiKeyId.matches("[0-9a-fA-F-]{36}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid API key ID");
        }
        try {
            client.delete()
                .uri("/api/v1/merchants/me/api-keys/{apiKeyId}", apiKeyId)
                .retrieve()
                .toBodilessEntity();
            return ResponseEntity.noContent().build();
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
        return new ResponseStatusException(status, "Core API rejected the API key operation");
    }
}
