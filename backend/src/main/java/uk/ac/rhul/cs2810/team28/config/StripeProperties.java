package uk.ac.rhul.cs2810.team28.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "stripe")
public class StripeProperties {

  private boolean enabled;
  private String secretKey;
  private String publishableKey;
  private String webhookSecret;
  private String currency = "gbp";

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getSecretKey() {
    return secretKey;
  }

  public void setSecretKey(String secretKey) {
    this.secretKey = secretKey;
  }

  public String getPublishableKey() {
    return publishableKey;
  }

  public void setPublishableKey(String publishableKey) {
    this.publishableKey = publishableKey;
  }

  public String getWebhookSecret() {
    return webhookSecret;
  }

  public void setWebhookSecret(String webhookSecret) {
    this.webhookSecret = webhookSecret;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public boolean isServerConfigured() {
    return hasRealValue(secretKey) && hasRealValue(webhookSecret);
  }

  public boolean isClientConfigured() {
    return hasRealValue(publishableKey);
  }

  private boolean hasRealValue(String value) {
    if (value == null || value.isBlank()) {
      return false;
    }

    String normalized = value.trim().toLowerCase();
    return !normalized.contains("replace_with_real")
        && !normalized.contains("your_")
        && !normalized.equals("changeme");
  }
}
