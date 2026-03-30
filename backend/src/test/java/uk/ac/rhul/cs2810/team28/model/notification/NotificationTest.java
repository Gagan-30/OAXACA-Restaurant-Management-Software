package uk.ac.rhul.cs2810.team28.model.notification;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.user.User;

class NotificationTest {

    @Test
    void testDefaultConstructorAndSetters() {
        Notification notification = new Notification();

        notification.setId(1L);
        notification.setUserId(2L);
        notification.setType(NotificationType.ALERT);
        notification.setMessage("Test Message");

        LocalDateTime now = LocalDateTime.now();
        notification.setCreatedAt(now);
        notification.setRead(true);

        assertEquals(1L, notification.getId());
        assertEquals(2L, notification.getUserId());
        assertEquals(NotificationType.ALERT, notification.getType());
        assertEquals("Test Message", notification.getMessage());
        assertEquals(now, notification.getCreatedAt());
        assertTrue(notification.isRead());
    }

    @Test
    void testParameterizedConstructor() {
        Notification notification = new Notification(5L, NotificationType.ORDER_READY, "Your order is ready!");

        assertEquals(5L, notification.getUserId());
        assertEquals(NotificationType.ORDER_READY, notification.getType());
        assertEquals("Your order is ready!", notification.getMessage());

        // The constructor should automatically set the creation time and mark it as unread
        assertNotNull(notification.getCreatedAt());
        assertFalse(notification.isRead());
    }

    @Test
    void testCreatedByCustomGetters_WithNullUser() {
        Notification notification = new Notification();
        notification.setCreatedBy(null);

        // Tests the 'false' branch of the ternary operators
        assertNull(notification.getCreatedByUsername());
        assertNull(notification.getCreatedByRole());
    }

    @Test
    void testCreatedByCustomGetters_WithValidUser() {
        Notification notification = new Notification();

        User creator = new User();
        creator.setUsername("admin123");
        creator.setRole("MANAGER");

        notification.setCreatedBy(creator);

        // Tests the 'true' branch of the ternary operators
        assertEquals(creator, notification.getCreatedBy());
        assertEquals("admin123", notification.getCreatedByUsername());
        assertEquals("MANAGER", notification.getCreatedByRole());
    }
}