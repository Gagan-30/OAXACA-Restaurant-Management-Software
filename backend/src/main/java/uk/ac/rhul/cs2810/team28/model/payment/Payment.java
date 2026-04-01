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
  public Payment() {
  }

  /**
   * Constructs a new payment with the fields.
   *
   * @param order  order from where the payment is for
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

  /**
   * Gets the payment ID.
   * 
   * @return payment ID
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the payment ID.
   * 
   * @param id payment ID
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Gets the order.
   * 
   * @return order
   */
  public Order getOrder() {
    return order;
  }

  /**
   * Sets the order.
   * 
   * @param order order
   */
  public void setOrder(Order order) {
    this.order = order;
  }

  /**
   * Gets the amount.
   * 
   * @return amount
   */
  public Double getAmount() {
    return amount;
  }

  /**
   * Sets the amount.
   * 
   * @param amount amount
   */
  public void setAmount(Double amount) {
    this.amount = amount;
  }

  /**
   * Gets the payment method.
   * 
   * @return payment method
   */
  public PaymentMethod getMethod() {
    return method;
  }

  /**
   * Sets the payment method.
   * 
   * @param method payment method
   */
  public void setMethod(PaymentMethod method) {
    this.method = method;
  }

  /**
   * Gets the payment status.
   * 
   * @return payment status
   */
  public PaymentStatus getStatus() {
    return status;
  }

  /**
   * Sets the status of the payment.
   *
   * @param status if status is set to PAID the processedAt timestamp is updated
   */
  public void setStatus(PaymentStatus status) {
    this.status = status;
    if (status == PaymentStatus.PAID) {
      this.processedAt = LocalDateTime.now();
    }
  }

  /**
   * Gets the created at timestamp.
   * 
   * @return created at timestamp
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Sets the created at timestamp.
   * 
   * @param createdAt created at timestamp
   */
  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  /**
   * Gets the processed at timestamp.
   * 
   * @return processed at timestamp
   */
  public LocalDateTime getProcessedAt() {
    return processedAt;
  }

  /**
   * Sets the processed at timestamp.
   * 
   * @param processedAt processed at timestamp
   */
  public void setProcessedAt(LocalDateTime processedAt) {
    this.processedAt = processedAt;
  }

  /**
   * Gets the transaction ID.
   * 
   * @return transaction ID
   */
  public String getTransactionId() {
    return transactionId;
  }

  /**
   * Sets the transaction ID.
   * 
   * @param transactionId transaction ID
   */
  public void setTransactionId(String transactionId) {
    this.transactionId = transactionId;
  }

  /**
   * Gets the payment intent ID.
   * 
   * @return payment intent ID
   */
  public String getPaymentIntentId() {
    return paymentIntentId;
  }

  /**
   * Sets the payment intent ID.
   * 
   * @param paymentIntentId payment intent ID
   */
  public void setPaymentIntentId(String paymentIntentId) {
    this.paymentIntentId = paymentIntentId;
  }
}
