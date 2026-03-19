package uk.ac.rhul.cs2810.team28.controller;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.team28.model.*;
import uk.ac.rhul.cs2810.team28.repository.*;

/**
 * Rest controller for a Manager Dashboard.
 */
@RestController
@RequestMapping("/api/manager")
public class ManagerDashboardController {
  private final TableRepository tableRepository;
  private final OrderRepository orderRepository;
  private final NotificationRepository notificationRepository;
  private final MenuItemRepository menuItemRepository;

  /**
   * Constructs new managerDashboardController with their repositories.
   *
   * @param tableRepository for table respository
   * 
   * @param orderRepository for order respository
   * 
   * @param notificationRepository for notification respository
   * 
   * @param menuItemRepository for menu item respository
   */
  public ManagerDashboardController(TableRepository tableRepository,
      OrderRepository orderRepository, NotificationRepository notificationRepository,
      MenuItemRepository menuItemRepository) {
    this.tableRepository = tableRepository;
    this.orderRepository = orderRepository;
    this.notificationRepository = notificationRepository;
    this.menuItemRepository = menuItemRepository;
  }

  /**
   * gets dashboard data, table status, active order, service request and low stocks.
   *
   * @return dashboard data
   * 
   */
  @GetMapping("/dashboard")
  public ResponseEntity<Map<String, List<String>>> getDashboard() {
    Map<String, List<String>> response = new HashMap<>();

    // Table statuses
    List<String> tableStatuses = new ArrayList<>();
    for (RestaurantTable table : tableRepository.findAll()) {
      String status = table.isOccupied() ? "Occupied" : "Free";
      String waiter =
          table.getAssignedWaiter() != null ? table.getAssignedWaiter().getName() : "Unassigned";
      tableStatuses.add(String.format("Table %d: %s (%d/%d guests) - Waiter: %s",
          table.getTableNumber(), status, table.getCurrentGuests(),
          table.getCapacity() != null ? table.getCapacity() : 0, waiter));
    }
    response.put("tableStatuses", tableStatuses);

    // Active orders
    List<String> activeOrders = new ArrayList<>();
    for (Order order : orderRepository.findAll()) {
      if (order.getOrderStatus() != OrderStatus.CANCELLED) {
        long minutes = order.getCreatedAt() != null
            ? Duration.between(order.getCreatedAt(), LocalDateTime.now()).toMinutes()
            : 0;
        activeOrders.add(String.format("Order #%d (Table %d): %s - %d min ago - £%.2f",
            order.getId(),
            order.getTableNumber(),
            order.getOrderStatus(),
            minutes,
            order.getTotalPrice()));
      }
    }
    response.put("activeOrders", activeOrders);

    // Service Requests (unread notifs)
    List<String> serviceRequests = new ArrayList<>();
    for (Notification notif : notificationRepository.findAll()) {
      if (!notif.isRead()) {
        long minutes = notif.getCreatedAt() != null
            ? Duration.between(notif.getCreatedAt(), LocalDateTime.now()).toMinutes()
            : 0;
        serviceRequests.add(
            String.format("%s: %s (%d mins ago)", notif.getType(), notif.getMessage(), minutes));
      }
    }
    response.put("serviceRequests", serviceRequests);

    // Low Stock Alerts
    List<String> lowStockAlerts = new ArrayList<>();
    int limit = 10;
    for (MenuItem item : menuItemRepository.findAll()) {
      if (item.getQuantity() != null && item.getQuantity() < limit) {
        String level =
            item.getQuantity() <= 0 ? "OUT OF STOCK" : item.getQuantity() < 3 ? "CRITICAL" : "LOW";
        lowStockAlerts
            .add(String.format("%s: %d left -%s", item.getName(), item.getQuantity(), level));
      }
    }
    response.put("lowStockAlerts", lowStockAlerts);

    return ResponseEntity.ok(response);
  }


}
