package uk.ac.rhul.cs2810.team28.dto;

import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.table.RestaurantTable;
import uk.ac.rhul.cs2810.team28.model.table.TableStatus;
import uk.ac.rhul.cs2810.team28.model.user.User;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TableStatusDTOTest {
  
  // TEST 1: Default constructor
  @Test
  void defaultConstructorTest() {
      TableStatusDTO dto = new TableStatusDTO();

      assertNull(dto.getId());
      assertNull(dto.getTableNumber());
      assertNull(dto.getStatus());
      assertNull(dto.getCurrentOrderId());
      assertNull(dto.getCapacity());
      assertNull(dto.getSection());
      assertNull(dto.getCurrentGuests());
      assertNull(dto.getAssignedWaiterName());
      assertNull(dto.getLastUpdated());
  }
  
  // TEST 2: Constructor taking RestaurantTable as parameter
  @Test
  void restaurantTableParameterConstructorTest() {
      RestaurantTable table = new RestaurantTable();
      table.setId(1L);
      table.setTableNumber(10);
      table.setTableStatus(TableStatus.OCCUPIED);
      table.setCurrentOrderId(100L);
      table.setCapacity(5);
      table.setSection("Main Floor");
      table.setCurrentGuests(3);
      
      User waiter = new User();
      waiter.setName("waiter man");
      table.setAssignedWaiter(waiter);
      table.setLastUpdated(LocalDateTime.now().minusMinutes(10));

      TableStatusDTO dto = new TableStatusDTO(table);

      assertEquals(1L, dto.getId());
      assertEquals(10, dto.getTableNumber());
      assertEquals("OCCUPIED", dto.getStatus());
      assertEquals(100L, dto.getCurrentOrderId());
      assertEquals(5, dto.getCapacity());
      assertEquals("Main Floor", dto.getSection());
      assertEquals(3, dto.getCurrentGuests());
      assertEquals("waiter man", dto.getAssignedWaiterName());
      assertNotNull(dto.getLastUpdated());
  }
  
  //TEST 3: Setters tests
  @Test
  void settersTest() {
    TableStatusDTO dto = new TableStatusDTO();

    dto.setId(1L);
    dto.setTableNumber(10);
    dto.setStatus("CLEANING");
    dto.setCurrentOrderId(null);
    dto.setCapacity(6);
    dto.setSection("Upstairs");
    dto.setCurrentGuests(0);
    dto.setAssignedWaiterName("setter man");
    dto.setLastUpdated(LocalDateTime.of(2000, 1, 1, 1, 1));

    assertEquals(1L, dto.getId());
    assertEquals(10, dto.getTableNumber());
    assertEquals("CLEANING", dto.getStatus());
    assertNull(dto.getCurrentOrderId());
    assertEquals(6, dto.getCapacity());
    assertEquals("Upstairs", dto.getSection());
    assertEquals(0, dto.getCurrentGuests());
    assertEquals("setter man", dto.getAssignedWaiterName());
    assertEquals(LocalDateTime.of(2000, 1, 1, 1, 1), dto.getLastUpdated());
  }
}
