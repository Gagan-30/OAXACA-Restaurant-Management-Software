package uk.ac.rhul.cs2810.team28.model.servicerequest;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ServiceRequestTest {

    @Test
    void testDefaultConstructor() {
        ServiceRequest request = new ServiceRequest();

        // Check defaults
        assertNotNull(request.getCreatedAt());
        assertEquals(ServiceRequestStatus.PENDING, request.getStatus());
        assertNull(request.getResolvedAt());
    }

    @Test
    void testParameterizedConstructor() {
        // We can pass null for the enum just to test the assignment logic
        ServiceRequest request = new ServiceRequest(5, null, "Customer needs napkins");

        assertEquals(5, request.getTableId());
        assertNull(request.getRequestType());
        assertEquals("Customer needs napkins", request.getNotes());

        // Check defaults applied by this constructor
        assertNotNull(request.getCreatedAt());
        assertEquals(ServiceRequestStatus.PENDING, request.getStatus());
        assertNull(request.getResolvedAt());
    }

    @Test
    void testStandardGettersAndSetters() {
        ServiceRequest request = new ServiceRequest();

        request.setId(100L);
        request.setTableId(12);
        request.setNotes("Spilled drink");

        LocalDateTime now = LocalDateTime.now();
        request.setCreatedAt(now);

        // We use null for the request type enum to avoid needing the exact enum values in this test
        request.setRequestType(null);

        assertEquals(100L, request.getId());
        assertEquals(12, request.getTableId());
        assertEquals("Spilled drink", request.getNotes());
        assertEquals(now, request.getCreatedAt());
        assertNull(request.getRequestType());
    }

    // ==========================================
    // SET STATUS BRANCH TESTS
    // ==========================================

    @Test
    void testSetStatus_NotResolved_DoesNotSetResolvedAt() {
        ServiceRequest request = new ServiceRequest();

        // Branch: status != RESOLVED
        request.setStatus(ServiceRequestStatus.PENDING);

        assertEquals(ServiceRequestStatus.PENDING, request.getStatus());
        assertNull(request.getResolvedAt()); // Should still be null
    }

    @Test
    void testSetStatus_Resolved_WhenResolvedAtIsNull_SetsResolvedAt() {
        ServiceRequest request = new ServiceRequest();
        assertNull(request.getResolvedAt()); // Ensure it starts null

        // Branch: status == RESOLVED && resolvedAt == null
        request.setStatus(ServiceRequestStatus.RESOLVED);

        assertEquals(ServiceRequestStatus.RESOLVED, request.getStatus());
        assertNotNull(request.getResolvedAt()); // Should be automatically set to now()
    }

    @Test
    void testSetStatus_Resolved_WhenResolvedAtIsAlreadySet_DoesNotOverwrite() {
        ServiceRequest request = new ServiceRequest();

        LocalDateTime pastTime = LocalDateTime.of(2023, 1, 1, 12, 0);
        request.setResolvedAt(pastTime);

        // Branch: status == RESOLVED && resolvedAt != null
        request.setStatus(ServiceRequestStatus.RESOLVED);

        assertEquals(ServiceRequestStatus.RESOLVED, request.getStatus());
        // Verify it did NOT get overwritten by LocalDateTime.now()
        assertEquals(pastTime, request.getResolvedAt());
    }
}