package com.example.oic.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "oic")
public class OicProperties {

    private String webhookUrl = "";
    private int webhookTimeoutMs = 10000;
    private String webhookBasicUser = "";
    private String webhookBasicPassword = "";

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public int getWebhookTimeoutMs() {
        return webhookTimeoutMs;
    }

    public void setWebhookTimeoutMs(int webhookTimeoutMs) {
        this.webhookTimeoutMs = webhookTimeoutMs;
    }

    public String getWebhookBasicUser() {
        return webhookBasicUser;
    }

    public void setWebhookBasicUser(String webhookBasicUser) {
        this.webhookBasicUser = webhookBasicUser;
    }

    public String getWebhookBasicPassword() {
        return webhookBasicPassword;
    }

    public void setWebhookBasicPassword(String webhookBasicPassword) {
        this.webhookBasicPassword = webhookBasicPassword;
    }
}
