package uk.ac.rhul.cs2810.team28.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentMethod;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;

// Test class for the Payment entity.
public class PaymentTest {

  // TEST 1: Test the default constructor.
  @Test
  void testDefaultConstructor() {
    Payment payment = new Payment();

    assertNull(payment.getOrder());
    assertNull(payment.getAmount());
    assertNull(payment.getMethod());
    assertNull(payment.getStatus());
    assertNull(payment.getCreatedAt());
    assertNull(payment.getProcessedAt());
    assertNull(payment.getTransactionId());
    assertNull(payment.getPaymentIntentId());
  }

  // TEST 2: Test the parameterized constructor.

  @Test
  void testParameterizedConstructor() {
    Order order = new Order();
    Payment payment = new Payment(order, 9.99, PaymentMethod.CASH);

    assertEquals(order, payment.getOrder());
    assertEquals(9.99, payment.getAmount());
    assertEquals(PaymentMethod.CASH, payment.getMethod());
    assertEquals(PaymentStatus.UNPAID, payment.getStatus());
    assertNotNull(payment.getCreatedAt());
    assertNull(payment.getProcessedAt());
  }

  // TEST 3: Ensures that values set via setters are correctly retrieved via getters.

  @Test
  void testSettersAndGetters() {
    Payment payment = new Payment();
    Order order = new Order();
    LocalDateTime createdTime = LocalDateTime.now();
    LocalDateTime processedTime = LocalDateTime.now();

    payment.setId(1L);
    payment.setOrder(order);
    payment.setAmount(20.00);
    payment.setMethod(PaymentMethod.CARD);
    payment.setCreatedAt(createdTime);
    payment.setProcessedAt(processedTime);
    payment.setTransactionId("transac_123");
    payment.setPaymentIntentId("pay_123");

    assertEquals(1L, payment.getId());
    assertEquals(order, payment.getOrder());
    assertEquals(20.00, payment.getAmount());
    assertEquals(PaymentMethod.CARD, payment.getMethod());
    assertEquals(createdTime, payment.getCreatedAt());
    assertEquals(processedTime, payment.getProcessedAt());
    assertEquals("transac_123", payment.getTransactionId());
    assertEquals("pay_123", payment.getPaymentIntentId());
  }

  // TEST 4: Test to verify the status is updated to PAID correctly as paid and the timestamp is
  // also updated with it .
  @Test
  void testSetStatusPaidSetsProcessedAt() {
    Payment payment = new Payment();

    payment.setStatus(PaymentStatus.PAID);

    assertEquals(PaymentStatus.PAID, payment.getStatus());
    assertNotNull(payment.getProcessedAt());
  }

  // TEST 5: Test to verify the status is updated to UNPAID proccessAT remains null.

  void testSetStatusUnpaidDoesNotSetProcessedAt() {
    Payment payment = new Payment();

    payment.setStatus(PaymentStatus.UNPAID);

    assertEquals(PaymentStatus.UNPAID, payment.getStatus());
    assertNull(payment.getProcessedAt());
  }

  // test 6: Test setting status to PROCESSING.

  void testSetStatusProcessingDoesNotSetProcessedAt() {
    Payment payment = new Payment();

    payment.setStatus(PaymentStatus.PROCESSING);

    assertEquals(PaymentStatus.PROCESSING, payment.getStatus());
    assertNull(payment.getProcessedAt());
  }
}