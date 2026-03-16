package uk.ac.rhul.cs2810.team28.service.payment;

import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final OrderRepository orderRepository;
	private final TableRepository tableRepository;
	private final NotificationService notificationService;

	public PaymentService(PaymentRepository paymentRepository,OrderRepository orderRepository,TableRepository tableRepository,
			NotificationService notificationService) {
		this.paymentRepository = paymentRepository;
		this.orderRepository = orderRepository;
		this.tableRepository = tableRepository;
		this.notificationService = notificationService;
	}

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

		return paymentRepository.save(payment);
	}

	@Transactional
	public Payment confirmPayment(Long orderId) {
		Payment payment = paymentRepository.findByOrderId(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Payment not found for order: " + orderId));

		payment.setStatus(PaymentStatus.PROCESSING);
		return paymentRepository.save(payment);
	}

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
}