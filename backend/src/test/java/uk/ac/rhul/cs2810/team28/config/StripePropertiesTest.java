package uk.ac.rhul.cs2810.team28.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class StripePropertiesTest {
  //test default values
  @Test
  public void testDefaultCurrency() {
    StripeProperties props = new StripeProperties();
    
    assertEquals("gbp", props.getCurrency());
  }
  //test getters and setters
  @Test
  public void testGettersAndSetters() {
    StripeProperties props = new StripeProperties();
    
    props.setEnabled(true);
    props.setSecretKey("sk_test_123");
    props.setPublishableKey("pk_test_456");
    props.setWebhookSecret("ws_test_789");
    props.setCurrency("usd");
    
    assertTrue(props.isEnabled());
    assertEquals("sk_test_123", props.getSecretKey());
    assertEquals("pk_test_456", props.getPublishableKey());
    assertEquals("ws_test_789", props.getWebhookSecret());
    assertEquals("usd", props.getCurrency());
  }
  
  //test server is configured when secret key and webhooksecret are valid
  @Test
  public void testServerConfigTrue() {
    StripeProperties props = new StripeProperties();
    
    props.setSecretKey("sk_live_real");
    props.setWebhookSecret("whsec_real");
    
    assertTrue(props.isServerConfigured());
  }
  
  //test server is not configured if values are missing
  @Test
  public void testServerConfiguredFalseWhenMissing() {
    StripeProperties props = new StripeProperties();
    
    props.setSecretKey("sk_live_real");
    props.setWebhookSecret(null);
    
    assertFalse(props.isServerConfigured());
    
  }
  
  //test server is not configured if place holder value is used 
  @Test
  public void testServerConfiguredWithPlaceholder() {
    StripeProperties props = new StripeProperties();
    
    props.setSecretKey("replace_with_real");
    props.setWebhookSecret("changeme");
    
    assertFalse(props.isServerConfigured());
  }
  
  //test client is configured when publishable key is valid
  @Test
  public void testClientConfiguredTrue() {
    StripeProperties props = new StripeProperties();
    
    props.setPublishableKey("pk_live_real");
    
    assertTrue(props.isClientConfigured());
  }
  
  //rest client is not configured when key is missing or invalid
  @Test
  public void testClientConfiguredFalse() {
    StripeProperties props = new StripeProperties();
    
    props.setPublishableKey("your_key_here");
    
    assertFalse(props.isClientConfigured());
  }
  
  //test blank and null values are false
  @Test
  public void testBlankAreInvalid() {
    StripeProperties props = new StripeProperties();
    
    props.setSecretKey("  ");
    props.setWebhookSecret("");
    
    assertFalse(props.isServerConfigured());
  }
}
