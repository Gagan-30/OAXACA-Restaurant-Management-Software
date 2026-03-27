package uk.ac.rhul.cs2810.team28.model.order;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

/**
 * Entity Representing the menu item table.
 */
@Entity
@Table(name = "order_item")
public class OrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne // Many order items can related to a single order.
  @JoinColumn(name = "order_id")
  @JsonBackReference
  private Order order;

  @ManyToOne // many order item refers to the same menu item
  @JoinColumn(name = "menu_item_id")
  private MenuItem menuItem;

  private Integer quantity;
  private Double price_at_order_time;
  private Double cost_price_at_order_time;

  @Column(name = "special_instructions", length = 300)
  private String special_instructions;

  @Enumerated(EnumType.STRING)
  @Column(name = "item_status")
  private OrderItemStatus itemStatus = OrderItemStatus.PENDING;

  public OrderItem() {}

  public Long getId() {
    return id;
  }

  public Order getOrder() {
    return order;
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  public MenuItem getMenuItem() {
    return menuItem;
  }

  public void setMenuItem(MenuItem menuItem) {
    this.menuItem = menuItem;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public Double getPriceAtOrderTime() {
    return price_at_order_time;
  }

  public void setPriceAtOrderTime(Double priceAtOrderTime) {
    this.price_at_order_time = priceAtOrderTime;
  }

  public Double getCostPriceAtOrderTime() {
    return cost_price_at_order_time != null ? cost_price_at_order_time : 0.0;
  }

  public void setCostPriceAtOrderTime(Double costPriceAtOrderTime) {
    this.cost_price_at_order_time = costPriceAtOrderTime;
  }

  public String getSpecialInstructions() {
    return special_instructions;
  }

  public void setSpecialInstructions(String specialInstructions) {
    this.special_instructions = specialInstructions;
  }

  public OrderItemStatus getItemStatus() {
    return itemStatus;
  }

  public void setItemStatus(OrderItemStatus itemStatus) {
    this.itemStatus = itemStatus;
  }
}
