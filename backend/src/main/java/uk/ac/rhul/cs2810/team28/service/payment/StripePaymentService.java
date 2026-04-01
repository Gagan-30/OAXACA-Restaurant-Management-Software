package uk.ac.rhul.cs2810.team28.service.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentConfirmParams;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;

/**
 * Service responsible for Stripe test payment intent creation and confirmation.
 */
@Service
public class StripePaymentService {

  @Value("${stripe.enabled:false}")
  private boolean stripeEnabled;

  @Value("${stripe.secret-key:}")
  private String stripeSecretKey;

  @Value("${stripe.currency:gbp}")
  private String stripeCurrency;

  /**
   * Creates a Stripe PaymentIntent for the provided payment.
   *
   * @param payment persisted payment entity
   * @return created PaymentIntent
   */
  public PaymentIntent createStripePaymentIntent(Payment payment) {
    validateStripeEnabled();

    long amountInMinorUnits = toMinorUnits(payment.getAmount());

    PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
        .setAmount(amountInMinorUnits)
        .setCurrency(stripeCurrency)
        .setAutomaticPaymentMethods(
            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                .setEnabled(true)
                .setAllowRedirects(
                    PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER)
                .build())
        .putMetadata("orderId", String.valueOf(payment.getOrder().getId()))
        .putMetadata("paymentId", String.valueOf(payment.getId()))
        .build();

    try {
      return PaymentIntent.create(params);
    } catch (StripeException e) {
      throw new IllegalStateException("Failed to create Stripe payment intent", e);
    }
  }

  /**
   * Confirms an existing Stripe PaymentIntent.
   *
   * @param paymentIntentId String Stripe payment intent ID
   * @para, paymentMethodId String Stripe payment method Id
   * @return confirmed PaymentIntent
   */
  public PaymentIntent confirmStripePayment(String paymentIntentId, String paymentMethodId) {
    validateStripeEnabled();

    try {
      PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);
      PaymentIntentConfirmParams.Builder confirmBuilder = PaymentIntentConfirmParams.builder();

      if (paymentMethodId != null && !paymentMethodId.isBlank()) {
        confirmBuilder.setPaymentMethod(paymentMethodId);
      }

      return intent.confirm(confirmBuilder.build());
    } catch (StripeException e) {
      String message = e.getMessage() == null ? "Failed to confirm Stripe payment intent" : e.getMessage();
      throw new IllegalStateException(message, e);
    }
  }

  /**
   * Validates that Stripe is enabled and configured.
   */
  private void validateStripeEnabled() {
    if (!stripeEnabled) {
      throw new IllegalStateException("Stripe integration is disabled");
    }

    if (stripeSecretKey == null || stripeSecretKey.isBlank()) {
      throw new IllegalStateException("Stripe secret key is not configured");
    }

    Stripe.apiKey = stripeSecretKey;
  }

  /**
   * Converts an amount in dollars to minor units (cents).
   * 
   * @param amount the amount in dollars
   * @return the amount in cents
   */
  private long toMinorUnits(Double amount) {
    if (amount == null || amount <= 0) {
      throw new IllegalArgumentException("Amount must be greater than zero for Stripe payment");
    }
    return Math.round(amount * 100);
  }
}
