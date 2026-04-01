package uk.ac.rhul.cs2810.team28.controller.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.payment.BillStatus;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.service.payment.PaymentService;

@RestController
@RequestMapping("/api/orders")
public class PaymentController {

  private final TableRepository tableRepository;
  private final OrderRepository orderRepository;
  private final PaymentService paymentService;

  /**
   * Constructs the payment controller with required repositories and payment
   * service.
   *
   * @param tableRepository repository for restaurant tables
   * @param orderRepository repository for orders
   * @param paymentService  service handling payment operations
   */
  public PaymentController(TableRepository tableRepository, OrderRepository orderRepository,
      PaymentService paymentService) {
    this.tableRepository = tableRepository;
    this.orderRepository = orderRepository;
    this.paymentService = paymentService;
  }

  /**
   * Returns the bill for a table including all non-cancelled order items.
   *
   * @param tableId Long table identifier
   * @return bill payload or 404 if table does not exist
   */
  @GetMapping("/{tableId}/bill")
  public ResponseEntity<Map<String, Object>> getBill(@PathVariable long tableId) {
    RestaurantTable table = tableRepository.findById(tableId).orElse(null);
    if (table == null)
      return ResponseEntity.notFound().build();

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

  /**
   * Marks all active orders for a table as ready to pay and notifies the assigned
   * waiter.
   *
   * @param tableId Long table identifier
   * @return status payload, or error if table/order state is invalid
   */
  @PostMapping("/{tableId}/request-payment")
  public ResponseEntity<Map<String, Object>> requestPayment(@PathVariable long tableId) {
    RestaurantTable table = tableRepository.findById(tableId).orElse(null);
    if (table == null)
      return ResponseEntity.notFound().build();

    List<Order> ordersToUpdate = orderRepository.findByTableNumber(table.getTableNumber()).stream()
        .filter(order -> order.getOrderStatus() != OrderStatus.CANCELLED)
        .collect(Collectors.toList());

    if (ordersToUpdate.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of(
          "tableId", tableId,
          "message", "No active orders found for this table."));
    }

    ordersToUpdate.forEach(order -> {
      order.setOrderStatus(OrderStatus.READY_TO_PAY);
      order.setUpdatedAt(LocalDateTime.now());
    });
    orderRepository.saveAll(ordersToUpdate);

    table.setPaymentRequested(true);
    tableRepository.save(table);

    paymentService.notifyWaiterTableReady(tableId);

    return ResponseEntity.ok(Map.of(
        "tableId", tableId,
        "event", "TABLE_READY_TO_PAY",
        "paymentRequested", true,
        "status", OrderStatus.READY_TO_PAY.name(),
        "message", "Payment requested and waiter notified."));
  }

  /**
   * Creates or updates a payment record for an order.
   *
   * @param orderId Long order identifier
   * @param payload request body containing payment amount
   * @return created payment payload or 400 if request is invalid
   */
  @PostMapping("/{orderId}/payment")
  public ResponseEntity<Map<String, Object>> createPayment(@PathVariable long orderId,
      @RequestBody Map<String, Object> payload) {
    try {
      Object amountValue = payload == null ? null : payload.get("amount");
      if (amountValue == null) {
        return ResponseEntity.badRequest().body(Map.of("message", "amount is required"));
      }

      double amount = Double.parseDouble(amountValue.toString());
      Payment payment = paymentService.createPayment(orderId, amount);

      Map<String, Object> response = new HashMap<>();
      response.put("paymentId", payment.getId());
      response.put("orderId", orderId);
      response.put("amount", roundToTwoDecimals(payment.getAmount() == null ? 0 : payment.getAmount()));
      response.put("method", payment.getMethod() == null ? null : payment.getMethod().name());
      response.put("status", payment.getStatus() == null ? null : payment.getStatus().name());
      response.put("paymentIntentId", payment.getPaymentIntentId());
      response.put("clientSecret", payment.getTransactionId());

      return ResponseEntity.ok(response);
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    } catch (IllegalStateException ex) {
      return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
  }

  /**
   * Confirms payment initiation for an order by moving payment status to
   * PROCESSING.
   *
   * @param orderId Long order id
   * @return updated payment payload or 400 if payment/order does not exist
   */
  @PostMapping("/{orderId}/payment/confirm")
  public ResponseEntity<Map<String, Object>> confirmPayment(
      @PathVariable long orderId,
      @RequestBody(required = false) Map<String, Object> payload) {
    try {
      String paymentIntentId = payload == null || payload.get("paymentIntentId") == null
          ? null
          : payload.get("paymentIntentId").toString();
      String paymentMethodId = payload == null || payload.get("paymentMethodId") == null
          ? null
          : payload.get("paymentMethodId").toString();
      Payment payment = paymentService.confirmPayment(orderId, paymentIntentId, paymentMethodId);

      Map<String, Object> response = new HashMap<>();
      response.put("paymentId", payment.getId());
      response.put("orderId", orderId);
      response.put("amount", roundToTwoDecimals(payment.getAmount() == null ? 0 : payment.getAmount()));
      response.put("method", payment.getMethod() == null ? null : payment.getMethod().name());
      response.put("status", payment.getStatus() == null ? null : payment.getStatus().name());
      response.put("paymentIntentId", payment.getPaymentIntentId());
      response.put("clientSecret", payment.getTransactionId());

      return ResponseEntity.ok(response);
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    } catch (IllegalStateException ex) {
      return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
  }

  /**
   * Converts a single order item into a bill item payload with unit and line
   * totals.
   *
   * @param item orderitem to convert
   * @return map representation of a bill item
   */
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

  /**
   * Resolves the bill status for a table based on associated order and payment
   * states.
   *
   * @param orders List of orders associated with the table
   * @return computed bill status
   */
  private BillStatus resolveBillStatus(List<Order> orders) {
    if (orders.isEmpty())
      return BillStatus.OPEN;

    boolean allPaid = orders.stream()
        .allMatch(order -> order.getPayment() != null && order.getPayment().getStatus() == PaymentStatus.PAID);

    if (allPaid)
      return BillStatus.PAID;

    boolean anyReadyToPay = orders.stream()
        .map(Order::getOrderStatus)
        .anyMatch(status -> status == OrderStatus.SERVED
            || status == OrderStatus.READY
            || status == OrderStatus.READY_TO_PAY);

    if (anyReadyToPay)
      return BillStatus.READY_TO_PAY;

    return BillStatus.OPEN;
  }

  /**
   * Rounds a double value to two decimal places.
   *
   * @param value Double value to round
   * @return the rounded value
   */
  private double roundToTwoDecimals(double value) {
    return BigDecimal.valueOf(value)
        .setScale(2, RoundingMode.HALF_UP)
        .doubleValue();
  }
}