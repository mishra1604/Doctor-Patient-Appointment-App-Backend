package com.patientHandler.org.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Getter
@Setter
@Builder
@Table(name = "Prescriptions")
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @Column(name = "prescribed_at")
    private LocalDateTime prescribedAt = LocalDateTime.now();

    private String notes;

//    @OneToMany(mappedBy = "prescriptions", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Medications> medications;
}
