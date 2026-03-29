package uk.ac.rhul.cs2810.team28.service.manager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import uk.ac.rhul.cs2810.team28.dto.DashboardSummary;
import uk.ac.rhul.cs2810.team28.dto.LowStockItemDTO;
import uk.ac.rhul.cs2810.team28.dto.ManagerDashboardResponse;
import uk.ac.rhul.cs2810.team28.dto.MenuItemDTO;
import uk.ac.rhul.cs2810.team28.dto.OrderDTO;
import uk.ac.rhul.cs2810.team28.dto.ServiceRequestDTO;
import uk.ac.rhul.cs2810.team28.dto.TableStatusDTO;
import uk.ac.rhul.cs2810.team28.model.inventory.InventoryItem;
import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequest;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequestStatus;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.repository.inventory.InventoryRepository;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.servicerequest.ServiceRequestRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;

class ManagerDashboardServiceTest {

    private TableRepository tableRepository;
    private OrderRepository orderRepository;
    private ServiceRequestRepository serviceRequestRepository;
    private InventoryRepository inventoryRepository;
    private MenuItemRepository menuItemRepository;
    private SimpMessagingTemplate messagingTemplate;

    private ManagerDashboardService managerDashboardService;

    @BeforeEach
    void setUp() {
        tableRepository = mock(TableRepository.class);
        orderRepository = mock(OrderRepository.class);
        serviceRequestRepository = mock(ServiceRequestRepository.class);
        inventoryRepository = mock(InventoryRepository.class);
        menuItemRepository = mock(MenuItemRepository.class);
        messagingTemplate = mock(SimpMessagingTemplate.class);

        managerDashboardService = new ManagerDashboardService(
                tableRepository,
                orderRepository,
                serviceRequestRepository,
                inventoryRepository,
                menuItemRepository,
                messagingTemplate
        );
    }

    // test dashboard data returns all sections
    @Test
    void getDashboardData_returnsCompleteResponse() {
        RestaurantTable table = new RestaurantTable();

        Order activeOrder = new Order();
        activeOrder.setId(1L);
        activeOrder.setOrderStatus(OrderStatus.PENDING);

        ServiceRequest request = new ServiceRequest();
        request.setStatus(ServiceRequestStatus.PENDING);

        InventoryItem inventoryItem = new InventoryItem("Rice", 2, 5, "kg");

        MenuItem menuItem = new MenuItem();
        menuItem.setQuantity(2);
        menuItem.setLowStockThreshold(5);

        when(tableRepository.findAll()).thenReturn(List.of(table));
        when(orderRepository.findAll()).thenReturn(List.of(activeOrder));
        when(serviceRequestRepository.findAll()).thenReturn(List.of(request));
        when(inventoryRepository.findAll()).thenReturn(List.of(inventoryItem));
        when(menuItemRepository.findAll()).thenReturn(List.of(menuItem));

        ManagerDashboardResponse result = managerDashboardService.getDashboardData();

        assertNotNull(result);
        assertEquals(1, result.getTables().size());
        assertEquals(1, result.getOrders().size());
        assertEquals(1, result.getServiceRequests().size());
        assertEquals(2, result.getLowStockItems().size());
        assertEquals(1, result.getAllMenuItems().size());
    }

    // test table statuses are converted to dto list
    @Test
    void getAllTableStatuses_returnsDtoList() {
        RestaurantTable table = new RestaurantTable();
        when(tableRepository.findAll()).thenReturn(List.of(table));

        List<TableStatusDTO> result = managerDashboardService.getAllTableStatuses();

        assertEquals(1, result.size());
    }

    // test cancelled and served orders are excluded
    @Test
    void getActiveOrders_filtersCancelledAndServedOrders() {
        Order pendingOrder = new Order();
        pendingOrder.setId(1L);
        pendingOrder.setOrderStatus(OrderStatus.PENDING);

        Order servedOrder = new Order();
        servedOrder.setId(2L);
        servedOrder.setOrderStatus(OrderStatus.SERVED);

        Order cancelledOrder = new Order();
        cancelledOrder.setId(3L);
        cancelledOrder.setOrderStatus(OrderStatus.CANCELLED);

        when(orderRepository.findAll()).thenReturn(List.of(pendingOrder, servedOrder, cancelledOrder));

        List<OrderDTO> result = managerDashboardService.getActiveOrders();

        assertEquals(1, result.size());
    }

