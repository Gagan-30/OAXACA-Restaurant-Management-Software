package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequest;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequestStatus;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequestType;

//class for testing the ServiceRequestDTO data transfer object
public class ServiceRequestDTOTest {
  
  
  //TEST 1: default constructor
  @Test
  void defaultConstructorTest() {
    ServiceRequestDTO dto = new ServiceRequestDTO();
    assertNull(dto.getTableId());
    assertNull(dto.getRequestType());
    assertNull(dto.getStatus());
    assertNull(dto.getCreatedAt());
    assertNull(dto.getResolvedAt());
    assertNull(dto.getNotes());
    assertEquals(0, dto.getTimeElapsedMinutes());;
  }
  
  //TEST 2: Constructor test when taking ServiceRequest as a parameter
  @Test
  void serviceRequestParameterConstructorTest() {
    ServiceRequest request = new ServiceRequest();
    request.setId(1L);
    request.setTableId(10);
    request.setRequestType(ServiceRequestType.REQUEST_BILL);
    request.setStatus(ServiceRequestStatus.PENDING);
    request.setCreatedAt(LocalDateTime.now().minusMinutes(25));
    request.setResolvedAt(null);
    request.setNotes("HELLO");

    ServiceRequestDTO dto = new ServiceRequestDTO(request);

    assertEquals(1L, dto.getId());
    assertEquals(10, dto.getTableId());
    assertEquals("REQUEST_BILL", dto.getRequestType());
    assertEquals("PENDING", dto.getStatus());
    assertNotNull(dto.getCreatedAt());
    assertNull(dto.getResolvedAt());
    assertEquals("HELLO", dto.getNotes());
    assertEquals(25, dto.getTimeElapsedMinutes());
  }
  
  // TEST 3: Constructor with ServiceRequest when request is RESOLVED (elapsed time should be 0)
  @Test
  void constructorWhenRequestIsResolvedTest() {
    ServiceRequest request = new ServiceRequest();
    request.setStatus(ServiceRequestStatus.RESOLVED);
    request.setCreatedAt(LocalDateTime.now().minusHours(2));

    ServiceRequestDTO dto = new ServiceRequestDTO(request);
    assertEquals("RESOLVED", dto.getStatus());
    assertEquals(0, dto.getTimeElapsedMinutes());
  }
  
  //TEST 4: setters test
  @Test
  void settersTest() {
    ServiceRequestDTO dto = new ServiceRequestDTO();

    dto.setId(1L);
    dto.setTableId(10);
    dto.setRequestType("REQUEST_BILL");
    dto.setStatus("PENDING");
    dto.setCreatedAt(LocalDateTime.of(2026, 3, 1, 10, 0));
    dto.setResolvedAt(LocalDateTime.of(2026, 3, 1, 10, 30));
    dto.setNotes("bill pending");
    dto.setTimeElapsedMinutes(45);

    assertEquals(1L, dto.getId());
    assertEquals(10, dto.getTableId());
    assertEquals("REQUEST_BILL", dto.getRequestType());
    assertEquals("PENDING", dto.getStatus());
    assertEquals(LocalDateTime.of(2026, 3, 1, 10, 0), dto.getCreatedAt());
    assertEquals(LocalDateTime.of(2026, 3, 1, 10, 30), dto.getResolvedAt());
    assertEquals("bill pending", dto.getNotes());
    assertEquals(45, dto.getTimeElapsedMinutes());
  }
}
