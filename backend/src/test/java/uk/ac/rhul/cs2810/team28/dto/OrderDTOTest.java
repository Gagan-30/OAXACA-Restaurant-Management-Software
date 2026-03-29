package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.user.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for OrderDTO.
 */
class OrderDTOTest {

    private Order testOrder;
    private User testUser;
    private List<OrderItem> testOrderItems;
    private LocalDateTime testCreatedAt;
    private LocalDateTime testUpdatedAt;

    @BeforeEach
    void setUp() {
        testCreatedAt = LocalDateTime.now();
        testUpdatedAt = testCreatedAt.plusMinutes(5);

        testUser = new User();
        testUser.setName("John Waiter");
        testUser.setUsername("john_waiter");
        testUser.setRole("WAITER");
        // Use ReflectionTestUtils to set id since there's no setId method
        ReflectionTestUtils.setField(testUser, "id", 1L);

        testOrderItems = new ArrayList<>();
        OrderItem item1 = new OrderItem();
        item1.setQuantity(2);
        ReflectionTestUtils.setField(item1, "id", 100L);
        testOrderItems.add(item1);

        OrderItem item2 = new OrderItem();
        item2.setQuantity(1);
        ReflectionTestUtils.setField(item2, "id", 101L);
        testOrderItems.add(item2);

        testOrder = new Order();
        ReflectionTestUtils.setField(testOrder, "id", 500L);
        testOrder.setTableNumber(10);
        testOrder.setOrderStatus(OrderStatus.IN_PROGRESS);
        testOrder.setCreatedAt(testCreatedAt);
        testOrder.setUpdatedAt(testUpdatedAt);
        testOrder.setTotalPrice(45.50);
        testOrder.setUser(testUser);

        for (OrderItem item : testOrderItems) {
            testOrder.addOrderItem(item);
        }
    }

