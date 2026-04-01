package uk.ac.rhul.cs2810.team28.service.payment;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.stripe.model.PaymentIntent;

import uk.ac.rhul.cs2810.team28.model.notification.NotificationType;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentMethod;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.payment.PaymentRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private TableRepository tableRepository;
    @Mock private NotificationService notificationService;
    @Mock private StripePaymentService stripePaymentService;

    @InjectMocks
    private PaymentService paymentService;

    private Order testOrder;
    private Payment testPayment;
    private RestaurantTable testTable;
    private User testCustomer;
    private User testWaiter;
    private PaymentIntent mockIntent;

    @BeforeEach
    void setUp() {
        testCustomer = new User();
        ReflectionTestUtils.setField(testCustomer, "id", 1L);

        testWaiter = new User();
        ReflectionTestUtils.setField(testWaiter, "id", 2L);

        testTable = new RestaurantTable();
        ReflectionTestUtils.setField(testTable, "id", 10L);
        testTable.setTableNumber(5);
        testTable.setAssignedWaiter(testWaiter);

        testOrder = new Order();
        ReflectionTestUtils.setField(testOrder, "id", 100L);
        testOrder.setTable(testTable);
        testOrder.setUser(testCustomer);

        testPayment = new Payment(testOrder, 50.0, PaymentMethod.STRIPE_TEST);
        ReflectionTestUtils.setField(testPayment, "id", 500L);
        testPayment.setPaymentIntentId("pi_existing123");

        mockIntent = mock(PaymentIntent.class);
    }

    // ==========================================
    // CREATE PAYMENT TESTS
    // ==========================================

    @Test
    void createPayment_InvalidAmount_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> paymentService.createPayment(100L, null));
        assertThrows(IllegalArgumentException.class, () -> paymentService.createPayment(100L, 0.0));
        assertThrows(IllegalArgumentException.class, () -> paymentService.createPayment(100L, -10.0));
    }

    @Test
    void createPayment_OrderNotFound_ThrowsException() {
        when(orderRepository.findById(100L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> paymentService.createPayment(100L, 50.0));
    }

    @Test
    void createPayment_NewPayment_StripeSuccess() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        when(mockIntent.getId()).thenReturn("pi_new123");
        when(mockIntent.getClientSecret()).thenReturn("secret_123");
        when(stripePaymentService.createStripePaymentIntent(any())).thenReturn(mockIntent);

        Payment result = paymentService.createPayment(100L, 50.0);

        assertEquals("pi_new123", result.getPaymentIntentId());
        assertEquals("secret_123", result.getTransactionId());
        assertEquals(PaymentStatus.PROCESSING, result.getStatus());
        verify(stripePaymentService).createStripePaymentIntent(any());
    }

    @Test
    void createPayment_StripeDisabledFallback() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        // Throw exception mimicking disabled stripe
        when(stripePaymentService.createStripePaymentIntent(any()))
                .thenThrow(new IllegalStateException("Stripe is disabled in configuration"));

        Payment result = paymentService.createPayment(100L, 50.0);

        assertTrue(result.getPaymentIntentId().startsWith("pi_mock_"));
        assertEquals(PaymentStatus.PROCESSING, result.getStatus());
    }

    @Test
    void createPayment_RealStripeError_BubblesUp() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        // Throw an exception that does NOT contain "disabled" or "configured"
        when(stripePaymentService.createStripePaymentIntent(any()))
                .thenThrow(new IllegalStateException("API Key Invalid"));

        assertThrows(IllegalStateException.class, () -> paymentService.createPayment(100L, 50.0));
    }

    @Test
    void createPayment_NullStripeMessage_BubblesUp() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        // Mock IllegalStateException with strictly null message
        IllegalStateException mockEx = mock(IllegalStateException.class);
        when(mockEx.getMessage()).thenReturn(null);
        when(stripePaymentService.createStripePaymentIntent(any())).thenThrow(mockEx);

        assertThrows(IllegalStateException.class, () -> paymentService.createPayment(100L, 50.0));
    }

    @Test
    void createPayment_ConfiguredMessage_StripeDisabledFallback() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        // Throw exception mimicking missing keys
        when(stripePaymentService.createStripePaymentIntent(any()))
                .thenThrow(new IllegalStateException("Stripe is not configured correctly"));

        Payment result = paymentService.createPayment(100L, 50.0);

        assertTrue(result.getPaymentIntentId().startsWith("pi_mock_"));
        assertEquals(PaymentStatus.PROCESSING, result.getStatus());
    }

    // ==========================================
    // CONFIRM PAYMENT TESTS
    // ==========================================

    @Test
    void confirmPayment_PaymentNotFound_ThrowsException() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> paymentService.confirmPayment(100L, "pi_123", "pm_123"));
    }

    @Test
    void confirmPayment_NoIntentIdProvided_UsesExistingIntent() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(mockIntent.getId()).thenReturn("pi_existing123");
        when(mockIntent.getStatus()).thenReturn("succeeded");
        when(stripePaymentService.confirmStripePayment("pi_existing123", "pm_123")).thenReturn(mockIntent);
        when(paymentRepository.save(any())).thenReturn(testPayment);

        // Pass null for intentId to force it to use the one stored in testPayment
        Payment result = paymentService.confirmPayment(100L, null, "pm_123");
        assertEquals(PaymentStatus.PAID, result.getStatus());
    }

    @Test
    void confirmPayment_BlankIntentIdProvided_UsesExistingIntent() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(mockIntent.getId()).thenReturn("pi_existing123");
        when(mockIntent.getStatus()).thenReturn("succeeded");
        when(stripePaymentService.confirmStripePayment("pi_existing123", "pm_123")).thenReturn(mockIntent);
        when(paymentRepository.save(any())).thenReturn(testPayment);

        // Pass blank for intentId to force it to use the one stored in testPayment
        Payment result = paymentService.confirmPayment(100L, "  ", "pm_123");
        assertEquals(PaymentStatus.PAID, result.getStatus());
    }

    @Test
    void confirmPayment_NoIntentIdAvailable_ThrowsException() {
        testPayment.setPaymentIntentId(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));

        // Pass null, and payment also has null
        assertThrows(IllegalArgumentException.class, () -> paymentService.confirmPayment(100L, null, "pm_123"));
    }

    @Test
    void confirmPayment_BlankIntentIdAvailable_ThrowsException() {
        testPayment.setPaymentIntentId("   ");
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));

        // Pass blank, and payment also has blank
        assertThrows(IllegalArgumentException.class, () -> paymentService.confirmPayment(100L, "  ", "pm_123"));
    }

    @Test
    void confirmPayment_NullStripeMessage_BubblesUp() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));

        // Mock IllegalStateException with strictly null message
        IllegalStateException mockEx = mock(IllegalStateException.class);
        when(mockEx.getMessage()).thenReturn(null);
        when(stripePaymentService.confirmStripePayment(any(), any())).thenThrow(mockEx);

        assertThrows(IllegalStateException.class, () -> paymentService.confirmPayment(100L, "pi_123", "pm_123"));
    }

    @Test
    void confirmPayment_StripeSucceeded_NotifiesUsers() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(mockIntent.getId()).thenReturn("pi_123");
        when(mockIntent.getStatus()).thenReturn("succeeded");
        when(stripePaymentService.confirmStripePayment("pi_123", "pm_123")).thenReturn(mockIntent);
        when(paymentRepository.save(any())).thenReturn(testPayment);

        Payment result = paymentService.confirmPayment(100L, "pi_123", "pm_123");

        assertEquals(PaymentStatus.PAID, result.getStatus());
        // Verify customer and waiter were both notified
        verify(notificationService).createAndDispatchNotification(eq(1L), anyString(), eq(NotificationType.ORDER_STATUS_CHANGED));
        verify(notificationService).createAndDispatchNotification(eq(2L), anyString(), eq(NotificationType.ORDER_STATUS_CHANGED));
    }

    @Test
    void confirmPayment_StripeNotSucceeded_SetsProcessing() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(mockIntent.getId()).thenReturn("pi_123");
        when(mockIntent.getStatus()).thenReturn("requires_action");
        when(stripePaymentService.confirmStripePayment("pi_123", "pm_123")).thenReturn(mockIntent);
        when(paymentRepository.save(any())).thenReturn(testPayment);

        Payment result = paymentService.confirmPayment(100L, "pi_123", "pm_123");

        assertEquals(PaymentStatus.PROCESSING, result.getStatus());
        // Verify nobody was notified yet
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    @Test
    void confirmPayment_StripeDisabledFallback() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any()))
                .thenThrow(new IllegalStateException("Stripe not configured"));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        Payment result = paymentService.confirmPayment(100L, "pi_123", "pm_123");

        assertEquals(PaymentStatus.PAID, result.getStatus());
        assertEquals("pi_123", result.getPaymentIntentId());
        // Verify notifications fired
        verify(notificationService, times(2)).createAndDispatchNotification(anyLong(), anyString(), any());
    }

    @Test
    void confirmPayment_RealStripeError_BubblesUp() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any()))
                .thenThrow(new IllegalStateException("Card Declined"));

        assertThrows(IllegalStateException.class, () -> paymentService.confirmPayment(100L, "pi_123", "pm_123"));
    }

    // ==========================================
    // NOTIFY PAYMENT SUCCESS EDGE CASES
    // ==========================================

    @Test
    void notifyPaymentSuccess_OrderNull_ReturnsEarly() {
        // Triggered via confirmPayment fallback
        testPayment.setOrder(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any())).thenThrow(new IllegalStateException("disabled"));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.confirmPayment(100L, "pi_123", "pm_123");
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    @Test
    void notifyPaymentSuccess_UserAndWaiterIdsNull_DoesNotNotify() {
        ReflectionTestUtils.setField(testCustomer, "id", null);
        ReflectionTestUtils.setField(testWaiter, "id", null);

        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any())).thenThrow(new IllegalStateException("disabled"));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.confirmPayment(100L, "pi_123", "pm_123");
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    @Test
    void notifyPaymentSuccess_UserNull_DoesNotNotifyCustomer() {
        testOrder.setUser(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any())).thenThrow(new IllegalStateException("disabled"));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.confirmPayment(100L, "pi_123", "pm_123");
        // Verify customer (ID 1L) NOT notified
        verify(notificationService, never()).createAndDispatchNotification(eq(1L), anyString(), any());
        // Waiter (ID 2L) still notified if valid
        verify(notificationService).createAndDispatchNotification(eq(2L), anyString(), any());
    }

    @Test
    void notifyPaymentSuccess_TableNull_DoesNotNotifyWaiterIssues() {
        testOrder.setTable(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any())).thenThrow(new IllegalStateException("disabled"));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.confirmPayment(100L, "pi_123", "pm_123");
        // Customer (ID 1L) still notified if valid
        verify(notificationService).createAndDispatchNotification(eq(1L), anyString(), any());
        // Waiter (ID 2L) NOT notified
        verify(notificationService, never()).createAndDispatchNotification(eq(2L), anyString(), any());
    }

    @Test
    void notifyPaymentSuccess_WaiterNull_DoesNotNotifyWaiter() {
        testTable.setAssignedWaiter(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(stripePaymentService.confirmStripePayment(any(), any())).thenThrow(new IllegalStateException("disabled"));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.confirmPayment(100L, "pi_123", "pm_123");
        // Customer still notified if valid
        verify(notificationService).createAndDispatchNotification(eq(1L), anyString(), eq(NotificationType.ORDER_STATUS_CHANGED));
        // Waiter not notified
        verify(notificationService, never()).createAndDispatchNotification(eq(2L), anyString(), any());
    }

    // ==========================================
    // MARK ORDER PAID TESTS
    // ==========================================

    @Test
    void markOrderPaid_PaymentNotFound_ThrowsException() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> paymentService.markOrderPaid(100L));
    }

    @Test
    void markOrderPaid_Success_NotifiesWaiter() {
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any())).thenReturn(testPayment);
        when(tableRepository.findById(10L)).thenReturn(Optional.of(testTable));

        paymentService.markOrderPaid(100L);

        assertEquals(PaymentStatus.PAID, testPayment.getStatus());
        verify(notificationService).createAndDispatchNotification(eq(2L), anyString(), eq(NotificationType.TABLE_READY_TO_PAY));
    }

    @Test
    void markOrderPaid_Success_NoTable_DoesNotNotify() {
        testOrder.setTable(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.markOrderPaid(100L);
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    @Test
    void markOrderPaid_OrderNull_DoesNotNotifyWaiter() {
        testPayment.setOrder(null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.markOrderPaid(100L);
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    @Test
    void markOrderPaid_TableIdNull_DoesNotNotifyWaiter() {
        ReflectionTestUtils.setField(testTable, "id", null);
        when(paymentRepository.findByOrderId(100L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any())).thenReturn(testPayment);

        paymentService.markOrderPaid(100L);
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    // ==========================================
    // NOTIFY WAITER TESTS
    // ==========================================

    @Test
    void notifyWaiterTableReady_TableNotFound_ThrowsException() {
        when(tableRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> paymentService.notifyWaiterTableReady(99L));
    }

    @Test
    void notifyWaiterTableReady_NoAssignedWaiter_ReturnsEarly() {
        testTable.setAssignedWaiter(null);
        when(tableRepository.findById(10L)).thenReturn(Optional.of(testTable));

        paymentService.notifyWaiterTableReady(10L);
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }

    @Test
    void notifyWaiterTableReady_WaiterIdNull_DoesNotNotify() {
        ReflectionTestUtils.setField(testWaiter, "id", null);
        when(tableRepository.findById(10L)).thenReturn(Optional.of(testTable));

        paymentService.notifyWaiterTableReady(10L);
        verify(notificationService, never()).createAndDispatchNotification(any(), anyString(), any());
    }
}