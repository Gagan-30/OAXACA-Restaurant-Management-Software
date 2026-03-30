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
 * ENTITY REPRESENTING THE 'ORDER_ITEMS' TABLE.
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

  // Add getters and setters
  public RestaurantTable getTable() {
    return table;
  }

  public void setTable(RestaurantTable table) {
    this.table = table;
  }

  public User getAssignedWaiter() {
    return assignedWaiter;
  }

  public void setAssignedWaiter(User assignedWaiter) {
    this.assignedWaiter = assignedWaiter;
  }

  public Payment getPayment() {
    return payment;
  }

  public void setPayment(Payment payment) {
    this.payment = payment;
  }

  // one order has many order items , saving the orders means it will save the order items and
  // removing the item will remove it from database
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  @JsonManagedReference
  private List<OrderItem> orderItems = new ArrayList<>();


  public long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Integer getTableNumber() {
    return tableNumber;
  }

  public void setTableNumber(Integer tableNumber) {
    this.tableNumber = tableNumber;
  }

  public Integer getGuestCount() {
    return guestCount;
  }

  public void setGuestCount(Integer guestCount) {
    this.guestCount = guestCount;
  }

  public OrderStatus getOrderStatus() {
    return orderStatus;
  }

  public void setOrderStatus(OrderStatus orderStatus) {
    this.orderStatus = orderStatus;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }

  public LocalDateTime getConfirmedWaiterAt() {
    return confirmedByWaiterAt;
  }

  public void setConfirmedByWaiterAt(LocalDateTime confirmedByWaiterAt) {
    this.confirmedByWaiterAt = confirmedByWaiterAt;
  }

  public LocalDateTime getConfirmedByKitchenAt() {
    return confirmedByKitchenAt;
  }

  public void setConfirmedByKitchenAt(LocalDateTime confirmedByKitchenAt) {
    this.confirmedByKitchenAt = confirmedByKitchenAt;
  }


  public List<OrderItem> getOrderItems() {
    return orderItems;
  }

  public Boolean getPickedUp() {
    return pickedUp;
  }

  public void setPickedUp(Boolean pickedUp) {
    this.pickedUp = pickedUp;
  }

  public Double getTotalPrice() {
    return totalPrice;
  }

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

  // status changes

  /**
   * Changes status to ACCEPT_PENDING. waiter has accepted and pending from kitchen.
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
   * Changes status to REDONE. the requested redo has been redone and is ready to serve.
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
