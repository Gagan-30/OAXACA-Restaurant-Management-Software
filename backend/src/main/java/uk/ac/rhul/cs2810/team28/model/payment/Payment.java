package uk.ac.rhul.cs2810.team28.model.payment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import com.fasterxml.jackson.annotation.JsonIgnore;
/**
 * Payment for the restaraunt system.
 */
@Entity
@Table(name = "payments")
public class Payment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @JsonIgnore
  @OneToOne
  @JoinColumn(name = "order_id")
  private Order order;

  @Column(name = "amount")
  private Double amount;

  @Enumerated(EnumType.STRING)
  @Column(name = "method")
  private PaymentMethod method;

  @Enumerated(EnumType.STRING)
  @Column(name = "status")
  private PaymentStatus status;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "processed_at")
  private LocalDateTime processedAt;

  @Column(name = "transaction_id")
  private String transactionId;

  @Column(name = "payment_intent_id")
  private String paymentIntentId;

  /**
   * Default constructor.
   */
  public Payment() {}

  /**
   * Constructs a new payment with the fields.
   *
   * @param order order from where the payment is for
   * @param amount the payment amount
   * @param method the payment method so cash, card or stripe_test
   */
  public Payment(Order order, Double amount, PaymentMethod method) {
    this.order = order;
    this.amount = amount;
    this.method = method;
    this.status = PaymentStatus.UNPAID;
    this.createdAt = LocalDateTime.now();
  }

  // getters and setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Order getOrder() {
    return order;
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  public Double getAmount() {
    return amount;
  }

  public void setAmount(Double amount) {
    this.amount = amount;
  }

  public PaymentMethod getMethod() {
    return method;
  }

  public void setMethod(PaymentMethod method) {
    this.method = method;
  }

  public PaymentStatus getStatus() {
    return status;
  }

  /**
   * Sets the status of the payment.
   *
   * @param status if status is set to PAID the processedAt timestamp is updated
   * 
   */
  public void setStatus(PaymentStatus status) {
    this.status = status;
    if (status == PaymentStatus.PAID) {
      this.processedAt = LocalDateTime.now();
    }
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getProcessedAt() {
    return processedAt;
  }

  public void setProcessedAt(LocalDateTime processedAt) {
    this.processedAt = processedAt;
  }

  public String getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(String transactionId) {
    this.transactionId = transactionId;
  }

  public String getPaymentIntentId() {
    return paymentIntentId;
  }

  public void setPaymentIntentId(String paymentIntentId) {
    this.paymentIntentId = paymentIntentId;
  }
}
