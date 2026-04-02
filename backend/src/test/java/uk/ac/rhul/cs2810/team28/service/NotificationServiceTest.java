package uk.ac.rhul.cs2810.team28.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.notification.Notification;
import uk.ac.rhul.cs2810.team28.model.notification.NotificationType;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.notification.NotificationRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.Optional;
import org.springframework.test.util.ReflectionTestUtils;


import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class NotificationServiceTest {
	
	private NotificationRepository notificationRepository;
    private UserRepository userRepository;
    private SimpMessagingTemplate messagingTemplate;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        userRepository = mock(UserRepository.class);
        messagingTemplate = mock(SimpMessagingTemplate.class);

        notificationService = new NotificationService(
                notificationRepository,
                userRepository,
                messagingTemplate
        );
    }

    @Test
    void testCreateNotification() {
         notificationService.createNotification(
                1L,
                "Test message",
                NotificationType.ORDER_CREATED
        );

        verify(notificationRepository, atLeastOnce()).save(any(Notification.class));
    }

    @Test
    void testGetNotificationsForUser() {
        List<Notification> list = new ArrayList<>();
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(list);

        List<Notification> result = notificationService.getNotificationsForUser(1L);

        assertEquals(list, result);
    }

    @Test
    void testGetUnreadNotifications() {
        List<Notification> list = new ArrayList<>();
        when(notificationRepository.findByUserIdAndReadFalse(1L)).thenReturn(list);

        List<Notification> result = notificationService.getUnreadNotifications(1L);

        assertEquals(list, result);
    }

    @Test
    void testMarkNotificationAsRead() {
        notificationService.markNotificationAsRead(1L);

        verify(notificationRepository).markAsRead(1L);
    }

    @Test
    void testMarkAllNotificationsAsRead() {
        notificationService.markAllNotificationsAsRead(1L);

        verify(notificationRepository).markAllAsRead(1L);
    }

    @Test
    void testNotifyOrderCreated() {
        User user = new User("Test", "WAITER");
        ReflectionTestUtils.setField(user, "id", 1L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 99L);
        order.setUser(user);
        order.setTableNumber(1);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderCreated(order, 1L);

        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate).convertAndSend(eq("/user/1/queue/notifications"), any(Notification.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/notifications"), any(Notification.class));
    }
    
    @Test
    void testNotifyWaiterOrderReady() {
        User user = new User("Test", "WAITER");
        ReflectionTestUtils.setField(user, "id", 1L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 10L);
        order.setUser(user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyWaiterOrderReady(order, 1L);

        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate).convertAndSend(eq("/user/1/queue/notifications"), any(Notification.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/notifications"), any(Notification.class));
    }

    @Test
    void testNotifyNewCustomerOrder() {
        User kitchenUser = new User("Kitchen", "KITCHEN");
        ReflectionTestUtils.setField(kitchenUser, "id", 2L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 20L);
        order.setTableNumber(5);

        when(userRepository.findByRole("KITCHEN")).thenReturn(List.of(kitchenUser));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyNewCustomerOrder(order, 1L);

        verify(userRepository).findByRole("KITCHEN");
        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate, atLeastOnce()).convertAndSend(anyString(), any(Notification.class));
    }
    
    @Test
    void testNotifyKitchenStaff() {
        User kitchenUser = new User("Kitchen", "KITCHEN");
        ReflectionTestUtils.setField(kitchenUser, "id", 3L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 30L);
        order.setTableNumber(6);

        when(userRepository.findByRole("KITCHEN")).thenReturn(List.of(kitchenUser));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyKitchenStaff(order, "Picked up", 1L);

        verify(userRepository).findByRole("KITCHEN");
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void testNotifyKitchenUpdate_defaultMessage() {
        User user = new User("Waiter", "WAITER");
        ReflectionTestUtils.setField(user, "id", 4L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 40L);
        order.setTableNumber(7);
        order.setUser(user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyKitchenUpdate(order, null, 1L);

        verify(notificationRepository).save(any(Notification.class));
    }
    
    @Test
    void testNotifyOrderStatusChanged_withUser() {
        User user = new User("Waiter", "WAITER");
        ReflectionTestUtils.setField(user, "id", 5L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 50L);
        order.setTableNumber(8);
        order.setUser(user);
        order.setOrderStatus(uk.ac.rhul.cs2810.team28.model.order.OrderStatus.READY);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderStatusChanged(order, "updated", 1L);

        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderDelivered() {
        User user = new User("Waiter", "WAITER");
        ReflectionTestUtils.setField(user, "id", 6L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 60L);
        order.setTableNumber(9);
        order.setUser(user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderDelivered(order, "done", 1L);

        verify(notificationRepository).save(any(Notification.class));
    }
    
    @Test
    void testNotifyOrderRedoRequested() {
        User user = new User("Waiter", "WAITER");
        ReflectionTestUtils.setField(user, "id", 7L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 70L);
        order.setUser(user);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderRedoRequested(order, "redo", 1L);

        verify(notificationRepository).save(any(Notification.class));
    }
    
    @Test
    void testNotifyOrderStatusChanged_withAssignedWaiter() {
        User waiter = new User("Waiter", "WAITER");
        ReflectionTestUtils.setField(waiter, "id", 11L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 101L);
        order.setAssignedWaiter(waiter);
        order.setTableNumber(3);
        order.setOrderStatus(uk.ac.rhul.cs2810.team28.model.order.OrderStatus.READY);

        when(userRepository.findById(1L)).thenReturn(Optional.of(waiter));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderStatusChanged(order, "updated", 1L);

        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate, atLeastOnce())
                .convertAndSend(anyString(), any(Notification.class));
    }
    
    @Test
    void testNotifyOrderDelivered_withUser() {
        User user = new User("Customer", "CUSTOMER");
        ReflectionTestUtils.setField(user, "id", 12L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 102L);
        order.setUser(user);
        order.setTableNumber(4);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderDelivered(order, "", 1L);

        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate, atLeastOnce())
                .convertAndSend(anyString(), any(Notification.class));
    }
    
    @Test
    void testNotifyNewCustomerOrder_skipsKitchenUserWithNullId() {
        User kitchenUser1 = new User("Kitchen1", "KITCHEN"); // null id on purpose
        User kitchenUser2 = new User("Kitchen2", "KITCHEN");
        ReflectionTestUtils.setField(kitchenUser2, "id", 22L);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 103L);
        order.setTableNumber(5);

        when(userRepository.findByRole("KITCHEN"))
                .thenReturn(List.of(kitchenUser1, kitchenUser2));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyNewCustomerOrder(order, 1L);

        verify(userRepository).findByRole("KITCHEN");
        verify(notificationRepository, times(1)).save(any(Notification.class));
        verify(messagingTemplate, atLeastOnce())
                .convertAndSend(anyString(), any(Notification.class));
    }
    
    @Test
    void testNotifyOrderStatusChanged_withTableAssignedWaiter() {
        User waiter = new User("Waiter", "WAITER");
        ReflectionTestUtils.setField(waiter, "id", 15L);

        uk.ac.rhul.cs2810.team28.model.table.RestaurantTable table =
                new uk.ac.rhul.cs2810.team28.model.table.RestaurantTable();
        table.setAssignedWaiter(waiter);

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 110L);
        order.setTable(table);
        order.setAssignedWaiter(null);
        order.setUser(null);
        order.setTableNumber(7);
        order.setOrderStatus(uk.ac.rhul.cs2810.team28.model.order.OrderStatus.IN_PROGRESS);

        when(userRepository.findById(1L)).thenReturn(Optional.of(waiter));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.notifyOrderStatusChanged(order, "table waiter branch", 1L);

        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate, atLeastOnce())
                .convertAndSend(anyString(), any(uk.ac.rhul.cs2810.team28.model.notification.Notification.class));
    }
    
    @Test
    void testNotifyOrderStatusChanged_noRecipient_returnsEarly() {
        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 111L);
        order.setAssignedWaiter(null);
        order.setTable(null);
        order.setUser(null);
        order.setOrderStatus(uk.ac.rhul.cs2810.team28.model.order.OrderStatus.PENDING);

        notificationService.notifyOrderStatusChanged(order, "no recipient", 1L);

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyTableStatusChanged() {
        notificationService.notifyTableStatusChanged(5, "Table status changed");

        verify(messagingTemplate).convertAndSend(eq("/topic/manager-dashboard"),
        		any(uk.ac.rhul.cs2810.team28.dto.ManagerDashboardEvent.class));
    }
    
    @Test
    void testNotifyStockLevelUpdated() {
        notificationService.notifyStockLevelUpdated("Stock updated");

        verify(messagingTemplate).convertAndSend(eq("/topic/manager-dashboard"),
        		any(uk.ac.rhul.cs2810.team28.dto.ManagerDashboardEvent.class));
    }
    
    @Test
    void testNotifyNewCustomerOrder_nullOrder_returnsEarly() {
        notificationService.notifyNewCustomerOrder(null, 1L);

        verify(userRepository, never()).findByRole(anyString());
        verify(notificationRepository, never()).save(any(Notification.class));
        verify(messagingTemplate, never()).convertAndSend(anyString(), any(Notification.class));
    }
    
    @Test
    void testNotifyOrderCreated_userIdNull_doesNothing() {
        User user = new User("Test", "WAITER"); // id stays null

        uk.ac.rhul.cs2810.team28.model.order.Order order =
                new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 120L);
        order.setUser(user);
        order.setTableNumber(5);

        notificationService.notifyOrderCreated(order, 1L);

        verify(notificationRepository, never()).save(any(Notification.class));
        verify(messagingTemplate, never()).convertAndSend(anyString(), any(Notification.class));
    }
    
    @Test
    void testCreateAndDispatchNotification_threeArgOverload() {
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification result = notificationService.createAndDispatchNotification(
                1L,
                "hello",
                NotificationType.ORDER_CREATED
        );

        assertNotNull(result);
        verify(notificationRepository).save(any(Notification.class));
        verify(messagingTemplate).convertAndSend(
                eq("/user/1/queue/notifications"),
                any(Notification.class)
        );
        verify(messagingTemplate).convertAndSend(
                eq("/topic/notifications"),
                any(Notification.class)
        );
    }

    @Test
    void testNotifyWaiterOrderReady_nullCases() {
        // order is null
        notificationService.notifyWaiterOrderReady(null, 1L);
        // order user is null
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        notificationService.notifyWaiterOrderReady(order, 1L);
        // order user id is null
        order.setUser(new User());
        notificationService.notifyWaiterOrderReady(order, 1L);

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderCreated_nullCases() {
        // order is null
        notificationService.notifyOrderCreated(null, 1L);
        // order user is null
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        notificationService.notifyOrderCreated(order, 1L);

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyKitchenUpdate_nullCases() {
        // order is null
        notificationService.notifyKitchenUpdate(null, "msg", 1L);
        // order user is null
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        notificationService.notifyKitchenUpdate(order, "", 1L); // order.id is null -> "N/A" branch
        notificationService.notifyKitchenUpdate(order, null, 1L);
        
        // order with id but null user
        ReflectionTestUtils.setField(order, "id", 123L);
        notificationService.notifyKitchenUpdate(order, "   ", 1L); // order.id is not null -> id branch
        
        // order user is not null but id is null
        order.setUser(new User());
        notificationService.notifyKitchenUpdate(order, "test", 1L);

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyKitchenStaff_nullOrder_returnsEarly() {
        notificationService.notifyKitchenStaff(null, "msg", 1L);
        verify(userRepository, never()).findByRole(anyString());
    }

    @Test
    void testResolveRecipientId_variousBranches() {
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        
        // order is null (resolveRecipientId is private, test via public method)
        notificationService.notifyOrderStatusChanged(null, "msg", 1L);
        
        // assignedWaiter is not null but id is null
        order.setAssignedWaiter(new User());
        notificationService.notifyOrderStatusChanged(order, "msg", 1L);
        
        // table is not null but assignedWaiter is null
        order.setAssignedWaiter(null);
        order.setTable(new uk.ac.rhul.cs2810.team28.model.table.RestaurantTable());
        notificationService.notifyOrderStatusChanged(order, "msg", 1L);
        
        // table assignedWaiter is not null but id is null
        order.getTable().setAssignedWaiter(new User());
        notificationService.notifyOrderStatusChanged(order, "msg", 1L);
        
        // user is not null but id is null
        order.setTable(null);
        order.setUser(new User());
        notificationService.notifyOrderStatusChanged(order, "msg", 1L);

        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderStatusChanged_blankContext() {
        User user = new User("Test", "WAITER");
        ReflectionTestUtils.setField(user, "id", 1L);
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 99L);
        order.setUser(user);

        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        notificationService.notifyOrderStatusChanged(order, null, 1L);
        notificationService.notifyOrderStatusChanged(order, "  ", 1L);

        verify(notificationRepository, times(2)).save(any(Notification.class));
    }

    @Test
    void testCreateNotification_creatorNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        Notification result = notificationService.createNotification(1L, 999L, "message", NotificationType.ALERT);
        
        assertNotNull(result);
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void testNotifyKitchenStaff_skipsUserWithNullId() {
        User kitchenUser = new User("Kitchen", "KITCHEN"); // null id
        when(userRepository.findByRole("KITCHEN")).thenReturn(List.of(kitchenUser));
        
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 100L);
        
        notificationService.notifyKitchenStaff(order, "msg", 1L);
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderDelivered_noRecipient() {
        notificationService.notifyOrderDelivered(null, "context", 1L);
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderRedoRequested_noRecipient() {
        notificationService.notifyOrderRedoRequested(null, "context", 1L);
        verify(notificationRepository, never()).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderDelivered_blankContext() {
        User user = new User("Test", "WAITER");
        ReflectionTestUtils.setField(user, "id", 1L);
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 99L);
        order.setUser(user);

        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        notificationService.notifyOrderDelivered(order, null, 1L);
        notificationService.notifyOrderDelivered(order, "", 1L);

        verify(notificationRepository, times(2)).save(any(Notification.class));
    }

    @Test
    void testNotifyOrderRedoRequested_blankContext() {
        User user = new User("Test", "WAITER");
        ReflectionTestUtils.setField(user, "id", 1L);
        uk.ac.rhul.cs2810.team28.model.order.Order order = new uk.ac.rhul.cs2810.team28.model.order.Order();
        ReflectionTestUtils.setField(order, "id", 99L);
        order.setUser(user);

        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        notificationService.notifyOrderRedoRequested(order, null, 1L);
        notificationService.notifyOrderRedoRequested(order, "   ", 1L);

        verify(notificationRepository, times(2)).save(any(Notification.class));
    }
}
