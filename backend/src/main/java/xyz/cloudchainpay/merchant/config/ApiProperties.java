package xyz.cloudchainpay.merchant.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudchainpay.api")
public record ApiProperties(String baseUrl, String apiKey, String merchantId) {}
