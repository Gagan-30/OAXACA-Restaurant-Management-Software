package uk.ac.rhul.cs2810.team28.service.manager;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.dto.*;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Service class for manager dashboard data aggregation from multiple sources.
 */
@Service
public class ManagerDashboardService {

    private final TableRepository tableRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Constructor for ManagerDashboardService.
     * 
     * @param tableRepository    the table repository
     * @param orderRepository    the order repository
     * @param menuItemRepository the menu item repository
     * @param messagingTemplate  the messaging template
     */
    public ManagerDashboardService(
            TableRepository tableRepository,
            OrderRepository orderRepository,
            MenuItemRepository menuItemRepository,
            SimpMessagingTemplate messagingTemplate) {
        this.tableRepository = tableRepository;
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Aggregates all manager dashboard data.
     *
     * @return complete dashboard response with all aggregated data
     */
    public ManagerDashboardResponse getDashboardData() {
        List<TableStatusDTO> tables = getAllTableStatuses();
        List<OrderDTO> orders = getActiveOrders();
        List<LowStockItemDTO> lowStockItems = getLowStockItems();
        List<MenuItemDTO> allMenuItems = getAllMenuItems();

        return new ManagerDashboardResponse(tables, orders, lowStockItems, allMenuItems);
    }

    /**
     * Gets the statuses of all tables in the repository.
     *
     * @return list of table status DTOs
     */
    public List<TableStatusDTO> getAllTableStatuses() {
        return StreamSupport.stream(tableRepository.findAll().spliterator(), false)
                .map(TableStatusDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Gets all active orders except for cancelled & served orders.
     *
     * @return list of active order DTOs
     */
    public List<OrderDTO> getActiveOrders() {
        List<OrderStatus> excludedStatuses = List.of(
                OrderStatus.SERVED,
                OrderStatus.CANCELLED);

        return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
                .filter(order -> !excludedStatuses.contains(order.getOrderStatus()))
                .map(OrderDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Gets all low stock items where stock level is below or at threshold.
     *
     * @return list of low stock item DTOs
     */
    public List<LowStockItemDTO> getLowStockItems() {
        // Get low stock menu items
        return StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .filter(item -> item.getQuantity() != null && item.getQuantity() <= item.getLowStockThreshold())
                .map(LowStockItemDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Gets all menu items as DTOs for the dashboard.
     *
     * @return list of menu item DTOs
     */
    public List<MenuItemDTO> getAllMenuItems() {
        return StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .map(MenuItemDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Broadcasts dashboard updates to all subscribed manager clients.
     *
     * @param eventType event type that triggered update
     */
    public void broadcastDashboardUpdate(String eventType) {
        ManagerDashboardResponse dashboardData = getDashboardData();
        messagingTemplate.convertAndSend("/topic/manager-dashboard", dashboardData);

        // Also send event-specific notification
        DashboardEvent event = new DashboardEvent(eventType, dashboardData.getSummary());
        messagingTemplate.convertAndSend("/topic/manager-dashboard/events", event);
    }

    /**
     * Broadcasts dashboard updates periodically (every 5 seconds).
     */
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 1000)
    public void scheduledBroadcast() {
        broadcastDashboardUpdate("POLL");
    }

    /**
     * Inner class for dashboard events.
     */
    public static class DashboardEvent {
        private String eventType;
        private DashboardSummary summary;
        private long timestamp;

        /**
         * Constructor for DashboardEvent.
         * 
         * @param eventType the event type
         * @param summary   the dashboard summary
         */
        public DashboardEvent(String eventType, DashboardSummary summary) {
            this.eventType = eventType;
            this.summary = summary;
            this.timestamp = System.currentTimeMillis();
        }

        /**
         * Gets the event type.
         * 
         * @return the event type
         */
        public String getEventType() {
            return eventType;
        }

        /**
         * Sets the event type.
         * 
         * @param eventType the event type
         */
        public void setEventType(String eventType) {
            this.eventType = eventType;
        }

        /**
         * Gets the dashboard summary.
         * 
         * @return the dashboard summary
         */
        public DashboardSummary getSummary() {
            return summary;
        }

        /**
         * Sets the dashboard summary.
         * 
         * @param summary the dashboard summary
         */
        public void setSummary(DashboardSummary summary) {
            this.summary = summary;
        }

        /**
         * Gets the timestamp.
         * 
         * @return the timestamp
         */
        public long getTimestamp() {
            return timestamp;
        }

        /**
         * Sets the timestamp.
         * 
         * @param timestamp the timestamp
         */
        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }
    }
}