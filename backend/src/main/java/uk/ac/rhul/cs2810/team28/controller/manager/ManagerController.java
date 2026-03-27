package uk.ac.rhul.cs2810.team28.controller.manager;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// import uk.ac.rhul.cs2810.team28.controller.manager.dto.LowStockItemDTO;
// import uk.ac.rhul.cs2810.team28.controller.manager.dto.ManagerDashboardResponse;
// import uk.ac.rhul.cs2810.team28.controller.manager.dto.OrderDTO;
// import uk.ac.rhul.cs2810.team28.controller.manager.dto.ServiceRequestDTO;
// import uk.ac.rhul.cs2810.team28.controller.manager.dto.TableStatusDTO;
import uk.ac.rhul.cs2810.team28.dto.*;
import uk.ac.rhul.cs2810.team28.model.inventory.InventoryItem;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequestStatus;
import uk.ac.rhul.cs2810.team28.repository.inventory.InventoryRepository;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;
import uk.ac.rhul.cs2810.team28.repository.servicerequest.ServiceRequestRepository;
import uk.ac.rhul.cs2810.team28.repository.table.TableRepository;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

/**
 * Rest controller for a Manager Dashboard.
 */
@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerController {
    private final TableRepository tableRepository;
    private final OrderRepository orderRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final InventoryRepository inventoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    /**
     * Constructs new managerDashboardController with their repositories.
     */
    public ManagerController(TableRepository tableRepository,
            OrderRepository orderRepository, ServiceRequestRepository serviceRequestRepository,
            InventoryRepository inventoryRepository, MenuItemRepository menuItemRepository,
            UserRepository userRepository) {
        this.tableRepository = tableRepository;
        this.orderRepository = orderRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.inventoryRepository = inventoryRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    /**
     * Gets dashboard data: table status, active orders, service requests and low
     * stock items.
     *
     * @return dashboard data
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ManagerDashboardResponse> getDashboard() {
        List<TableStatusDTO> tableStatuses = getTableStatuses();
        List<OrderDTO> activeOrders = getActiveOrders();
        List<ServiceRequestDTO> serviceRequests = getOutstandingServiceRequests();
        List<LowStockItemDTO> lowStockItems = getLowStockItems();
        List<MenuItemDTO> allMenuItems = getAllMenuItems();
        ManagerDashboardResponse response = new ManagerDashboardResponse(tableStatuses, activeOrders, serviceRequests,
                lowStockItems, allMenuItems);
        return ResponseEntity.ok(response);
    }

    /**
     * Gets all employees' data.
     * 
     * @return list of staff members
     */
    @GetMapping("/staff")
    public ResponseEntity<List<StaffMemberDTO>> getStaffMembers() {
        List<StaffMemberDTO> staff = StreamSupport.stream(userRepository.findAll().spliterator(), false)
                .map(StaffMemberDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(staff);
    }

    /**
     * Gets all table statuses.
     * 
     * @return list of table statuses
     */
    private List<TableStatusDTO> getTableStatuses() {
        return StreamSupport.stream(tableRepository.findAll().spliterator(), false)
                .map(TableStatusDTO::new).collect(Collectors.toList());
    }

    /**
     * Gets all active orders.
     * 
     * @return list of active orders
     */
    private List<OrderDTO> getActiveOrders() {
        List<OrderStatus> excludedStatuses = List.of(OrderStatus.SERVED, OrderStatus.CANCELLED);
        return StreamSupport.stream(orderRepository.findAll().spliterator(), false)
                .filter(order -> !excludedStatuses.contains(order.getOrderStatus())).map(OrderDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Gets all outstanding service requests.
     * 
     * @return list of outstanding service requests
     */
    private List<ServiceRequestDTO> getOutstandingServiceRequests() {
        return StreamSupport.stream(serviceRequestRepository.findAll().spliterator(), false)
                .filter(request -> request.getStatus() != ServiceRequestStatus.RESOLVED)
                .map(ServiceRequestDTO::new).collect(Collectors.toList());
    }

    /**
     * Gets all low stock items.
     * 
     * @return list of low stock items
     */
    private List<LowStockItemDTO> getLowStockItems() {
        List<LowStockItemDTO> lowStock = StreamSupport.stream(inventoryRepository.findAll().spliterator(), false)
                .filter(InventoryItem::isLowStock).map(LowStockItemDTO::new).collect(Collectors.toList());

        // Also check MenuItems
        List<LowStockItemDTO> lowMenu = StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .filter(item -> item.getQuantity() != null && item.getQuantity() <= item.getLowStockThreshold())
                .map(LowStockItemDTO::new).collect(Collectors.toList());

        lowStock.addAll(lowMenu);
        return lowStock;
    }

    /**
     * Gets all menu items as DTOs.
     * 
     * @return list of menu items
     */
    private List<MenuItemDTO> getAllMenuItems() {
        return StreamSupport.stream(menuItemRepository.findAll().spliterator(), false)
                .map(MenuItemDTO::new).collect(Collectors.toList());
    }
}