    // test only unresolved service requests are returned
    @Test
    void getOutstandingServiceRequests_filtersResolvedRequests() {
        ServiceRequest pendingRequest = new ServiceRequest();
        pendingRequest.setStatus(ServiceRequestStatus.PENDING);

        ServiceRequest resolvedRequest = new ServiceRequest();
        resolvedRequest.setStatus(ServiceRequestStatus.RESOLVED);

        when(serviceRequestRepository.findAll()).thenReturn(List.of(pendingRequest, resolvedRequest));

        List<ServiceRequestDTO> result = managerDashboardService.getOutstandingServiceRequests();

        assertEquals(1, result.size());
    }

    // test low stock items include inventory and menu items
    @Test
    void getLowStockItems_returnsInventoryAndMenuLowStockItems() {
        InventoryItem lowInventory = new InventoryItem("Rice", 2, 5, "kg");
        InventoryItem okInventory = new InventoryItem("Milk", 10, 5, "litres");

        MenuItem lowMenuItem = new MenuItem();
        lowMenuItem.setQuantity(1);
        lowMenuItem.setLowStockThreshold(3);

        MenuItem okMenuItem = new MenuItem();
        okMenuItem.setQuantity(10);
        okMenuItem.setLowStockThreshold(3);

        when(inventoryRepository.findAll()).thenReturn(List.of(lowInventory, okInventory));
        when(menuItemRepository.findAll()).thenReturn(List.of(lowMenuItem, okMenuItem));

        List<LowStockItemDTO> result = managerDashboardService.getLowStockItems();

        assertEquals(2, result.size());
    }

    // test menu items are converted to dto list
    @Test
    void getAllMenuItems_returnsDtoList() {
        MenuItem item = new MenuItem();
        when(menuItemRepository.findAll()).thenReturn(List.of(item));

        List<MenuItemDTO> result = managerDashboardService.getAllMenuItems();

        assertEquals(1, result.size());
    }

    // test dashboard update sends two websocket messages
    @Test
    void broadcastDashboardUpdate_sendsMessages() {
        when(tableRepository.findAll()).thenReturn(List.of());
        when(orderRepository.findAll()).thenReturn(List.of());
        when(serviceRequestRepository.findAll()).thenReturn(List.of());
        when(inventoryRepository.findAll()).thenReturn(List.of());
        when(menuItemRepository.findAll()).thenReturn(List.of());

        managerDashboardService.broadcastDashboardUpdate("TEST_EVENT");

        verify(messagingTemplate).convertAndSend(eq("/topic/manager-dashboard"), any(ManagerDashboardResponse.class));
        verify(messagingTemplate).convertAndSend(eq("/topic/manager-dashboard/events"), any(ManagerDashboardService.DashboardEvent.class));
    }

    // test scheduled broadcast calls normal broadcast
    @Test
    void scheduledBroadcast_runsWithoutError() {
        when(tableRepository.findAll()).thenReturn(List.of());
        when(orderRepository.findAll()).thenReturn(List.of());
        when(serviceRequestRepository.findAll()).thenReturn(List.of());
        when(inventoryRepository.findAll()).thenReturn(List.of());
        when(menuItemRepository.findAll()).thenReturn(List.of());

        assertDoesNotThrow(() -> managerDashboardService.scheduledBroadcast());
    }

    // test dashboard event constructor and getters
    @Test
    void dashboardEvent_constructorAndGetters_workCorrectly() {
        DashboardSummary summary = mock(DashboardSummary.class);

        ManagerDashboardService.DashboardEvent event =
                new ManagerDashboardService.DashboardEvent("UPDATE", summary);

        assertEquals("UPDATE", event.getEventType());
        assertEquals(summary, event.getSummary());
        assertTrue(event.getTimestamp() > 0);
    }

    // test dashboard event setters
    @Test
    void dashboardEvent_setters_workCorrectly() {
        DashboardSummary summary1 = mock(DashboardSummary.class);
        DashboardSummary summary2 = mock(DashboardSummary.class);

        ManagerDashboardService.DashboardEvent event =
                new ManagerDashboardService.DashboardEvent("OLD", summary1);

        event.setEventType("NEW");
        event.setSummary(summary2);
        event.setTimestamp(123L);

        assertEquals("NEW", event.getEventType());
        assertEquals(summary2, event.getSummary());
        assertEquals(123L, event.getTimestamp());
    }
}