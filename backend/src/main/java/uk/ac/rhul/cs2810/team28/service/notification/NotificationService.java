package uk.ac.rhul.cs2810.team28.service.notification;

import java.util.List;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.team28.model.notification.Notification;
import uk.ac.rhul.cs2810.team28.model.notification.NotificationType;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.notification.NotificationRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.dto.ManagerDashboardEvent;

/**
 * Service class handles sending notifications related to orders.
 */
@Service
public class NotificationService {

  private final NotificationRepository notificationRepository;
  private final UserRepository userRepository;
  private final SimpMessagingTemplate messagingTemplate;

  /**
   * Constructs a NotificationService with required dependencies.
   *
   * @param notificationRepository repository used for persisting notifications
   * @param userRepository         repository used for retrieving users
   * @param messagingTemplate      WebSocket messaging template used to send
   *                               real-time notifications to clients
   */
  public NotificationService(
      NotificationRepository notificationRepository,
      UserRepository userRepository,
      SimpMessagingTemplate messagingTemplate) {
    this.notificationRepository = notificationRepository;
    this.userRepository = userRepository;
    this.messagingTemplate = messagingTemplate;
  }

  /**
   * Sends a notification when an order is ready.
   * 
   * @param order the order that is ready.
   * @param createdByUserId Long id of user that the notification was created by
   */
  public void notifyWaiterOrderReady(Order order, Long createdByUserId) {
    if (order == null || order.getUser() == null || order.getUser().getId() == null)
      return;
    String message = "Order " + order.getId() + " is ready for delivery.";
    createAndDispatchNotification(order.getUser().getId(), createdByUserId, message, NotificationType.ORDER_READY);
  }

  /**
   * Creates a new notification.
   * 
   * @param userId  Long id of the user to be the recipient of the notification.
   * @param message String message contained in the notification.
   * @param type    NotificationType type of notification being sent.
   * @return saved notification on the database.
   */
  public Notification createNotifcation(Long userId, String message, NotificationType type) {
    return createNotification(userId, message, type);
  }

  /**
   * Creates and saves a notification in the database.
   *
   * @param userId  Long ID of the user receiving the notification
   * @param createdByUserId Long id of the user that the notification was created by
   * @param message String notification message
   * @param type    NotificationType type of notification
   * @return the saved Notification entity
   */
  public Notification createNotification(Long userId, Long createdByUserId, String message, NotificationType type) {
    Notification notification = new Notification(userId, type, message);

    if (createdByUserId != null) {
      userRepository.findById(createdByUserId).ifPresent(notification::setCreatedBy);
    }

    return notificationRepository.save(notification);
  }

  /**
   * Creates and saves a notification in the database.
   * 
   * @param userId  Long ID of the user receiving the notification
   * @param message String notification message
   * @param type    Notification type of notification
   * @return the saved notification entity
   */
  public Notification createNotification(Long userId, String message, NotificationType type) {
    return createNotification(userId, null, message, type);
  }

  /**
   * Creates a notification, stores it in the database, and sends it in real-time
   * via WebSocket.
   *
   * @param userId  Long ID of the user receiving the notification
   * @param createdByUserId Long id of the user that the notification was created by
   * @param message String notification message
   * @param type    NotificationType notification type
   * @return the saved notification entity
   */
  public Notification createAndDispatchNotification(Long userId, Long createdByUserId, String message,
      NotificationType type) {
    Notification saved = createNotification(userId, createdByUserId, message, type);

    // Send to the intended user and also broadcast to all subscribers so that
    // clients (e.g. customer UI) can show toast popups for important actions.
    messagingTemplate.convertAndSend("/user/" + userId + "/queue/notifications", saved);
    messagingTemplate.convertAndSend("/topic/notifications", saved);

    return saved;
  }

  /**
   * Creates a notification, stores it in the database, and sends it in real-time
   * via WebSocket.
   * 
   * @param userId  Long ID of the user receiving the notification
   * @param message String notification message
   * @param type    NotificationType type of notification
   * @return the saved notification entity
   */
  public Notification createAndDispatchNotification(Long userId, String message, NotificationType type) {
    return createAndDispatchNotification(userId, null, message, type);
  }

