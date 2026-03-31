package uk.ac.rhul.cs2810.team28.repository.payment;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;

/**
 * Repository for the Payment Entity.
 */
public interface PaymentRepository extends CrudRepository<Payment, Long> {

  /**
   * Finds a payment by order ID.
   * 
   * @param orderId Long order ID
   * @return the payment
   */
  Optional<Payment> findByOrderId(Long orderId);

  /**
   * Finds a payment by payment intent ID.
   * 
   * @param paymentIntentId Long payment intent ID
   * @return the payment
   */
  Optional<Payment> findByPaymentIntentId(String paymentIntentId);
}