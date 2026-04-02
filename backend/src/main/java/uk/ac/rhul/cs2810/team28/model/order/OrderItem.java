package uk.ac.rhul.cs2810.team28.model.order;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;

/**
 * Entity Representing the order-item table.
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

  /**
   * Default constructor.
   */
  public OrderItem() {
  }

  /**
   * Gets the order item ID.
   * 
   * @return order item ID
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets the order item ID.
   * 
   * @param id order item ID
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
   * Gets the menu item.
   * 
   * @return menu item
   */
  public MenuItem getMenuItem() {
    return menuItem;
  }

  /**
   * Sets the menu item.
   * 
   * @param menuItem menu item
   */
  public void setMenuItem(MenuItem menuItem) {
    this.menuItem = menuItem;
  }

  /**
   * Gets the quantity.
   * 
   * @return quantity
   */
  public Integer getQuantity() {
    return quantity;
  }

  /**
   * Sets the quantity.
   * 
   * @param quantity quantity
   */
  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  /**
   * Gets the price at order time.
   * 
   * @return price at order time
   */
  public Double getPriceAtOrderTime() {
    return price_at_order_time;
  }

  /**
   * Sets the price at order time.
   * 
   * @param priceAtOrderTime price at order time
   */
  public void setPriceAtOrderTime(Double priceAtOrderTime) {
    this.price_at_order_time = priceAtOrderTime;
  }

  /**
   * Gets the cost price at order time.
   * 
   * @return cost price at order time
   */
  public Double getCostPriceAtOrderTime() {
    return cost_price_at_order_time != null ? cost_price_at_order_time : 0.0;
  }

  /**
   * Sets the cost price at order time.
   * 
   * @param costPriceAtOrderTime cost price at order time
   */
  public void setCostPriceAtOrderTime(Double costPriceAtOrderTime) {
    this.cost_price_at_order_time = costPriceAtOrderTime;
  }

  /**
   * Gets the special instructions.
   * 
   * @return special instructions
   */
  public String getSpecialInstructions() {
    return special_instructions;
  }

  /**
   * Sets the special instructions.
   * 
   * @param specialInstructions special instructions
   */
  public void setSpecialInstructions(String specialInstructions) {
    this.special_instructions = specialInstructions;
  }

  /**
   * Gets the item status.
   * 
   * @return item status
   */
  public OrderItemStatus getItemStatus() {
    return itemStatus;
  }

  /**
   * Sets the item status.
   * 
   * @param itemStatus item status
   */
  public void setItemStatus(OrderItemStatus itemStatus) {
    this.itemStatus = itemStatus;
  }
}