  /**
   * Sends a notification to the waiter when a new order is created.
   *
   * @param order the order that was created
   * @param createdByUserId Long id of the user that the notification was created by
   */
  public void notifyOrderCreated(Order order, Long createdByUserId) {
    if (order == null)
      return;

    if (order.getUser() != null && order.getUser().getId() != null) {
      createAndDispatchNotification(
          order.getUser().getId(),
          createdByUserId,
          "Order " + order.getId() + " has been created.",
          NotificationType.ORDER_CREATED);

      sendManagerDashboardEvent(
          "ORDER_STATUS_UPDATED",
          "Order " + order.getId() + " created",
          order.getId(),
          order.getTableNumber());
    }
  }

  /**
   * Sends a notification to all kitchen staff when a new customer order is
   * placed.
   *
   * @param order the order created by the customer
   * @param createdByUserId Long id of the user that the notification was created by
   */
  public void notifyNewCustomerOrder(Order order, Long createdByUserId) {
    if (order == null)
      return;

    List<User> kitchenUsers = userRepository.findByRole("KITCHEN");
    for (User kitchenUser : kitchenUsers) {
      if (kitchenUser.getId() != null) {
        createAndDispatchNotification(
            kitchenUser.getId(),
            createdByUserId,
            "New customer order " + order.getId() + " is waiting.",
            NotificationType.NEW_CUSTOMER_ORDER);

        sendManagerDashboardEvent(
            "ORDER_STATUS_UPDATED",
            "New order " + order.getId(),
            order.getId(),
            order.getTableNumber());
      }
    }
  }

  /**
   * Sends a notification when the status of an order changes.
   *
   * @param order   the order whose status has changed
   */
  private Long resolveRecipientId(Order order) {
    if (order == null)
      return null;

    if (order.getAssignedWaiter() != null && order.getAssignedWaiter().getId() != null) {
      return order.getAssignedWaiter().getId();
    }

    if (order.getTable() != null && order.getTable().getAssignedWaiter() != null
        && order.getTable().getAssignedWaiter().getId() != null) {
      return order.getTable().getAssignedWaiter().getId();
    }

    if (order.getUser() != null && order.getUser().getId() != null) {
      return order.getUser().getId();
    }

    return null;
  }

  /**
   * Sends a notification when the status of an order changes.
   * 
   * @param order           the order whose status has changed
   * @param context         String optional additional context describing the update
   * @param createdByUserId Long ID of the user who created the notification
   */
  public void notifyOrderStatusChanged(Order order, String context, Long createdByUserId) {
    Long recipientId = resolveRecipientId(order);
    if (recipientId == null)
      return;

    String suffix = (context == null || context.isBlank()) ? "" : " (" + context + ")";
    createAndDispatchNotification(
        recipientId,
        createdByUserId,
        "Order " + order.getId() + " status changed to " + order.getOrderStatus() + suffix,
        NotificationType.ORDER_STATUS_CHANGED);

    sendManagerDashboardEvent(
        "ORDER_STATUS_UPDATED",
        "Order " + order.getId() + " status changed to " + order.getOrderStatus(),
        order.getId(),
        order.getTableNumber());
  }

  /**
   * Sends a notification when an order is delivered.
   * 
   * @param order           the order that was delivered
   * @param context         String optional additional context describing the update
   * @param createdByUserId Long ID of the user who created the notification
   */
  public void notifyOrderDelivered(Order order, String context, Long createdByUserId) {
    Long recipientId = resolveRecipientId(order);
    if (recipientId == null)
      return;

    String suffix = (context == null || context.isBlank()) ? "" : " (" + context + ")";
    createAndDispatchNotification(
        recipientId,
        createdByUserId,
        "Order " + order.getId() + " delivered" + suffix,
        NotificationType.ORDER_DELIVERED);

    sendManagerDashboardEvent(
        "ORDER_STATUS_UPDATED",
        "Order " + order.getId() + " delivered",
        order.getId(),
        order.getTableNumber());
  }

  /**
   * Sends a notification when a redo is requested for an order.
   * 
   * @param order           the order for which a redo was requested
   * @param context         String optional additional context describing the update
   * @param createdByUserId Long ID of the user who created the notification
   */
  public void notifyOrderRedoRequested(Order order, String context, Long createdByUserId) {
    Long recipientId = resolveRecipientId(order);
    if (recipientId == null)
      return;

    String suffix = (context == null || context.isBlank()) ? "" : " (" + context + ")";
    createAndDispatchNotification(
        recipientId,
        createdByUserId,
        "Redo requested for order " + order.getId() + suffix,
        NotificationType.ALERT);
  }

