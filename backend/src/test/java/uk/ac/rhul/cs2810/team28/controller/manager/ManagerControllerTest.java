package uk.ac.rhul.cs2810.team28.controller.manager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import uk.ac.rhul.cs2810.team28.dto.AnalyticsDTO;
import uk.ac.rhul.cs2810.team28.dto.ManagerDashboardResponse;
import uk.ac.rhul.cs2810.team28.dto.StaffMemberDTO;
import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;
import uk.ac.rhul.cs2810.team28.service.manager.AnalyticsService;
import uk.ac.rhul.cs2810.team28.service.manager.ManagerDashboardService;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ManagerControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ManagerDashboardService managerDashboardService;

    @Mock
    private AnalyticsService analyticsService;

    @InjectMocks
    private ManagerController managerController;

    @BeforeEach
    void setUp() {
        // managerController is already injected by MockitoExtension
    }

    @Test
    void getDashboard_returnsDashboardData() {
        ManagerDashboardResponse mockResponse = new ManagerDashboardResponse();
        when(managerDashboardService.getDashboardData()).thenReturn(mockResponse);

        ResponseEntity<ManagerDashboardResponse> response = managerController.getDashboard();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
        verify(managerDashboardService).getDashboardData();
    }

    @Test
    void getStaffMembers_returnsListOfStaff() {
        User user1 = new User("John", "WAITER");
        ReflectionTestUtils.setField(user1, "id", 1L);
        User user2 = new User("Jane", "MANAGER");
        ReflectionTestUtils.setField(user2, "id", 2L);

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        ResponseEntity<List<StaffMemberDTO>> response = managerController.getStaffMembers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<StaffMemberDTO> body = response.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());
        assertEquals("John", body.get(0).getName());
        assertEquals("Jane", body.get(1).getName());
        verify(userRepository).findAll();
    }

    @Test
    void getAnalytics_returnsAnalyticsData() {
        AnalyticsDTO mockAnalytics = new AnalyticsDTO(List.of(), List.of(), List.of());
        when(analyticsService.getAnalytics()).thenReturn(mockAnalytics);

        ResponseEntity<AnalyticsDTO> response = managerController.getAnalytics();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockAnalytics, response.getBody());
        verify(analyticsService).getAnalytics();
    }
}
