package uk.ac.rhul.cs2810.team28.service.payment;

import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stripe.model.PaymentIntent;

import uk.ac.rhul.cs2810.team28.model.notification.NotificationType;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.payment.Payment;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentMethod;
import uk.ac.rhul.cs2810.team28.model.payment.PaymentStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.payment.PaymentRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

/**
 * Service class handles payment actions such as creating and confirming
 * payments.
 */
@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final OrderRepository orderRepository;
	private final TableRepository tableRepository;
	private final NotificationService notificationService;
	private final StripePaymentService stripePaymentService;

	/**
	 * Constructor for PaymentService.
	 * 
	 * @param paymentRepository    the payment repository
	 * @param orderRepository      the order repository
	 * @param tableRepository      the table repository
	 * @param notificationService  the notification service
	 * @param stripePaymentService the stripe payment service
	 */
	public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
			TableRepository tableRepository,
			NotificationService notificationService, StripePaymentService stripePaymentService) {
		this.paymentRepository = paymentRepository;
		this.orderRepository = orderRepository;
		this.tableRepository = tableRepository;
		this.notificationService = notificationService;
		this.stripePaymentService = stripePaymentService;
	}

	/**
	 * Creates a new payment for the given order.
	 * 
	 * @param orderId Long id of the order to create a payment for
	 * @param amount  Double amount to charge
	 * @return the created payment or error if unsucessful
	 */
	@Transactional
	public Payment createPayment(Long orderId, Double amount) {
		if (amount == null || amount <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero");
		}

		Order order = orderRepository.findById(Objects.requireNonNull(orderId))
				.orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

		Payment payment = paymentRepository.findByOrderId(orderId)
				.orElseGet(() -> new Payment(order, amount, PaymentMethod.STRIPE_TEST));

		payment.setOrder(order);
		payment.setAmount(amount);
		payment.setMethod(PaymentMethod.STRIPE_TEST);
		payment.setStatus(PaymentStatus.UNPAID);
		payment.setPaymentIntentId(null);

		Payment savedPayment = paymentRepository.save(payment);

		try {
			PaymentIntent paymentIntent = stripePaymentService.createStripePaymentIntent(savedPayment);
			savedPayment.setPaymentIntentId(paymentIntent.getId());
			savedPayment.setTransactionId(paymentIntent.getClientSecret());
			savedPayment.setStatus(PaymentStatus.PROCESSING);
		} catch (IllegalStateException e) {
			if (e.getMessage() != null
					&& (e.getMessage().contains("disabled") || e.getMessage().contains("configured"))) {
				// Stripe integration disabled or missing keys: fallback to mock details
				savedPayment.setPaymentIntentId("pi_mock_" + System.currentTimeMillis());
				savedPayment.setTransactionId("mock_secret_" + System.currentTimeMillis());
				savedPayment.setStatus(PaymentStatus.PROCESSING);
			} else {
				throw e; // Bubble up real Stripe API errors
			}
		}

		return paymentRepository.save(savedPayment);
	}

	/**
	 * Confirms the payment for the given order.
	 * 
	 * @param orderId         Long id of the order to confirm the payment for
	 * @param paymentIntentId Long id of the payment intent
	 * @param paymentMethodId Long id of the payment method
	 * @return the confirmed payment or error if unsucessful
	 */
	@Transactional
	public Payment confirmPayment(Long orderId, String paymentIntentId, String paymentMethodId) {
		Payment payment = paymentRepository.findByOrderId(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Payment not found for order: " + orderId));

		String resolvedPaymentIntentId = paymentIntentId;
		if (resolvedPaymentIntentId == null || resolvedPaymentIntentId.isBlank()) {
			resolvedPaymentIntentId = payment.getPaymentIntentId();
		}

		if (resolvedPaymentIntentId == null || resolvedPaymentIntentId.isBlank()) {
			throw new IllegalArgumentException("paymentIntentId is required");
		}

		try {
			PaymentIntent confirmedIntent = stripePaymentService.confirmStripePayment(resolvedPaymentIntentId,
					paymentMethodId);
			payment.setPaymentIntentId(confirmedIntent.getId());
			payment.setTransactionId(confirmedIntent.getClientSecret());

			if ("succeeded".equalsIgnoreCase(confirmedIntent.getStatus())) {
				payment.setStatus(PaymentStatus.PAID);
				notifyPaymentSuccess(payment);
			} else {
				payment.setStatus(PaymentStatus.PROCESSING);
			}
		} catch (IllegalStateException e) {
			if (e.getMessage() != null
					&& (e.getMessage().contains("disabled") || e.getMessage().contains("configured"))) {
				// Stripe integration disabled or missing keys: mock successful confirmation
				payment.setPaymentIntentId(resolvedPaymentIntentId);
				payment.setTransactionId("mock_secret_" + System.currentTimeMillis());
				payment.setStatus(PaymentStatus.PAID);
				notifyPaymentSuccess(payment);
			} else {
				throw e; // Bubble up real Stripe API errors
			}
		}

		return paymentRepository.save(payment);
	}

	/**
	 * Marks the order as paid.
	 * 
	 * @param orderId Long id of the order to mark as paid
	 * @return the updated payment
	 */
	@Transactional
	public Payment markOrderPaid(Long orderId) {
		Payment payment = paymentRepository.findByOrderId(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Payment not found for order: " + orderId));

		payment.setStatus(PaymentStatus.PAID);
		Payment saved = paymentRepository.save(payment);

		if (payment.getOrder() != null
				&& payment.getOrder().getTable() != null
				&& payment.getOrder().getTable().getId() != null) {
			notifyWaiterTableReady(payment.getOrder().getTable().getId());
		}
		return saved;
	}

	/**
	 * Notifies the waiter that the table is ready to pay.
	 * 
	 * @param tableId Long id of the table to notify the waiter about
	 */
	public void notifyWaiterTableReady(Long tableId) {
		RestaurantTable table = tableRepository.findById(tableId)
				.orElseThrow(() -> new IllegalArgumentException("Table not found: " + tableId));

		if (table.getAssignedWaiter() == null || table.getAssignedWaiter().getId() == null) {
			return;
		}

		String message = "TABLE_READY_TO_PAY: Table " + table.getTableNumber() + " requested bill/payment.";
		notificationService.createAndDispatchNotification(
				table.getAssignedWaiter().getId(),
				message,
				NotificationType.TABLE_READY_TO_PAY);
	}

	/**
	 * Notifies the customer and waiter that the payment was successful.
	 * 
	 * @param payment the payment that was successful
	 */
	private void notifyPaymentSuccess(Payment payment) {
		Order order = payment.getOrder();
		if (order == null)
			return;

		String message = String.format("Payment of £%.2f for order %d has been fully accepted.", payment.getAmount(),
				order.getId());

		// Notify the customer
		if (order.getUser() != null && order.getUser().getId() != null) {
			notificationService.createAndDispatchNotification(
					order.getUser().getId(),
					message,
					NotificationType.ORDER_STATUS_CHANGED);
		}

		// Notify the assigned waiter
		if (order.getTable() != null
				&& order.getTable().getAssignedWaiter() != null
				&& order.getTable().getAssignedWaiter().getId() != null) {
			notificationService.createAndDispatchNotification(
					order.getTable().getAssignedWaiter().getId(),
					message,
					NotificationType.ORDER_STATUS_CHANGED);
		}
	}
}