  /**
   * Sends a notification when the kitchen updates an order.
   *
   * @param order         the order being updated
   * @param updateMessage String optional custom update message
   * @param createdByUserId Long ID of the user who created the notification
   */
  public void notifyKitchenUpdate(Order order, String updateMessage, Long createdByUserId) {
    if (order == null)
      return;

    String message = updateMessage == null || updateMessage.isBlank()
        ? "Kitchen updated order " + (order.getId() != null ? order.getId() : "N/A") + "."
        : updateMessage;

    // Notify the waiter or order creator about kitchen updates
    if (order.getUser() != null && order.getUser().getId() != null) {
      createAndDispatchNotification(order.getUser().getId(), createdByUserId, message, NotificationType.KITCHEN_UPDATE);
    }

    sendManagerDashboardEvent(
        "ORDER_STATUS_UPDATED",
        message,
        order.getId(),
        order.getTableNumber());
  }

  /**
   * Sends a notification to all kitchen staff.
   *
   * @param order   the order related to the update
   * @param message String message to send to kitchen staff
   * @param createdByUserId Long ID of the user who created the notification
   */
  public void notifyKitchenStaff(Order order, String message, Long createdByUserId) {
    if (order == null)
      return;

    List<User> kitchenUsers = userRepository.findByRole("KITCHEN");
    for (User kitchenUser : kitchenUsers) {
      if (kitchenUser.getId() != null) {
        createAndDispatchNotification(kitchenUser.getId(), createdByUserId, message, NotificationType.KITCHEN_UPDATE);
      }
    }

    sendManagerDashboardEvent(
        "ORDER_STATUS_UPDATED",
        message,
        order.getId(),
        order.getTableNumber());
  }

  /**
   * Gives list of notifications for a user, sorted by newest.
   * 
   * @param userId Long id of the relevant user.
   * @return a list of notifications for the user.
   */
  public List<Notification> getNotificationsForUser(Long userId) {
    return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
  }

  /**
   * Gives list of notifications for user that havent been read yet.
   * 
   * @param userId Long id of the relevant user.
   * @return a list of unread notifications.
   */
  public List<Notification> getUnreadNotifications(Long userId) {
    return notificationRepository.findByUserIdAndReadFalse(userId);
  }

  /**
   * Marks given notification as read.
   * 
   * @param notificationId Long id of the notification to be marked as read.
   */
  @Transactional
  public void markNotificationAsRead(Long notificationId) {
    notificationRepository.markAsRead(notificationId);
  }

  /**
   * Marks all notifications for a user as read.
   * 
   * @param userId Long id of the user to set all their notifications to read.
   */
  @Transactional
  public void markAllNotificationsAsRead(Long userId) {
    notificationRepository.markAllAsRead(userId);
  }

  /**
   * Sends a notification to the manager dashboard.
   * 
   * @param eventType   String type of event
   * @param message     String message to send
   * @param orderId     Long ID of the order
   * @param tableNumber Int number of the table
   */
  private void sendManagerDashboardEvent(String eventType, String message, Long orderId, Integer tableNumber) {
    ManagerDashboardEvent event = new ManagerDashboardEvent(eventType, message, orderId, tableNumber);

    messagingTemplate.convertAndSend("/topic/manager-dashboard", event);
  }

  /**
   * Sends a notification to the manager dashboard when the status of a table
   * changes.
   * 
   * @param tableNumber Long number of the table
   * @param message     String message to send
   */
  public void notifyTableStatusChanged(Integer tableNumber, String message) {
    sendManagerDashboardEvent(
        "TABLE_STATUS_CHANGED",
        message,
        null,
        tableNumber);
  }

  /**
   * Sends a notification to the manager dashboard when the stock level is
   * updated.
   * 
   * @param message String message to send
   */
  public void notifyStockLevelUpdated(String message) {
    sendManagerDashboardEvent(
        "STOCK_LEVEL_UPDATED",
        message,
        null,
        null);
  }

}