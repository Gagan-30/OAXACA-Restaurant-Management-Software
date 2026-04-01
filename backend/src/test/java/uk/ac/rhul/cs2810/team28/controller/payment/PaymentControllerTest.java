package uk.ac.rhul.cs2810.team28.controller.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderItemStatus;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentMethod;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.service.payment.PaymentService;

/**
 * Tests payment endpoints in PaymentController.
 */
class PaymentControllerTest {

  private TableRepository tableRepository;
  private OrderRepository orderRepository;
  private PaymentService paymentService;
  private PaymentController paymentController;

  private RestaurantTable testTable;
  private Order testOrder;
  private OrderItem testOrderItem;
  private Payment testPayment;

  @BeforeEach
  void setUp() {
    tableRepository = mock(TableRepository.class);
    orderRepository = mock(OrderRepository.class);
    paymentService = mock(PaymentService.class);
    paymentController = new PaymentController(tableRepository, orderRepository, paymentService);

    testTable = new RestaurantTable();
    ReflectionTestUtils.setField(testTable, "id", 1L);
    testTable.setTableNumber(5);
    testTable.setOccupied(true);

    testOrder = new Order();
    ReflectionTestUtils.setField(testOrder, "id", 100L);
    testOrder.setTableNumber(5);
    testOrder.setOrderStatus(OrderStatus.SERVED);
    testOrder.setTotalPrice(50.00);

    testOrderItem = new OrderItem();
    ReflectionTestUtils.setField(testOrderItem, "id", 1000L);
    testOrderItem.setQuantity(2);
    testOrderItem.setPriceAtOrderTime(25.00);
    testOrderItem.setItemStatus(OrderItemStatus.PENDING);

    testOrder.getOrderItems().clear();
    testOrder.addOrderItem(testOrderItem);

    testPayment = new Payment(testOrder, 50.00, PaymentMethod.CARD);
    ReflectionTestUtils.setField(testPayment, "id", 500L);
    testPayment.setStatus(PaymentStatus.PAID);
    testPayment.setPaymentIntentId("pi_123");
    testPayment.setTransactionId("secret_123");
  }

  // GET BILL
  // test 1 - return order with correct fields
  @Test
  void getBill_valid() {
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(1L, response.getBody().get("tableId"));
    assertTrue(response.getBody().containsKey("items"));
  }

  // test 2 - 404 error when table isn't found
  @Test
  void getBill_tableNotFound_returnsNotFound() {
    when(tableRepository.findById(99L)).thenReturn(Optional.empty());

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  // test 3 - cancelled item not included in final bill
  @Test
  @SuppressWarnings("unchecked")
  void getBill_excludeCancelledItems() {
    testOrderItem.setItemStatus(OrderItemStatus.CANCELLED);
    testOrder.getOrderItems().clear();
    testOrder.addOrderItem(testOrderItem);

    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    List<Map<String, Object>> items = (List<Map<String, Object>>) response.getBody().get("items");
    assertTrue(items.isEmpty());
  }

  // test 4 - returns PAID status when successful
  @Test // Test 4
  void getBill_paidOrder_returnsPaidStatus() {
    Payment paidPayment = new Payment(testOrder, 50.00, PaymentMethod.CARD);
    paidPayment.setStatus(PaymentStatus.PAID);
    ReflectionTestUtils.setField(testOrder, "payment", paidPayment);

    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("PAID", response.getBody().get("status"));
  }

  // test 5 - OPEN status where there is not orders
  @Test
  void getBill_noOrders_returnsOpenStatus() {
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of());

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("OPEN", response.getBody().get("status"));
  }

  // test 6 - READY_TO_PAY status when order is ready to be paid(RTP)
  @Test
  void getBill_ready_returnsRTPStatus() {
    testOrder.setOrderStatus(OrderStatus.READY_TO_PAY);

    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("READY_TO_PAY", response.getBody().get("status"));
  }

  // test 7 - OPEN status (OS) when order exists but not ready yet (IN_PROGRESS)
  @Test
  void getBill_NotReady_returnsOS() {
    testOrder.setOrderStatus(OrderStatus.IN_PROGRESS);

    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("OPEN", response.getBody().get("status"));
  }

