package uk.ac.rhul.cs2810.team28.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration for Stripe properties.
 */
@Component
@ConfigurationProperties(prefix = "stripe")
public class StripeProperties {

  private boolean enabled;
  private String secretKey;
  private String publishableKey;
  private String webhookSecret;
  private String currency = "gbp";

  /**
   * Checks if Stripe is enabled.
   * 
   * @return True if Stripe is enabled, false otherwise.
   */
  public boolean isEnabled() {
    return enabled;
  }

  /**
   * Sets whether Stripe is enabled.
   * 
   * @param enabled Whether Stripe should be enabled.
   */
  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  /**
   * Gets the secret key.
   * 
   * @return The secret key.
   */
  public String getSecretKey() {
    return secretKey;
  }

  /**
   * Sets the secret key.
   * 
   * @param secretKey The secret key to set.
   */
  public void setSecretKey(String secretKey) {
    this.secretKey = secretKey;
  }

  /**
   * Gets the publishable key.
   * 
   * @return The publishable key.
   */
  public String getPublishableKey() {
    return publishableKey;
  }

  /**
   * Sets the publishable key.
   * 
   * @param publishableKey The publishable key to set.
   */
  public void setPublishableKey(String publishableKey) {
    this.publishableKey = publishableKey;
  }

  /**
   * Gets the webhook secret.
   * 
   * @return The webhook secret.
   */
  public String getWebhookSecret() {
    return webhookSecret;
  }

  /**
   * Sets the webhook secret.
   * 
   * @param webhookSecret The webhook secret to set.
   */
  public void setWebhookSecret(String webhookSecret) {
    this.webhookSecret = webhookSecret;
  }

  /**
   * Gets the currency.
   * 
   * @return The currency.
   */
  public String getCurrency() {
    return currency;
  }

  /**
   * Sets the currency.
   * 
   * @param currency The currency to set.
   */
  public void setCurrency(String currency) {
    this.currency = currency;
  }

  /**
   * Checks if the server is configured.
   * 
   * @return True if the server is configured, false otherwise.
   */
  public boolean isServerConfigured() {
    return hasRealValue(secretKey) && hasRealValue(webhookSecret);
  }

  /**
   * Checks if the client is configured.
   * 
   * @return True if the client is configured, false otherwise.
   */
  public boolean isClientConfigured() {
    return hasRealValue(publishableKey);
  }

  /**
   * Checks if a string value is a real value (not a placeholder).
   * 
   * @param value The string value to check.
   * @return True if the value is a real value, false otherwise.
   */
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
