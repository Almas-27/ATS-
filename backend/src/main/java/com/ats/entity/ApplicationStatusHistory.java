package com.ats.entity;

import com.ats.entity.enums.ApplicationStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "application_status_history",
    indexes = @Index(name = "idx_history_app_date", columnList = "application_id, changed_at")
)
public class ApplicationStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, foreignKey = @ForeignKey(name = "fk_history_application"))
    private Application application;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private ApplicationStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private ApplicationStatus toStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by_user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_history_user"))
    private User changedBy;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;

    @PrePersist
    protected void onCreate() {
        this.changedAt = Instant.now();
    }

    public ApplicationStatusHistory() {}

    public ApplicationStatusHistory(Application application, ApplicationStatus fromStatus,
                                    ApplicationStatus toStatus, User changedBy, String remarks) {
        this.application = application;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.remarks = remarks;
    }

    public Long getId() { return id; }
    public Application getApplication() { return application; }
    public ApplicationStatus getFromStatus() { return fromStatus; }
    public ApplicationStatus getToStatus() { return toStatus; }
    public User getChangedBy() { return changedBy; }
    public String getRemarks() { return remarks; }
    public Instant getChangedAt() { return changedAt; }
}
