package uk.ac.rhul.cs2810.team28.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;


/**
 * ENTITY REPRESENTING THE 'ORDER_ITEMS' TABLE
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "table_number")
  private Integer tableNumber;

  @Column(name = "order_status")
  @Enumerated(EnumType.STRING)
  private OrderStatus orderStatus;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @Column(name = "confirmed_by_waiter_at")
  private LocalDateTime confirmedByWaterAt;

  @Column(name = "confirmed_by_kitchen_at")
  private LocalDateTime confirmedByKitchenAt;

  @ManyToOne // Many orders can be handled by waiter
  @JoinColumn(name = "waiter_id")
  private Waiter waiter;

  @Column(name = "total_price")
  private Double totalPrice;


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

  public OrderStatus getOrderStatus() {
    return orderStatus;
  }

  public void setOrderStatus(OrderStatus orderStatus) {
    this.orderStatus = orderStatus;
  }

  public Waiter getWaiter() {
    return waiter;
  }

  public void setWaiter(Waiter waiter) {
    this.waiter = waiter;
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
    return confirmedByWaterAt;
  }

  public void setConfirmedByWatierAt(LocalDateTime confirmedByWaterAt) {
    this.confirmedByWaterAt = confirmedByWaterAt;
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

  public Double getTotalPrice() {
    return totalPrice;
  }

  public void setTotalPrice(double totalPrice) {
    this.totalPrice = totalPrice;
  }

  /**
   * Adds the order item to this Order
   *
   * @param item
   */
  public void addOrderItem(OrderItem item) {
    this.orderItems.add(item);
    item.setOrder(this);

  }

  /**
   * removes the order Item from this order.
   *
   * @param item
   */
  public void removeOrderItem(OrderItem item) {
    this.orderItems.remove(item);
    item.setOrder(null);
  }

}
