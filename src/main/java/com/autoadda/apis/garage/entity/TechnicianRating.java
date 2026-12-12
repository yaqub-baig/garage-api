package com.autoadda.apis.garage.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * A customer's rating of one technician who worked on a work order.
 * Always submitted together with (and owned by) the work order's GarageRating.
 */
@Entity
@Table(name = "technician_rating",
        uniqueConstraints = @UniqueConstraint(name = "uk_technician_rating_work_order_technician",
                columnNames = {"work_order_id", "technician_id"}))
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class TechnicianRating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "garage_rating_id", nullable = false)
    @JsonIgnore
    private GarageRating garageRating;

    @ManyToOne
    @JoinColumn(name = "technician_id", nullable = false)
    @JsonIgnore
    private Technician technician;

    @ManyToOne
    @JoinColumn(name = "work_order_id", nullable = false)
    @JsonIgnore
    private WorkOrder workOrder;

    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Column(name = "comment", length = 1000)
    private String comment;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
