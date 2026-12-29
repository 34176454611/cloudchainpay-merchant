package xyz.cloudchainpay.merchant.api;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import xyz.cloudchainpay.merchant.config.ApiProperties;

@RestController
@RequestMapping("/api/portal/merchant")
public class PortalMerchantController {
    private final RestClient client;
    private final ApiProperties properties;
    public PortalMerchantController(RestClient cloudChainPayRestClient, ApiProperties properties) {
        this.client = cloudChainPayRestClient;
        this.properties = properties;
    }
    @GetMapping
    public Map<?, ?> profile() {
        String merchantId = properties.merchantId();
        if (merchantId == null || merchantId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Merchant profile is not configured. Set CLOUDCHAINPAY_MERCHANT_ID on the backend.");
        }
        try {
            Map<?, ?> result = client.get().uri("/api/v1/merchants/{merchantId}", merchantId)
                .retrieve().body(Map.class);
            return result == null ? Map.of() : result;
        } catch (RestClientResponseException ex) {
            HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
            if (status == null || status.is5xxServerError()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API merchant lookup failed");
            }
            throw new ResponseStatusException(status, "Core API rejected the merchant profile lookup");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Core API is unavailable");
        }
    }
}
