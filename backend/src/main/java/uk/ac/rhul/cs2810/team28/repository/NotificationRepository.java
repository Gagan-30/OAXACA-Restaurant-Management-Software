package uk.ac.rhul.cs2810.team28.repository;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.CrudRepository;
import jakarta.transaction.Transactional;
import uk.ac.rhul.cs2810.team28.model.Notification;


/**
 * Repository for the Order Entity.
 */
public interface NotificationRepository extends CrudRepository<Notification, Long> {
  
  // filter for notifications for a user ordered by newest first.
  List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
  
  // filter for unread notifications for a user.
  List<Notification> findByUserIdAndReadFalse(Long userId);
  
  @Transactional
  @Modifying
  @Query("UPDATE Notification notification SET notification.read = true WHERE notification.id = :id")
  void markAsRead(Long id);
}