  // Request payments
  // test 8- valid request payment when table has an active order(TABLE_READY_TO_PAY)
  @Test
  void requestPayment_tableActive_success() {
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));
    when(orderRepository.saveAll(anyList())).thenReturn(List.of(testOrder));
    when(tableRepository.save(any(RestaurantTable.class))).thenReturn(testTable);
    doNothing().when(paymentService).notifyWaiterTableReady(1L);

    ResponseEntity<Map<String, Object>> response = paymentController.requestPayment(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("TABLE_READY_TO_PAY", response.getBody().get("event"));
    verify(paymentService).notifyWaiterTableReady(1L);
  }

  // test 9 - 404 error when table isn't found for payment request
  @Test
  void requestPayment_tableNotFound_notFound() {
    when(tableRepository.findById(99L)).thenReturn(Optional.empty());

    ResponseEntity<Map<String, Object>> response = paymentController.requestPayment(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  // test 10 - BAD_REQUEST if there's no active payments
  @Test
  void requestPayment_noActiveOrders_badRequest() {
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of());

    ResponseEntity<Map<String, Object>> response = paymentController.requestPayment(1L);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // Create Payments
  // test 11 - successful payment created
  @Test
  void createPayment_validAmount_payment() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("amount", 50.00);

    when(paymentService.createPayment(eq(100L), eq(50.00))).thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(500L, response.getBody().get("paymentId"));
    assertEquals("CARD", response.getBody().get("method"));
  }

  // test 12 - returns clientSecret as response
  @Test
  void createPayment_clientSecret() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("amount", 50.00);

    when(paymentService.createPayment(eq(100L), eq(50.00))).thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("secret_123", response.getBody().get("clientSecret"));
  }

  // test 13 - BAD_REQUEST if amount is missing
  @Test
  void createPayment_missingAmount_badRequest() {
    Map<String, Object> payload = new HashMap<>();

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("amount is required", response.getBody().get("message"));
  }

  // test 14- BAD_REQUEST if payload is null
  @Test
  void createPayment_nullPayload_badRequest() {
    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, null);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("amount is required", response.getBody().get("message"));
  }

  // test 15- BAD_REQUEST if string is invalid
  @Test
  void createPayment_invalidAmountString_badRequest() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("amount", "abc");

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // test 16- BAD_REQUEST when IllegalArgumentException
  @Test
  void createPayment_illegalArgumentException_badRequest() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("amount", 50.00);

    when(paymentService.createPayment(eq(100L), eq(50.00)))
        .thenThrow(new IllegalArgumentException("Invalid amount"));

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // test 17- BAD_REQUEST when IllegalStateException
  @Test
  void createPayment_illegalStateException_badRequest() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("amount", 50.00);

    when(paymentService.createPayment(eq(100L), eq(50.00)))
        .thenThrow(new IllegalStateException("Payment processing failed"));

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // Confirms payment
  // test 18 - Confirm valid payment
  @Test
  void confirmPayment_validRequest_success() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("paymentIntentId", "pi_123");
    payload.put("paymentMethodId", "pm_456");

    when(paymentService.confirmPayment(eq(100L), eq("pi_123"), eq("pm_456")))
        .thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("PAID", response.getBody().get("status"));
  }

  // test 19 - clientSecret confirm payment
  @Test
  void confirmPayment_clientSecret() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("paymentIntentId", "pi_123");

    when(paymentService.confirmPayment(eq(100L), eq("pi_123"), isNull()))
        .thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("secret_123", response.getBody().get("clientSecret"));
  }

  // test 20 - confirms payment without payload
  @Test // Test 20
  void confirmPayment_noPayload_success() {
    when(paymentService.confirmPayment(eq(100L), isNull(), isNull())).thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, null);

    assertEquals(HttpStatus.OK, response.getStatusCode());
  }

  // test 21 - confirms payment with empty payload
  @Test
  void confirmPayment_emptyPayload_success() {
    Map<String, Object> payload = new HashMap<>();

    when(paymentService.confirmPayment(eq(100L), isNull(), isNull())).thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
  }

  // test 22 payment confirmed with paymentIntentId only
  @Test
  void confirmPayment_paymentIntentIdOnly_success() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("paymentIntentId", "pi_123");

    when(paymentService.confirmPayment(eq(100L), eq("pi_123"), isNull())).thenReturn(testPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
  }

  /**
   * Returns bad request when confirmPayment throws IllegalArgumentException.
   */
  @Test // Test 23
  void confirmPayment_illegalArgumentException_badRequest() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("paymentIntentId", "pi_123");

    when(paymentService.confirmPayment(eq(100L), eq("pi_123"), isNull()))
        .thenThrow(new IllegalArgumentException("Invalid payment intent"));

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // test 24 - BAD_REQUEST when confirmPayment throws an IllegalStateException
  @Test
  void confirmPayment_illegalStateException_badRequest() {
    Map<String, Object> payload = new HashMap<>();
    payload.put("paymentIntentId", "pi_123");

    when(paymentService.confirmPayment(eq(100L), eq("pi_123"), isNull()))
        .thenThrow(new IllegalStateException("Stripe error"));

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  // test 25 - items with null fields in toBillItem
  @Test
  @SuppressWarnings("unchecked")
  void getBill_itemsWithNullFields_returnsProperPayload() {
    OrderItem nullFieldsItem = new OrderItem();
    ReflectionTestUtils.setField(nullFieldsItem, "id", 2000L);
    nullFieldsItem.setQuantity(null);
    nullFieldsItem.setPriceAtOrderTime(null);
    nullFieldsItem.setMenuItem(null);
    nullFieldsItem.setItemStatus(OrderItemStatus.PENDING);

    testOrder.getOrderItems().clear();
    testOrder.addOrderItem(nullFieldsItem);

    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    List<Map<String, Object>> items = (List<Map<String, Object>>) response.getBody().get("items");
    Map<String, Object> item = items.get(0);
    assertEquals(0.0, item.get("unitPrice"));
    assertEquals(0.0, item.get("lineTotal"));
    assertEquals(0L, item.get("menuItemId"));
    assertEquals("", item.get("name"));
  }

  // test 26 - Mixed payment statuses in resolveBillStatus
  @Test
  void getBill_mixedPaymentStatuses_returnsReadyToPay() {
    Order unpaidOrder = new Order();
    unpaidOrder.setOrderStatus(OrderStatus.SERVED);
    
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(testOrder, unpaidOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("READY_TO_PAY", response.getBody().get("status"));
  }

  // test 27 - resolveBillStatus with SERVED and READY statuses
  @Test
  void getBill_servedAndReadyOrders_returnsReadyToPay() {
    Order servedOrder = new Order();
    servedOrder.setOrderStatus(OrderStatus.SERVED);
    Order readyOrder = new Order();
    readyOrder.setOrderStatus(OrderStatus.READY);
    
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(servedOrder, readyOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.getBill(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("READY_TO_PAY", response.getBody().get("status"));
  }

  // test 28- requestPayment filter for cancelled orders
  @Test
  void requestPayment_skipsCancelledOrders() {
    Order cancelledOrder = new Order();
    cancelledOrder.setOrderStatus(OrderStatus.CANCELLED);
    
    when(tableRepository.findById(1L)).thenReturn(Optional.of(testTable));
    when(orderRepository.findByTableNumber(5)).thenReturn(List.of(cancelledOrder));

    ResponseEntity<Map<String, Object>> response = paymentController.requestPayment(1L);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("No active orders found for this table.", response.getBody().get("message"));
  }

  // test 29 - createPayment with null fields on payment object
  @Test
  void createPayment_paymentWithNullFields_returnsOk() {
    Map<String, Object> payload = Map.of("amount", 50.00);
    Payment nullFieldsPayment = new Payment();
    ReflectionTestUtils.setField(nullFieldsPayment, "id", 999L);
    nullFieldsPayment.setAmount(null);
    nullFieldsPayment.setMethod(null);
    nullFieldsPayment.setStatus(null);

    when(paymentService.createPayment(eq(100L), anyDouble())).thenReturn(nullFieldsPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.createPayment(100L, payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(0.0, response.getBody().get("amount"));
    assertEquals(null, response.getBody().get("method"));
    assertEquals(null, response.getBody().get("status"));
  }

  // test 30 - confirmPayment with null fields on payment object
  @Test
  void confirmPayment_paymentWithNullFields_returnsOk() {
    Payment nullFieldsPayment = new Payment();
    ReflectionTestUtils.setField(nullFieldsPayment, "id", 999L);
    nullFieldsPayment.setAmount(null);
    nullFieldsPayment.setMethod(null);
    nullFieldsPayment.setStatus(null);

    when(paymentService.confirmPayment(eq(100L), isNull(), isNull())).thenReturn(nullFieldsPayment);

    ResponseEntity<Map<String, Object>> response = paymentController.confirmPayment(100L, null);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(0.0, response.getBody().get("amount"));
    assertEquals(null, response.getBody().get("method"));
    assertEquals(null, response.getBody().get("status"));
  }
}