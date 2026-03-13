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
  
  // updates single notification's read to true
  @Transactional
  @Modifying
  @Query("UPDATE Notification notification SET notification.read = true WHERE notification.id = :id")
  void markAsRead(Long id);
  
  // updates read to true for all of a users notifications
  @Transactional
  @Modifying
  @Query("UPDATE Notification notification SET notification.read = true WHERE notification.userId = :userId")
  void markAllAsRead(Long userId);
}