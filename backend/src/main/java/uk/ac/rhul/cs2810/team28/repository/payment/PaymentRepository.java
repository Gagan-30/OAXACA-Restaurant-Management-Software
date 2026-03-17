package uk.ac.rhul.cs2810.team28.repository.payment;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;

public interface PaymentRepository extends CrudRepository<Payment, Long> {
  Optional<Payment> findByOrderId(Long orderId);
  Optional<Payment> findByPaymentIntentId(String paymentIntentId);
}