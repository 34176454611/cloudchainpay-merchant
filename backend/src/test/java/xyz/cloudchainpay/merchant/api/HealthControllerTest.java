package xyz.cloudchainpay.merchant.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.security.user.password=test-only-password")
@AutoConfigureMockMvc
class HealthControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void healthReturnsOk() throws Exception {
        mvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void apiKeyManagementRequiresPortalAuthentication() throws Exception {
        mvc.perform(get("/api/portal/api-keys"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void merchantProfileRequiresPortalAuthentication() throws Exception {
        mvc.perform(get("/api/portal/merchant"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void paymentLookupAndStatusRequirePortalAuthentication() throws Exception {
        mvc.perform(get("/api/portal/payments/ccp1_test"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/portal/payments/ccp1_test/status"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void paymentIntentCreationRequiresPortalAuthentication() throws Exception {
        mvc.perform(post("/api/portal/payments/intents")
                .contentType("application/json")
                .content("{\"intent\":{},\"signature\":{}}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void paymentVerificationHistoryRequiresPortalAuthentication() throws Exception {
        mvc.perform(get("/api/portal/payments/ccp1_test/verifications"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void receiptLookupRequiresPortalAuthentication() throws Exception {
        mvc.perform(get("/api/portal/receipts/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void receiptVerificationRequiresPortalAuthentication() throws Exception {
        mvc.perform(post("/api/portal/receipts/verify")
                .contentType("application/json")
                .content("{\"receipt\":{}}"))
            .andExpect(status().isUnauthorized());
    }
}
