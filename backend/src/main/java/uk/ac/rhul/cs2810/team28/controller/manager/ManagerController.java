package uk.ac.rhul.cs2810.team28.controller.manager;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.team28.dto.*;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.manager.ManagerDashboardService;
import uk.ac.rhul.cs2810.team28.service.manager.AnalyticsService;

/**
 * Rest controller for a Manager Dashboard.
 */
@RestController
@RequestMapping("/api/manager")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class ManagerController {
    private final UserRepository userRepository;
    private final ManagerDashboardService managerDashboardService;
    private final AnalyticsService analyticsService;

    /**
     * Constructs new ManagerController with dashboard service and user repository.
     * 
     * @param userRepository          The user repository.
     * @param managerDashboardService The manager dashboard service.
     * @param analyticsService        The analytics service.
     */
    public ManagerController(UserRepository userRepository,
            ManagerDashboardService managerDashboardService,
            AnalyticsService analyticsService) {
        this.userRepository = userRepository;
        this.managerDashboardService = managerDashboardService;
        this.analyticsService = analyticsService;
    }

    /**
     * Gets dashboard data: table status, active orders, and low stock items.
     * 
     * @return dashboard data
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ManagerDashboardResponse> getDashboard() {
        return ResponseEntity.ok(managerDashboardService.getDashboardData());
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
     * Gets analytics data for charts.
     * 
     * @return analytics data
     */
    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsDTO> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }
}