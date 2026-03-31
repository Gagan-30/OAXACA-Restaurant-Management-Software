package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.user.User;

class StaffMemberDTOTest {

    @Test
    void testDefaultConstructorAndSettersGetters() {
        StaffMemberDTO dto = new StaffMemberDTO();

        // Test Setters
        dto.setId(1L);
        dto.setName("John Doe");
        dto.setUsername("johndoe");
        dto.setRole("MANAGER");
        dto.setSalesCount(15);
        dto.setTotalRevenue(150.50);
        dto.setTotalProfit(50.25);

        // Test Getters
        assertEquals(1L, dto.getId());
        assertEquals("John Doe", dto.getName());
        assertEquals("johndoe", dto.getUsername());
        assertEquals("MANAGER", dto.getRole());
        assertEquals(15, dto.getSalesCount());
        assertEquals(150.50, dto.getTotalRevenue());
        assertEquals(50.25, dto.getTotalProfit());
    }

    @Test
    void testUserMappingConstructor() {
        // Mock the User entity to strictly control the returned data
        User mockUser = mock(User.class);
        when(mockUser.getId()).thenReturn(2L);
        when(mockUser.getName()).thenReturn("Jane Smith");
        when(mockUser.getUsername()).thenReturn("janesmith");
        when(mockUser.getRole()).thenReturn("WAITER");
        when(mockUser.getSalesCount()).thenReturn(30);
        when(mockUser.getTotalRevenue()).thenReturn(300.00);
        when(mockUser.getTotalProfit()).thenReturn(100.00);

        // Instantiate the DTO using the custom constructor
        StaffMemberDTO dto = new StaffMemberDTO(mockUser);

        // Verify all fields mapped correctly
        assertEquals(2L, dto.getId());
        assertEquals("Jane Smith", dto.getName());
        assertEquals("janesmith", dto.getUsername());
        assertEquals("WAITER", dto.getRole());
        assertEquals(30, dto.getSalesCount());
        assertEquals(300.00, dto.getTotalRevenue());
        assertEquals(100.00, dto.getTotalProfit());
    }
}