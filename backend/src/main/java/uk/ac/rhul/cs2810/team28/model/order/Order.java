package uk.ac.rhul.cs2810.team28.model.order;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;

/**
 * Entity representing the 'orders' table.
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "table_number")
  private Integer tableNumber;

  @Column(name = "guest_count")
  private Integer guestCount = 1;

  @Column(name = "order_status")
  @Enumerated(EnumType.STRING)
  private OrderStatus orderStatus;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "confirmed_by_waiter_at")
  private LocalDateTime confirmedByWaiterAt;

  @Column(name = "picked_up")
  private Boolean pickedUp = false;

  @Column(name = "confirmed_by_kitchen_at")
  private LocalDateTime confirmedByKitchenAt;

  @ManyToOne // Many orders can be handled by a user
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "total_price")
  private Double totalPrice = 0.00;

  @ManyToOne
  @JoinColumn(name = "table_id")
  private RestaurantTable table;

  @ManyToOne
  @JoinColumn(name = "assigned_waiter_id")
  private User assignedWaiter;

  @Column(name = "bill_status")
  @Enumerated(EnumType.STRING)
  private PaymentStatus paymentStatus; // unpaid processing paid etc

  @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
  private Payment payment;

  /**
   * Gets the table number.
   * 
   * @return table number
   */
  public RestaurantTable getTable() {
    return table;
  }

  /**
   * Sets the table number.
   * 
   * @param table table number
   */
  public void setTable(RestaurantTable table) {
    this.table = table;
  }

  /**
   * Gets the assigned waiter.
   * 
   * @return assigned waiter
   */
  public User getAssignedWaiter() {
    return assignedWaiter;
  }

  /**
   * Sets the assigned waiter.
   * 
   * @param assignedWaiter assigned waiter
   */
  public void setAssignedWaiter(User assignedWaiter) {
    this.assignedWaiter = assignedWaiter;
  }

  /**
   * Gets the payment.
   * 
   * @return payment
   */
  public Payment getPayment() {
    return payment;
  }

  /**
   * Sets the payment.
   * 
   * @param payment payment
   */
  public void setPayment(Payment payment) {
    this.payment = payment;
  }

  /**
   * Gets the order items.
   * 
   * @return order items
   */
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  @JsonManagedReference
  private List<OrderItem> orderItems = new ArrayList<>();

  /**
   * Gets the order ID.
   * 
   * @return order ID
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the order ID.
   * 
   * @param id order ID
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Gets the table number.
   * 
   * @return table number
   */
  public Integer getTableNumber() {
    return tableNumber;
  }

  /**
   * Sets the table number.
   * 
   * @param tableNumber table number
   */
  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  /**
   * Gets the guest count.
   * 
   * @return guest count
   */
  public Integer getGuestCount() {
    return guestCount;
  }

  /**
   * Sets the guest count.
   * 
   * @param guestCount guest count
   */
  public void setGuestCount(Integer guestCount) {
    this.guestCount = guestCount;
  }

  /**
   * Gets the order status.
   * 
   * @return order status
   */
  public OrderStatus getOrderStatus() {
    return orderStatus;
  }

  /**
   * Sets the order status.
   * 
   * @param orderStatus order status
   */
  public void setOrderStatus(OrderStatus orderStatus) {
    this.orderStatus = orderStatus;
  }

  /**
   * Gets the user.
   * 
   * @return user
   */
  public User getUser() {
    return user;
  }

  /**
   * Sets the user.
   * 
   * @param user user
   */
  public void setUser(User user) {
    this.user = user;
  }

  /**
   * Gets the creation time.
   * 
   * @return creation time
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Sets the creation time.
   * 
   * @param createdAt creation time
   */
  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  /**
   * Gets the update time.
   * 
   * @return update time
   */
  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  /**
   * Sets the update time.
   * 
   * @param updatedAt update time
   */
  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }

  /**
   * Gets the time when the order was confirmed by the waiter.
   * 
   * @return time when the order was confirmed by the waiter
   */
  public LocalDateTime getConfirmedWaiterAt() {
    return confirmedByWaiterAt;
  }

  /**
   * Sets the time when the order was confirmed by the waiter.
   * 
   * @param confirmedByWaiterAt time when the order was confirmed by the waiter
   */
  public void setConfirmedByWaiterAt(LocalDateTime confirmedByWaiterAt) {
    this.confirmedByWaiterAt = confirmedByWaiterAt;
  }

  /**
   * Gets the time when the order was confirmed by the kitchen.
   * 
   * @return time when the order was confirmed by the kitchen
   */
  public LocalDateTime getConfirmedByKitchenAt() {
    return confirmedByKitchenAt;
  }

  /**
   * Sets the time when the order was confirmed by the kitchen.
   * 
   * @param confirmedByKitchenAt time when the order was confirmed by the kitchen
   */
  public void setConfirmedByKitchenAt(LocalDateTime confirmedByKitchenAt) {
    this.confirmedByKitchenAt = confirmedByKitchenAt;
  }

  /**
   * Gets the order items.
   * 
   * @return order items
   */
  public List<OrderItem> getOrderItems() {
    return orderItems;
  }

  /**
   * Gets the picked up status.
   * 
   * @return picked up status
   */
  public Boolean getPickedUp() {
    return pickedUp;
  }

  /**
   * Sets the picked up status.
   * 
   * @param pickedUp picked up status
   */
  public void setPickedUp(Boolean pickedUp) {
    this.pickedUp = pickedUp;
  }

  /**
   * Gets the total price.
   * 
   * @return total price
   */
  public Double getTotalPrice() {
    return totalPrice;
  }

  /**
   * Sets the total price.
   * 
   * @param totalPrice total price
   */
  public void setTotalPrice(Double totalPrice) {
    this.totalPrice = totalPrice;
  }

  /**
   * Adds the order item to this Order.
   *
   * @param item the order item to add
   */
  public void addOrderItem(OrderItem item) {
    this.orderItems.add(item);
    item.setOrder(this);

  }

  /**
   * removes the order Item from this order.
   *
   * @param item the item to remove
   */
  public void removeOrderItem(OrderItem item) {
    this.orderItems.remove(item);
    item.setOrder(null);
  }

  /**
   * Changes status to ACCEPT_PENDING. waiter has accepted and pending from
   * kitchen.
   */
  public void acceptOrder() {
    this.orderStatus = OrderStatus.ACCEPT_PENDING;
    this.confirmedByWaiterAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Changes status to IN_PROGRESS. kitchen has started preparing order.
   */
  public void startPreparing() {
    this.orderStatus = OrderStatus.IN_PROGRESS;
    this.confirmedByKitchenAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Changes status to READY. order is prepared and ready to be served.
   */
  public void readyToServe() {
    this.orderStatus = OrderStatus.READY;
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Changes status to SERVED. order has been served to customer.
   */
  public void served() {
    this.orderStatus = OrderStatus.SERVED;
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Changes state to REDO_REQUESTED. customer has requested order to be remade.
   */
  public void requestRedo() {
    this.orderStatus = OrderStatus.REDO_REQUESTED;
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Changes status to REDONE. the requested redo has been redone and is ready to
   * serve.
   */
  public void redoReadyToServe() {
    this.orderStatus = OrderStatus.REDONE;
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Changes status to CANCELLED. the order has been cancelled.
   */
  public void cancelOrder() {
    this.orderStatus = OrderStatus.CANCELLED;
    this.updatedAt = LocalDateTime.now();
  }
}
