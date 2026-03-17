package uk.ac.rhul.cs2810.team28.model.servicerequest;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_request")
public class ServiceRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "table_id", nullable = false)
    private Integer tableId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private ServiceRequestType requestType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ServiceRequestStatus status;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    @Column(name = "notes", length = 300)
    private String notes;
    
    // Default constructor
    public ServiceRequest() {
        this.createdAt = LocalDateTime.now();
        this.status = ServiceRequestStatus.PENDING;
    }
    
    // Constructor with fields
    public ServiceRequest(Integer tableId, ServiceRequestType requestType, String notes) {
        this.tableId = tableId;
        this.requestType = requestType;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
        this.status = ServiceRequestStatus.PENDING;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getTableId() {
        return tableId;
    }
    
    public void setTableId(Integer tableId) {
        this.tableId = tableId;
    }
    
    public ServiceRequestType getRequestType() {
        return requestType;
    }
    
    public void setRequestType(ServiceRequestType requestType) {
        this.requestType = requestType;
    }
    
    public ServiceRequestStatus getStatus() {
        return status;
    }
    
    public void setStatus(ServiceRequestStatus status) {
        this.status = status;
        if (status == ServiceRequestStatus.RESOLVED && this.resolvedAt == null) {
            this.resolvedAt = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
    
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}