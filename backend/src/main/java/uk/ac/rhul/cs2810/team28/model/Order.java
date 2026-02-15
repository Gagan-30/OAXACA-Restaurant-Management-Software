package uk.ac.rhul.cs2810.team28.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * ENTITY REPRESENTING THE 'ORDER_ITEMS' TABLE
 */
@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private Integer table_number;
  private String order_status;

  @ManyToOne // Many orders can be handled by waiter
  @JoinColumn(name = "waiter_id")
  private Waiter waiter;
  private LocalDateTime created_at;

  private LocalDateTime updated_at;

  @Column(name = "total_price")
  private double totalPrice;


  // one order has many order items , saving the orders means it will save the order items and
  // removing the item will remove it from database
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> orderItems = new ArrayList<>();


  public long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Integer getTableNumber() {
    return table_number;
  }

  public void setTableNumber(Integer tableNumber) {
    this.table_number = tableNumber;
  }

  public String getOrderStatus() {
    return order_status;
  }

  public void setOrderStatus(String orderStatus) {
    this.order_status = orderStatus;
  }

  public Waiter getWaiter() {
    return waiter;
  }

  public void setWaiter(Waiter waiter) {
    this.waiter = waiter;
  }

  public LocalDateTime getCreatedAt() {
    return created_at;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.created_at = createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updated_at;
  }

  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updated_at = updatedAt;
  }

  public List<OrderItem> getOrderItems() {
    return orderItems;
  }

  public double getTotalPrice() {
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
