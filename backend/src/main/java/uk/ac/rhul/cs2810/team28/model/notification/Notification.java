package uk.ac.rhul.cs2810.team28.model.notification;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * Entity representing the 'Notification' table.
 */
@Entity
@Table(name = "notification")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @ManyToOne
    @JoinColumn(name = "created_by_user_id")
    @JsonIgnore
    private uk.ac.rhul.cs2810.team28.model.user.User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "read")
    private boolean read;

    // Default constructor for JPA
    public Notification() {
    }

    /**
     * Notification Constructor.
     * 
     * @param userId  Long id of user to send notification to.
     * @param type    enum NotificationType detailing type of notification being
     *                sent.
     * @param message string message to send to the recipient in the notification.
     */
    public Notification(Long userId, NotificationType type, String message) {
        this.userId = userId;
        this.type = type;
        this.message = message;
        this.createdAt = LocalDateTime.now();
        this.read = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public uk.ac.rhul.cs2810.team28.model.user.User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(uk.ac.rhul.cs2810.team28.model.user.User createdBy) {
        this.createdBy = createdBy;
    }

    @JsonProperty("createdByUsername")
    public String getCreatedByUsername() {
        return createdBy != null ? createdBy.getUsername() : null;
    }

    @JsonProperty("createdByRole")
    public String getCreatedByRole() {
        return createdBy != null ? createdBy.getRole() : null;
    }

}