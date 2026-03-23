package uk.ac.rhul.cs2810.team28.repository.servicerequest;

import org.springframework.data.repository.CrudRepository;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequest;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequestStatus;

import java.util.List;

public interface ServiceRequestRepository extends CrudRepository<ServiceRequest, Long> {
    
    List<ServiceRequest> findByStatus(ServiceRequestStatus status);
    
    List<ServiceRequest> findByTableId(Integer tableId);
    
    List<ServiceRequest> findByStatusNotOrderByCreatedAtDesc(ServiceRequestStatus status);
    
    List<ServiceRequest> findByRequestTypeAndStatus(String requestType, ServiceRequestStatus status);
}