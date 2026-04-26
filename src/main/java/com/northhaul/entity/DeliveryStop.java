package com.northhaul.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_stops")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Column(nullable = false)
    private int sequenceOrder;  // 1, 2, 3... for multi-stop routes

    @Column(nullable = false)
    private String location;

    private String contactName;
    private String contactPhone;
    private String status;  // "pending", "completed"

    private LocalDateTime estimatedArrival;
    private LocalDateTime actualArrival;
}