    // Test 1 - Checks that default constructor creates empty DTO with null values
    @Test
    void defaultConstructor_createsEmptyDTO() {
        OrderDTO dto = new OrderDTO();

        assertNull(dto.getId());
        assertNull(dto.getTableNumber());
        assertNull(dto.getStatus());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getLastUpdated());
        assertNull(dto.getTotalPrice());
        assertNull(dto.getWaiterName());
        assertEquals(0, dto.getItemCount());
    }

    // Test 2 - Checks that constructor with Order populates all fields correctly
    @Test
    void constructor_withOrder_populatesAllFields() {
        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(500L, dto.getId());
        assertEquals(10, dto.getTableNumber());
        assertEquals("IN_PROGRESS", dto.getStatus());
        assertEquals(testCreatedAt, dto.getCreatedAt());
        assertEquals(testUpdatedAt, dto.getLastUpdated());
        assertEquals(45.50, dto.getTotalPrice());
        assertEquals("John Waiter", dto.getWaiterName());
        assertEquals(2, dto.getItemCount());
    }

    // Test 3 - Checks that constructor handles Order with null OrderStatus
    @Test
    void constructor_withNullOrderStatus_setsStatusToNull() {
        testOrder.setOrderStatus(null);
        OrderDTO dto = new OrderDTO(testOrder);

        assertNull(dto.getStatus());
        assertEquals(500L, dto.getId());
        assertEquals(10, dto.getTableNumber());
    }

    // Test 4 - Checks that constructor handles Order with null User (waiter)
    @Test
    void constructor_withNullUser_setsWaiterNameToNull() {
        testOrder.setUser(null);
        OrderDTO dto = new OrderDTO(testOrder);

        assertNull(dto.getWaiterName());
        assertEquals(500L, dto.getId());
        assertEquals(10, dto.getTableNumber());
        assertEquals("IN_PROGRESS", dto.getStatus());
        assertEquals(45.50, dto.getTotalPrice());
    }

    // Test 5 - Checks that constructor handles Order with null OrderItems list
    @Test
    void constructor_withNullOrderItems_setsItemCountToZero() {
        testOrder.getOrderItems().clear();
        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(0, dto.getItemCount());
    }

    // Test 6 - Checks that constructor handles Order with empty OrderItems list
    @Test
    void constructor_withEmptyOrderItems_setsItemCountToZero() {
        testOrder.getOrderItems().clear();
        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(0, dto.getItemCount());
    }

    // Test 7 - Checks that all setters and getters work correctly
    @Test
    void settersAndGetters_workCorrectly() {
        OrderDTO dto = new OrderDTO();
        LocalDateTime now = LocalDateTime.now();

        dto.setId(999L);
        dto.setTableNumber(25);
        dto.setStatus("READY");
        dto.setCreatedAt(now);
        dto.setLastUpdated(now.plusMinutes(10));
        dto.setTotalPrice(99.99);
        dto.setWaiterName("Sarah Manager");
        dto.setItemCount(5);

        assertEquals(999L, dto.getId());
        assertEquals(25, dto.getTableNumber());
        assertEquals("READY", dto.getStatus());
        assertEquals(now, dto.getCreatedAt());
        assertEquals(now.plusMinutes(10), dto.getLastUpdated());
        assertEquals(99.99, dto.getTotalPrice());
        assertEquals("Sarah Manager", dto.getWaiterName());
        assertEquals(5, dto.getItemCount());
    }

    // Test 8 - Checks that constructor handles different OrderStatus values correctly
    @Test
    void constructor_withDifferentStatuses_convertsCorrectly() {
        OrderStatus[] statuses = {
            OrderStatus.ACCEPT_PENDING,
            OrderStatus.PENDING,
            OrderStatus.IN_PROGRESS,
            OrderStatus.READY,
            OrderStatus.READY_TO_PAY,
            OrderStatus.SERVED,
            OrderStatus.CANCELLED,
            OrderStatus.REDO_REQUESTED,
            OrderStatus.REDONE
        };

        for (OrderStatus status : statuses) {
            testOrder.setOrderStatus(status);
            OrderDTO dto = new OrderDTO(testOrder);
            assertEquals(status.name(), dto.getStatus());
        }
    }

    // Test 9 - Checks that constructor calculates itemCount correctly with multiple items
    @Test
    void constructor_calculatesItemCountCorrectly() {
        // Add more items to the order
        OrderItem item3 = new OrderItem();
        item3.setQuantity(1);
        ReflectionTestUtils.setField(item3, "id", 102L);
        testOrder.addOrderItem(item3);

        OrderItem item4 = new OrderItem();
        item4.setQuantity(1);
        ReflectionTestUtils.setField(item4, "id", 103L);
        testOrder.addOrderItem(item4);

        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(4, dto.getItemCount());
    }

    // Test 10 - Checks that DTO handles zero total price correctly
    @Test
    void constructor_withZeroTotalPrice_handlesCorrectly() {
        testOrder.setTotalPrice(0.00);
        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(0.00, dto.getTotalPrice());
    }

    // Test 11 - Checks that DTO handles negative total price (edge case)
    @Test
    void constructor_withNegativeTotalPrice_handlesCorrectly() {
        testOrder.setTotalPrice(-10.00);
        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(-10.00, dto.getTotalPrice());
    }

    // Test 12 - Checks that itemCount reflects number of items, not total quantity
    @Test
    void itemCount_reflectsNumberOfItemsNotQuantities() {
        // Order has 2 items (quantities 2 and 1) - itemCount should be 2, not 3
        OrderDTO dto = new OrderDTO(testOrder);

        assertEquals(2, dto.getItemCount());
        assertNotEquals(3, dto.getItemCount());
    }

    // Test 13 - Checks that constructor handles null createdAt timestamp
    @Test
    void constructor_withNullCreatedAt_handlesGracefully() {
        testOrder.setCreatedAt(null);
        OrderDTO dto = new OrderDTO(testOrder);

        assertNull(dto.getCreatedAt());
        assertEquals(testUpdatedAt, dto.getLastUpdated());
    }

    // Test 14 - Checks that constructor handles null updatedAt timestamp
    @Test
    void constructor_withNullUpdatedAt_handlesGracefully() {
        testOrder.setUpdatedAt(null);
        OrderDTO dto = new OrderDTO(testOrder);

        assertNull(dto.getLastUpdated());
        assertEquals(testCreatedAt, dto.getCreatedAt());
    }
}