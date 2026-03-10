package uk.ac.rhul.cs2810.team28.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.team28.model.Notification;
import uk.ac.rhul.cs2810.team28.model.NotificationType;
import uk.ac.rhul.cs2810.team28.model.Order;
import uk.ac.rhul.cs2810.team28.repository.NotificationRepository;

/**
 * Service class handles sending notifications related to orders.
 */
@Service
public class NotificationService {
  
  private final NotificationRepository notificationRepository;
  
  /**
   * Constructor for NotificationService used to inject notificationRepository.
   * @param notificationRepository repository for methods to be carried out upon.
   */
  public NotificationService(NotificationRepository notificationRepository) {
    this.notificationRepository = notificationRepository;
  }
	
  /**
   * Sends a notification when an order is ready.
   * @param order the order that is ready.
   */
  public void notifyWaiterOrderReady(Order order) {
    System.out.println("Notification: Order " + order.getId() + " is ready for delivery.");
  }
  
  /**
   * Creates a new notification.
   * @param userId the id of the user to be the recipient of the notification.
   * @param message the message contained in the notification.
   * @param type the type of notification being sent.
   * @return saved notification on the database.
   */
  public Notification createNotifcation(Long userId, String message, NotificationType type) {
    Notification notification = new Notification(userId, type, message);
    return notificationRepository.save(notification);    
  }
  
  /**
   * Gives list of notifications for a user, sorted by newest.
   * @param userId the id of the relevant user.
   * @return a list of notifications for the user.
   */
  public List<Notification> getNotificationsForUser(Long userId){
    return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
  }
  
  /**
   * Gives list of notifications for user that havent been read yet.
   * @param userId the id of the relevant user.
   * @return a list of unread notifications.
   */
  public List<Notification> getUnreadNotifications(Long userId) {
    return notificationRepository.findByUserIdAndReadFalse(userId);
  }
  
  /**
   * Marks given notification as read.
   * @param notificationId the id of the notification to be marked as read.
   */
  @Transactional
  public void markNotificationAsRead(Long notificationId) {
    notificationRepository.markAsRead(notificationId);
  }
  
  /**
   * Marks all notifications for a user as read.
   * @param userId the id of the user to set all their notifications to read.
   */
  @Transactional
  public void markAllNotificationsAsRead(Long userId) {
    notificationRepository.markAllAsRead(userId);
  }
}
