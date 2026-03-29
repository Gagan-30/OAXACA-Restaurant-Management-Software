package uk.ac.rhul.cs2810.team28.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

public class DashboardSummaryTest {
  //test that the constructor correctly clculates dashboard values
  @Test
  public void testConstructorCalculations() {
    // Tables
    TableStatusDTO t1 = new TableStatusDTO();
    t1.setStatus("AVAILABLE");
    
    TableStatusDTO t2 = new TableStatusDTO();
    t2.setStatus("OCCUPIED");
    
    //Orders
    OrderDTO o1 = new OrderDTO();
    OrderDTO o2 = new OrderDTO();
    
    //service Requests
    ServiceRequestDTO sr1 = new ServiceRequestDTO();
    sr1.setStatus("PENDING");
    
    ServiceRequestDTO sr2 = new ServiceRequestDTO();
    sr2.setStatus("COMPLETED");
    
    //Low stock Items
    LowStockItemDTO item1 = new LowStockItemDTO();
    LowStockItemDTO item2 = new LowStockItemDTO();
    
    //Lists 
    List<TableStatusDTO> tables = Arrays.asList(t1, t2);
    List<OrderDTO> orders = Arrays.asList(o1, o2);
    List<ServiceRequestDTO> serviceRequests = Arrays.asList(sr1, sr2);
    List<LowStockItemDTO> LowStockItems = Arrays.asList(item1, item2);
    
    // create summary
    DashboardSummary summary = new DashboardSummary(tables, orders, serviceRequests, LowStockItems);
    
    // Assertions
    assertEquals(2, summary.getTotalTables());
    assertEquals(1, summary.getOccupiedTables());
    assertEquals(1, summary.getAvailableTables());
    assertEquals(2, summary.getActiveOrders());
    assertEquals(1, summary.getPendingServiceRequests());
    assertEquals(2, summary.getLowStockCount());
  }
  
  // Test null inputs
  @Test
  public void testConstructorWithNullLists() {
    DashboardSummary summary = new DashboardSummary(null, null, null, null);
    
    assertEquals(0, summary.getTotalTables());
    assertEquals(0, summary.getOccupiedTables());
    assertEquals(0, summary.getAvailableTables());
    assertEquals(0, summary.getActiveOrders());
    assertEquals(0, summary.getPendingServiceRequests());
    assertEquals(0, summary.getLowStockCount());
  }
  
  @Test
  public void testConstructorWithEmptyLists() {
    DashboardSummary summary = new DashboardSummary(Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
    
    assertEquals(0, summary.getTotalTables());
    assertEquals(0, summary.getOccupiedTables());
    assertEquals(0, summary.getAvailableTables());
    assertEquals(0, summary.getActiveOrders());
    assertEquals(0, summary.getPendingServiceRequests());
    assertEquals(0, summary.getLowStockCount());
  }
  
  //tests getter and setter and ensures data can be stored and retrieved correctly
  @Test
  public void testGettersAndSetters() {
    DashboardSummary summary = new DashboardSummary();
    summary.setTotalTables(12);
    summary.setOccupiedTables(6);
    summary.setAvailableTables(6);
    summary.setActiveOrders(5);
    summary.setPendingServiceRequests(3);
    summary.setLowStockCount(4);
    
    assertEquals(12, summary.getTotalTables());
    assertEquals(6, summary.getOccupiedTables());
    assertEquals(6, summary.getAvailableTables());
    assertEquals(5, summary.getActiveOrders());
    assertEquals(3, summary.getPendingServiceRequests());
    assertEquals(4, summary.getLowStockCount());
  }
}