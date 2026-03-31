package uk.ac.rhul.cs2810.team28.service.payment;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.stripe.exception.ApiException;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentConfirmParams;
import com.stripe.param.PaymentIntentCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;

@ExtendWith(MockitoExtension.class)
class StripePaymentServiceTest {

    @InjectMocks
    private StripePaymentService stripePaymentService;

    private Payment testPayment;
    private PaymentIntent mockIntent;

    @BeforeEach
    void setUp() {
        // Initialize valid default configurations
        ReflectionTestUtils.setField(stripePaymentService, "stripeEnabled", true);
        ReflectionTestUtils.setField(stripePaymentService, "stripeSecretKey", "sk_test_123");
        ReflectionTestUtils.setField(stripePaymentService, "stripeCurrency", "gbp");

        // Set up a dummy order and payment
        Order testOrder = new Order();
        ReflectionTestUtils.setField(testOrder, "id", 100L);

        testPayment = new Payment();
        ReflectionTestUtils.setField(testPayment, "id", 200L);
        testPayment.setOrder(testOrder);
        testPayment.setAmount(15.50); // £15.50

        mockIntent = mock(PaymentIntent.class);
    }

    // ==========================================
    // VALIDATION TESTS
    // ==========================================

    @Test
    void validateStripeEnabled_Disabled_ThrowsException() {
        ReflectionTestUtils.setField(stripePaymentService, "stripeEnabled", false);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> stripePaymentService.createStripePaymentIntent(testPayment));
        assertEquals("Stripe integration is disabled", exception.getMessage());
    }

    @Test
    void validateStripeEnabled_MissingSecretKey_ThrowsException() {
        ReflectionTestUtils.setField(stripePaymentService, "stripeSecretKey", "");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> stripePaymentService.createStripePaymentIntent(testPayment));
        assertEquals("Stripe secret key is not configured", exception.getMessage());
    }

    @Test
    void validateStripeEnabled_NullSecretKey_ThrowsException() {
        ReflectionTestUtils.setField(stripePaymentService, "stripeSecretKey", null);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> stripePaymentService.createStripePaymentIntent(testPayment));
        assertEquals("Stripe secret key is not configured", exception.getMessage());
    }

    @Test
    void toMinorUnits_NullOrNegativeAmount_ThrowsException() {
        testPayment.setAmount(null);
        assertThrows(IllegalArgumentException.class, () -> stripePaymentService.createStripePaymentIntent(testPayment));

        testPayment.setAmount(0.0);
        assertThrows(IllegalArgumentException.class, () -> stripePaymentService.createStripePaymentIntent(testPayment));

        testPayment.setAmount(-10.0);
        assertThrows(IllegalArgumentException.class, () -> stripePaymentService.createStripePaymentIntent(testPayment));
    }

    // ==========================================
    // CREATE INTENT TESTS
    // ==========================================

    @Test
    void createStripePaymentIntent_Success() {
        // Intercept the static PaymentIntent.create() call
        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            mockedStatic.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class)))
                    .thenReturn(mockIntent);

            PaymentIntent result = stripePaymentService.createStripePaymentIntent(testPayment);

            assertNotNull(result);
            assertEquals(mockIntent, result);
            mockedStatic.verify(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class)), times(1));
        }
    }

    @Test
    void createStripePaymentIntent_StripeException_ThrowsIllegalStateException() {
        StripeException stripeException = new ApiException("API Error", "req_123", "error", 400, null);

        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            mockedStatic.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class)))
                    .thenThrow(stripeException);

            IllegalStateException exception = assertThrows(IllegalStateException.class,
                    () -> stripePaymentService.createStripePaymentIntent(testPayment));

            assertTrue(exception.getMessage().contains("Failed to create Stripe payment intent"));
            assertEquals(stripeException, exception.getCause());
        }
    }

    // ==========================================
    // CONFIRM INTENT TESTS
    // ==========================================

    @Test
    void confirmStripePayment_WithPaymentMethodId_Success() throws StripeException {
        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            // Mock retrieve
            mockedStatic.when(() -> PaymentIntent.retrieve("pi_123"))
                    .thenReturn(mockIntent);

            // Mock confirm
            PaymentIntent confirmedIntent = mock(PaymentIntent.class);
            when(mockIntent.confirm(any(PaymentIntentConfirmParams.class))).thenReturn(confirmedIntent);

            PaymentIntent result = stripePaymentService.confirmStripePayment("pi_123", "pm_456");

            assertNotNull(result);
            assertEquals(confirmedIntent, result);
            verify(mockIntent).confirm(any(PaymentIntentConfirmParams.class));
        }
    }

    @Test
    void confirmStripePayment_WithoutPaymentMethodId_Success() throws StripeException {
        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            mockedStatic.when(() -> PaymentIntent.retrieve("pi_123"))
                    .thenReturn(mockIntent);

            PaymentIntent confirmedIntent = mock(PaymentIntent.class);
            when(mockIntent.confirm(any(PaymentIntentConfirmParams.class))).thenReturn(confirmedIntent);

            // Pass null for paymentMethodId
            PaymentIntent result = stripePaymentService.confirmStripePayment("pi_123", null);

            assertNotNull(result);
            verify(mockIntent).confirm(any(PaymentIntentConfirmParams.class));
        }
    }

    @Test
    void confirmStripePayment_StripeException_ThrowsIllegalStateException() throws StripeException {
        StripeException stripeException = new ApiException("Card Declined", "req_123", "error", 400, null);

        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            mockedStatic.when(() -> PaymentIntent.retrieve("pi_123"))
                    .thenReturn(mockIntent);

            when(mockIntent.confirm(any(PaymentIntentConfirmParams.class))).thenThrow(stripeException);

            IllegalStateException exception = assertThrows(IllegalStateException.class,
                    () -> stripePaymentService.confirmStripePayment("pi_123", "pm_456"));

            // FIX: Use .contains() because Stripe automatically appends the request-id to the message
            assertTrue(exception.getMessage().contains("Card Declined"));
            assertEquals(stripeException, exception.getCause());
        }
    }

    @Test
    void confirmStripePayment_WithBlankPaymentMethodId_Success() throws StripeException {
        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            mockedStatic.when(() -> PaymentIntent.retrieve("pi_123"))
                    .thenReturn(mockIntent);

            PaymentIntent confirmedIntent = mock(PaymentIntent.class);
            when(mockIntent.confirm(any(PaymentIntentConfirmParams.class))).thenReturn(confirmedIntent);

            // Pass a blank string to trigger the !isBlank() false branch
            PaymentIntent result = stripePaymentService.confirmStripePayment("pi_123", "   ");

            assertNotNull(result);
            verify(mockIntent).confirm(any(PaymentIntentConfirmParams.class));
        }
    }

    @Test
    void confirmStripePayment_StripeExceptionWithNullMessage_ThrowsIllegalStateException() throws StripeException {
        // Mock the StripeException so getMessage() strictly returns a true null
        StripeException stripeException = mock(StripeException.class);
        when(stripeException.getMessage()).thenReturn(null);

        try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
            mockedStatic.when(() -> PaymentIntent.retrieve("pi_123"))
                    .thenReturn(mockIntent);

            when(mockIntent.confirm(any(PaymentIntentConfirmParams.class))).thenThrow(stripeException);

            IllegalStateException exception = assertThrows(IllegalStateException.class,
                    () -> stripePaymentService.confirmStripePayment("pi_123", "pm_456"));

            // NOW it will perfectly hit your fallback message logic!
            assertEquals("Failed to confirm Stripe payment intent", exception.getMessage());
            assertEquals(stripeException, exception.getCause());
        }
    }
}