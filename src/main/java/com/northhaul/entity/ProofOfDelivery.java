package com.northhaul.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "proof_of_delivery")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProofOfDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "shipment_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Shipment shipment;

    @Column(nullable = false)
    private String fileType;  // e.g. "image/jpeg"

    @Column(nullable = false)
    private String filePath;  // path on server

    private String originalFileName;

    private Long uploadedBy;  // user ID

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(updatable = false)
    private LocalDateTime uploadTimestamp;

    @PrePersist
    protected void onCreate() {
        this.uploadTimestamp = LocalDateTime.now();
    }
}
