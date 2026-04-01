package uk.ac.rhul.cs2810.team28.controller.notification;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.model.notification.Notification;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

/**
 * Rest controller for notification operations.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

  private final NotificationService notificationService;
  private final UserRepository userRepository;

  /**
   * Constructor for NotificationController.
   * 
   * @param notificationService The notification service.
   * @param userRepository      The user repository.
   */
  public NotificationController(NotificationService notificationService,
      UserRepository userRepository) {
    this.notificationService = notificationService;
    this.userRepository = userRepository;
  }

  /**
   * GET /api/notifications
   * Fetch all notifications for the currently logged-in user.
   * 
   * @param auth The authentication object.
   * @return A response entity.
   */
  @GetMapping
  public ResponseEntity<List<Notification>> getNotifications(Authentication auth) {
    Long userId = getCurrentUserId(auth);
    List<Notification> notifications = notificationService.getNotificationsForUser(userId);
    return ResponseEntity.ok(notifications);
  }

  /**
   * POST /api/notifications 
   * Create a new notification.
   * 
   * @param param The notification to create.
   * @param auth The authentication object.
   * @return A response entity with the created notification.
   */
  @PostMapping
  public ResponseEntity<Notification> createNotification(@RequestBody Notification param, Authentication auth) {
    Long currentId = getCurrentUserId(auth);
    Long recipientId = param.getUserId() != null && param.getUserId() != 0 ? param.getUserId() : currentId;

    Notification saved = notificationService.createAndDispatchNotification(recipientId, currentId, param.getMessage(),
        param.getType());

    // If a Customer calls a Waiter contextually (recipient is Admin/0L)
    // We must manually add it to every Waiter/Admin's history trace
    if (recipientId == 0L) {
      userRepository.findAll().forEach(staff -> {
        String role = staff.getRole();
        if (staff.getId() != null && ("WAITER".equals(role) || "ADMIN".equals(role) || "MANAGER".equals(role))) {
          // Silently push directly to db so Waiters/Admins keep a local history log!
          notificationService.createNotification(staff.getId(), currentId, param.getMessage(), param.getType());
        }
      });
    }

    return ResponseEntity.ok(saved);
  }

  /**
   * GET /api/notifications/unread 
   * Fetch only unread notifications for the currently logged-in user.
   * 
   * @param auth The authentication object.
   * @return A response entity with the unread notifications.
   */
  @GetMapping("/unread")
  public ResponseEntity<List<Notification>> getUnreadNotifications(Authentication auth) {
    Long userId = getCurrentUserId(auth);
    List<Notification> notifications = notificationService.getUnreadNotifications(userId);
    return ResponseEntity.ok(notifications);
  }

  /**
   * POST /api/notifications/{id}/read 
   * Mark a single notification as read.
   * 
   * @param id   Long ID of the notification to mark as read.
   * @param auth The authentication object.
   * @return A response entity.
   */
  @PostMapping("/{id}/read")
  public ResponseEntity<Void> markNotificationRead(@PathVariable Long id, Authentication auth) {
    Long userId = getCurrentUserId(auth);

    // ensure notification belongs to the user
    Notification notif = notificationService.getNotificationsForUser(userId).stream()
        .filter(n -> n.getId().equals(id)).findFirst().orElse(null);
    if (notif == null) {
      return ResponseEntity.notFound().build();
    }

    notificationService.markNotificationAsRead(id);
    return ResponseEntity.ok().build();
  }

  /**
   * POST /api/notifications/read-all 
   * Mark all notifications as read for the currently logged-in user.
   * 
   * @param auth The authentication object.
   * @return A response entity.
   */
  @PostMapping("/read-all")
  public ResponseEntity<Void> markAllNotificationsRead(Authentication auth) {
    Long userId = getCurrentUserId(auth);
    notificationService.markAllNotificationsAsRead(userId);
    return ResponseEntity.ok().build();
  }

  /**
   * Gets the current user ID from the authentication object.
   * 
   * @param auth The authentication object.
   * @return The current user ID.
   */
  private Long getCurrentUserId(Authentication auth) {
    if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
      return 0L; // Map to Admin/System
    }
    String username = auth.getName();
    return userRepository.findByUsername(username).map(u -> u.getId())
        .orElseThrow(() -> new RuntimeException("User not found"));
  }

}
