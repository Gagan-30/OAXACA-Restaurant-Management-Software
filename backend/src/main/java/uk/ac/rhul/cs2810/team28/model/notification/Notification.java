package uk.ac.rhul.cs2810.team28.model.notification;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * Entity representing the 'Notification' table for messages that are sent as alerts.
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

    /**
     * Default constructor for JPA.
     */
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

    /**
     * Gets the notification ID.
     * 
     * @return notification ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the notification ID.
     * 
     * @param id notification ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the user ID.
     * 
     * @return user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID.
     * 
     * @param userId user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the notification type.
     * 
     * @return notification type
     */
    public NotificationType getType() {
        return type;
    }

    /**
     * Sets the notification type.
     * 
     * @param type notification type
     */
    public void setType(NotificationType type) {
        this.type = type;
    }

    /**
     * Gets the notification message.
     * 
     * @return notification message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the notification message.
     * 
     * @param message notification message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the creation time.
     * 
     * @return creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation time.
     * 
     * @param createdAt creation time
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Checks if the notification is read.
     * 
     * @return true if read, false otherwise
     */
    public boolean isRead() {
        return read;
    }

    /**
     * Sets the read status.
     * 
     * @param read read status
     */
    public void setRead(boolean read) {
        this.read = read;
    }

    /**
     * Gets the creator of the notification.
     * 
     * @return creator of the notification
     */
    public uk.ac.rhul.cs2810.team28.model.user.User getCreatedBy() {
        return createdBy;
    }

    /**
     * Sets the creator of the notification.
     * 
     * @param createdBy creator of the notification
     */
    public void setCreatedBy(uk.ac.rhul.cs2810.team28.model.user.User createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * Gets the creator's username.
     * 
     * @return creator's username
     */
    @JsonProperty("createdByUsername")
    public String getCreatedByUsername() {
        return createdBy != null ? createdBy.getUsername() : null;
    }

    /**
     * Gets the creator's role.
     * 
     * @return creator's role
     */
    @JsonProperty("createdByRole")
    public String getCreatedByRole() {
        return createdBy != null ? createdBy.getRole() : null;
    }

}