package uk.ac.rhul.cs2810.team28.controller.manager.dto;

import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequest;
import uk.ac.rhul.cs2810.team28.model.servicerequest.ServiceRequestStatus;
import java.time.LocalDateTime;

public class ServiceRequestDTO {
    
    private Long id;
    private Integer tableId;
    private String requestType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private String notes;
    private long timeElapsedMinutes;
    
    public ServiceRequestDTO() {}
    
    public ServiceRequestDTO(ServiceRequest request) {
        this.id = request.getId();
        this.tableId = request.getTableId();
        this.requestType = request.getRequestType() != null ? request.getRequestType().name() : null;
        this.status = request.getStatus() != null ? request.getStatus().name() : null;
        this.createdAt = request.getCreatedAt();
        this.resolvedAt = request.getResolvedAt();
        this.notes = request.getNotes();
        
        // Calculate elapsed time (in minutes)
        if (request.getCreatedAt() != null && request.getStatus() != ServiceRequestStatus.RESOLVED) {
            this.timeElapsedMinutes = java.time.Duration.between(request.getCreatedAt(), LocalDateTime.now()).toMinutes();
        }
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
    
    public String getRequestType() {
        return requestType;
    }
    
    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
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
    
    public long getTimeElapsedMinutes() {
        return timeElapsedMinutes;
    }
    
    public void setTimeElapsedMinutes(long timeElapsedMinutes) {
        this.timeElapsedMinutes = timeElapsedMinutes;
    }
}