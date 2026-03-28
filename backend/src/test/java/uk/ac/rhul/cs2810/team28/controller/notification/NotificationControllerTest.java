package uk.ac.rhul.cs2810.team28.controller.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import uk.ac.rhul.cs2810.team28.model.notification.Notification;
import uk.ac.rhul.cs2810.team28.model.notification.NotificationType;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

/**
 * Tests for NotificationControlller.
 */
public class NotificationControllerTest {

	private NotificationService notificationService;
    private UserRepository userRepository;
    private Authentication authentication;
    private NotificationController notificationController;

    private User testUser;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        userRepository = mock(UserRepository.class);
        authentication = mock(Authentication.class);

        notificationController = new NotificationController(notificationService, userRepository);

        testUser = mock(User.class);
        when(testUser.getId()).thenReturn(1L);
        when(testUser.getUsername()).thenReturn("testuser");
        when(testUser.getRole()).thenReturn("WAITER");

        testNotification = new Notification(1L, NotificationType.ORDER_CREATED, "Test message");
        testNotification.setId(10L);
    }

    // test getting notifications for logged in user
    @Test
    void getNotifications_authenticatedUser_returnsNotifications() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(notificationService.getNotificationsForUser(1L)).thenReturn(List.of(testNotification));

        ResponseEntity<List<Notification>> response = notificationController.getNotifications(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    /**
     * test for gewtting notifications for a anonymous user
     */
    @Test
    void getNotifications_anonymousUser_returnsSystemNotifications() {
        when(authentication.isAuthenticated()).thenReturn(false);
        when(notificationService.getNotificationsForUser(0L)).thenReturn(List.of(testNotification));

        ResponseEntity<List<Notification>> response = notificationController.getNotifications(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    // Test for getting unread notification
    @Test
    void getUnreadNotifications_authenticatedUser_returnsUnreadNotifications() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(notificationService.getUnreadNotifications(1L)).thenReturn(List.of(testNotification));

        ResponseEntity<List<Notification>> response =
                notificationController.getUnreadNotifications(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    // Test creating notification with specific recipient
    @Test
    void createNotification_withRecipientId_createsSuccessfully() {
        Notification param = new Notification(2L, NotificationType.ALERT, "Help needed");
        Notification saved = new Notification(2L, NotificationType.ALERT, "Help needed");
        saved.setId(20L);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(notificationService.createAndDispatchNotification(
                2L, 1L, "Help needed", NotificationType.ALERT)).thenReturn(saved);

        ResponseEntity<Notification> response =
                notificationController.createNotification(param, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    // Test creating notification for all staff when recipient is 0
    @Test
    void createNotification_withZeroRecipientId_notifiesStaffHistory() {
        Notification param = new Notification(0L, NotificationType.ALERT, "Customer needs help");
        Notification saved = new Notification(0L, NotificationType.ALERT, "Customer needs help");
        saved.setId(30L);

        User waiter = mock(User.class);
        when(waiter.getId()).thenReturn(2L);
        when(waiter.getRole()).thenReturn("WAITER");

        User admin = mock(User.class);
        when(admin.getId()).thenReturn(3L);
        when(admin.getRole()).thenReturn("ADMIN");

        User manager = mock(User.class);
        when(manager.getId()).thenReturn(4L);
        when(manager.getRole()).thenReturn("MANAGER");

        User kitchen = mock(User.class);
        when(kitchen.getId()).thenReturn(5L);
        when(kitchen.getRole()).thenReturn("KITCHEN");

        when(authentication.isAuthenticated()).thenReturn(false);
        when(notificationService.createAndDispatchNotification(
                0L, 0L, "Customer needs help", NotificationType.ALERT)).thenReturn(saved);
        when(userRepository.findAll()).thenReturn(List.of(waiter, admin, manager, kitchen));

        ResponseEntity<Notification> response =
                notificationController.createNotification(param, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(notificationService).createNotification(2L, 0L, "Customer needs help", NotificationType.ALERT);
        verify(notificationService).createNotification(3L, 0L, "Customer needs help", NotificationType.ALERT);
        verify(notificationService).createNotification(4L, 0L, "Customer needs help", NotificationType.ALERT);
        verify(notificationService, never()).createNotification(5L, 0L, "Customer needs help", NotificationType.ALERT);
    }
    
    @Test
    void createNotification_withNullRecipientId_usesCurrentUserId() {
        Notification param = new Notification(null, NotificationType.ALERT, "Own notification");
        Notification saved = new Notification(1L, NotificationType.ALERT, "Own notification");
        saved.setId(31L);

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(notificationService.createAndDispatchNotification(
                1L, 1L, "Own notification", NotificationType.ALERT)).thenReturn(saved);

        ResponseEntity<Notification> response =
                notificationController.createNotification(param, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    // test marking notification as read
    @Test
    void markNotificationRead_notificationExists_marksAsRead() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(notificationService.getNotificationsForUser(1L)).thenReturn(List.of(testNotification));

        ResponseEntity<Void> response =
                notificationController.markNotificationRead(10L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(notificationService).markNotificationAsRead(10L);
    }

    // test marking notification when it does not exist
    @Test
    void markNotificationRead_notificationNotFound_returnsNotFound() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(notificationService.getNotificationsForUser(1L)).thenReturn(List.of(testNotification));

        ResponseEntity<Void> response =
                notificationController.markNotificationRead(99L, authentication);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(notificationService, never()).markNotificationAsRead(anyLong());
    }

    // test marking all notifications as read
    @Test
    void markAllNotificationsRead_authenticatedUser_marksAll() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        ResponseEntity<Void> response =
                notificationController.markAllNotificationsRead(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(notificationService).markAllNotificationsAsRead(1L);
    }

    @Test
    void getCurrentUserId_nullAuth_usesSystemUser() {
        when(notificationService.getNotificationsForUser(0L)).thenReturn(List.of());

        ResponseEntity<List<Notification>> response = notificationController.getNotifications(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(notificationService).getNotificationsForUser(0L);
    }

    @Test
    void getCurrentUserId_anonymousPrincipal_usesSystemUser() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("anonymousUser");
        when(notificationService.getNotificationsForUser(0L)).thenReturn(List.of());

        ResponseEntity<List<Notification>> response = notificationController.getNotifications(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(notificationService).getNotificationsForUser(0L);
    }

    // test when username not found throws exception
    @Test
    void getCurrentUserId_userNotFound_throwsException() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn("principal");
        when(authentication.getName()).thenReturn("missinguser");
        when(userRepository.findByUsername("missinguser")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            notificationController.getNotifications(authentication);
        });
    }
	
}
