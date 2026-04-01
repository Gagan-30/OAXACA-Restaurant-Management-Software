package uk.ac.rhul.cs2810.team28.repository.notification;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.rhul.cs2810.team28.model.notification.Notification;


/**
 * Repository for the Order Entity.
 */
public interface NotificationRepository extends CrudRepository<Notification, Long> {
  
  // filter for notifications for a user ordered by newest first.
  List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
  
  // filter for unread notifications for a user.
  List<Notification> findByUserIdAndReadFalse(Long userId);
  
  /**
   * Updates a single notification's read value to true.
   * 
   * @param id Long id of the notification to update
   */
  @Transactional
  @Modifying
  @Query("UPDATE Notification notification SET notification.read = true WHERE notification.id = :id")
  void markAsRead(Long id);
  
  /**
   *  Updates read to true for all of a users notifications.
   *  
   *  @param id Long id of the user
   */
  @Transactional
  @Modifying
  @Query("UPDATE Notification notification SET notification.read = true WHERE notification.userId = :userId")
  void markAllAsRead(Long userId);
}