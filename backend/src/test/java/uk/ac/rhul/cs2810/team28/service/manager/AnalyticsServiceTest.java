package uk.ac.rhul.cs2810.team28.service.manager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.ac.rhul.cs2810.team28.dto.AnalyticsDTO;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;

// Adjust these imports if your Menu models are in a different folder
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuCategory;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    private List<Order> mockOrders;

    @BeforeEach
    void setUp() {
        mockOrders = new ArrayList<>();
    }

    @Test
    void getAnalytics_FullBranchCoverage() {
        // ==========================================
        // 1. Setup Orders to hit every Stream branch
        // ==========================================

        // Branch 1: Status == SERVED, Date is valid, Category is NULL (Hits "OTHER" branch)
        mockOrders.add(createOrder(OrderStatus.SERVED, 15.0, LocalDateTime.of(2023, 10, 1, 10, 0),
                List.of(createOrderItem("Burger", false, 15.0, 5.0, 1))
        ));

        // Branch 2: Status != SERVED but Price > 0. Category is VALID.
        // Also contains a duplicate item "Burger" to hit the itemMap.containsKey() TRUE branch.
        mockOrders.add(createOrder(OrderStatus.PENDING, 20.0, LocalDateTime.of(2023, 10, 1, 11, 0),
                List.of(
                        createOrderItem("Burger", true, 15.0, 5.0, 1),
                        createOrderItem("Fries", true, 5.0, 1.0, 1)
                )
        ));

        // Branch 3: Status != SERVED and Price == 0. (Filtered out completely)
        mockOrders.add(createOrder(OrderStatus.PENDING, 0.0, LocalDateTime.of(2023, 10, 1, 12, 0),
                List.of()
        ));

        // Branch 4: Status == SERVED but Date == null. (Filtered out of daily grouping, but kept for items/categories)
        mockOrders.add(createOrder(OrderStatus.SERVED, 10.0, null,
                List.of(createOrderItem("HiddenItem", true, 10.0, 2.0, 1))
        ));

        // Branch 5: Generate 9 more unique items so we have > 10 items total to test the .limit(10) branch
        for (int i = 1; i <= 9; i++) {
            mockOrders.add(createOrder(OrderStatus.SERVED, 10.0, LocalDateTime.of(2023, 10, 2, 10, 0),
                    List.of(createOrderItem("Item" + i, true, 10.0, 5.0, i)) // Increasing qty to vary profit
            ));
        }

        when(orderRepository.findAll()).thenReturn(mockOrders);

        // ==========================================
        // 2. Execute Service
        // ==========================================
        AnalyticsDTO result = analyticsService.getAnalytics();

        // ==========================================
        // 3. Assertions
        // ==========================================
        assertNotNull(result);

        // Daily Stats: Should only contain 2023-10-01 and 2023-10-02 (Null date order is excluded here)
        assertEquals(2, result.getDailyStats().size());
        assertEquals("2023-10-01", result.getDailyStats().get(0).getDate());

        // Revenue for 2023-10-01: Order 1 (15) + Order 2 (20) = 35
        assertEquals(35.0, result.getDailyStats().get(0).getRevenue());

        // Profit for 2023-10-01: Burger(10) + Burger(10) + Fries(4) = 24
        assertEquals(24.0, result.getDailyStats().get(0).getProfit());

        // Category Stats: Ensure "OTHER" fallback worked, and "TEST_CATEGORY" worked
        assertTrue(result.getCategoryStats().stream().anyMatch(c -> c.getCategory().equals("OTHER")));
        assertTrue(result.getCategoryStats().stream().anyMatch(c -> c.getCategory().equals("TEST_CATEGORY")));

        // Top Items: We generated 3 base items + 9 loop items = 12 total distinct items.
        // The limit(10) should truncate the bottom 2.
        assertEquals(10, result.getTopItems().size());

        // Validate Burger map merging logic worked (Qty 1 + Qty 1 = 2)
        AnalyticsDTO.ItemProfitDTO burgerStat = result.getTopItems().stream()
                .filter(i -> i.getName().equals("Burger"))
                .findFirst()
                .orElseThrow();
        assertEquals(2, burgerStat.getQuantity());
        assertEquals(20.0, burgerStat.getProfit()); // 10 profit * 2
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Order createOrder(OrderStatus status, double total, LocalDateTime date, List<OrderItem> items) {
        Order order = mock(Order.class);
        lenient().when(order.getOrderStatus()).thenReturn(status);
        lenient().when(order.getTotalPrice()).thenReturn(total);
        lenient().when(order.getCreatedAt()).thenReturn(date);
        lenient().when(order.getOrderItems()).thenReturn(items);
        return order;
    }

    private OrderItem createOrderItem(String itemName, boolean hasCategory, double price, double cost, int qty) {
        OrderItem orderItem = mock(OrderItem.class);
        lenient().when(orderItem.getPriceAtOrderTime()).thenReturn(price);
        lenient().when(orderItem.getCostPriceAtOrderTime()).thenReturn(cost);
        lenient().when(orderItem.getQuantity()).thenReturn(qty);

        MenuItem menuItem = mock(MenuItem.class);
        lenient().when(menuItem.getName()).thenReturn(itemName);

        if (hasCategory) {
            MenuCategory mockCat = mock(MenuCategory.class);
            lenient().when(mockCat.name()).thenReturn("TEST_CATEGORY");
            lenient().when(menuItem.getCategory()).thenReturn(mockCat);
        } else {
            lenient().when(menuItem.getCategory()).thenReturn(null);
        }

        lenient().when(orderItem.getMenuItem()).thenReturn(menuItem);
        return orderItem;
    }
}