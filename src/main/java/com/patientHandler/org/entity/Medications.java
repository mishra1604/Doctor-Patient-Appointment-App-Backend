package com.patientHandler.org.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Getter
@Setter
@Builder
@Table(name = "Medications")
public class Medications {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescriptions prescriptions;

    @Column(name = "medication_name", nullable = false, length = 100)
    private String medicationName;

    private String dosage;
    private String frequency;
    private String duration;
}
