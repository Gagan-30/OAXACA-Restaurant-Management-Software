package uk.ac.rhul.cs2810.team28.controller.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.payment.BillStatus;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;

@RestController
@RequestMapping("/api/orders")
public class PaymentController {

  private final TableRepository tableRepository;
  private final OrderRepository orderRepository;

  public PaymentController(TableRepository tableRepository, OrderRepository orderRepository) {
    this.tableRepository = tableRepository;
    this.orderRepository = orderRepository;
  }

  @GetMapping("/{tableId}/bill")
  public ResponseEntity<Map<String, Object>> getBill(@PathVariable long tableId) {
    RestaurantTable table = tableRepository.findById(tableId).orElse(null);
    if (table == null) return ResponseEntity.notFound().build();

    List<Order> orders = orderRepository.findByTableNumber(table.getTableNumber());

    List<Map<String, Object>> items = orders.stream()
        .flatMap(order -> order.getOrderItems().stream())
        .filter(item -> item.getItemStatus() != OrderItemStatus.CANCELLED)
        .map(this::toBillItem)
        .collect(Collectors.toList());

    double totalAmount = items.stream().mapToDouble(item -> (double) item.get("lineTotal")).sum();

    Map<String, Object> response = Map.of(
        "tableId", tableId,
        "items", items,
        "totalAmount", roundToTwoDecimals(totalAmount),
        "status", resolveBillStatus(orders).name());

    return ResponseEntity.ok(response);
  }

  private Map<String, Object> toBillItem(OrderItem item) {
    double quantity = item.getQuantity() == null ? 0 : item.getQuantity();
    double unitPrice = item.getPriceAtOrderTime() == null ? 0 : item.getPriceAtOrderTime();
    double lineTotal = quantity * unitPrice;

    return Map.of(
        "orderItemId", item.getId(),
        "menuItemId", item.getMenuItem() == null ? 0L : item.getMenuItem().getId(),
        "name", item.getMenuItem() == null ? "" : item.getMenuItem().getName(),
        "quantity", item.getQuantity() == null ? 0 : item.getQuantity(),
        "unitPrice", roundToTwoDecimals(unitPrice),
        "lineTotal", roundToTwoDecimals(lineTotal));
  }

  private BillStatus resolveBillStatus(List<Order> orders) {
    if (orders.isEmpty()) return BillStatus.OPEN;

    boolean allPaid = orders.stream()
        .allMatch(order -> order.getPayment() != null && order.getPayment().getStatus() == PaymentStatus.PAID);

    if (allPaid) return BillStatus.PAID;

    boolean anyReadyToPay = orders.stream()
        .map(Order::getOrderStatus)
        .anyMatch(status -> status == OrderStatus.SERVED || status == OrderStatus.READY);

    if (anyReadyToPay) return BillStatus.READY_TO_PAY;

    return BillStatus.OPEN;
  }

  private double roundToTwoDecimals(double value) {
    return BigDecimal.valueOf(value)
        .setScale(2, RoundingMode.HALF_UP)
        .doubleValue();
  }
}