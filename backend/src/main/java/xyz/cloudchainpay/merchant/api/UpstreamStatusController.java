package xyz.cloudchainpay.merchant.api;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class UpstreamStatusController {
    private final RestClient client;
    private final String baseUrl;

    public UpstreamStatusController(RestClient client,
            @Value("${cloudchainpay.api.base-url:}") String baseUrl) {
        this.client = client;
        this.baseUrl = baseUrl;
    }

    @GetMapping("/api/upstream/status")
    public Map<String, Object> status() {
        if (baseUrl == null || baseUrl.isBlank()) {
            return Map.of("configured", false, "status", "NOT_CONFIGURED",
                    "message", "Set CLOUDCHAINPAY_API_BASE_URL to connect the core API.");
        }
        try {
            Map<?, ?> response = client.get().uri("/ready").retrieve().body(Map.class);
            return Map.of("configured", true, "status", "REACHABLE",
                    "response", response == null ? Map.of() : response);
        } catch (Exception ex) {
            return Map.of("configured", true, "status", "UNAVAILABLE",
                    "message", "Core API health check failed.");
        }
    }
}
