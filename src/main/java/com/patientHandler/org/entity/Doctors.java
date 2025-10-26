package com.patientHandler.org.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Getter
@Setter
@Builder
@Table(name = "Doctors")
public class Doctors {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private Users user;

    private String specialization;

    @Column(name = "max_appointments_per_day ")
    private Integer maxAppointmentsPerDay;

    @Column(name = "consultation_fee")
    private Integer consultationFee;

    @Column(name = "working_start")
    private LocalTime workingStart;

    @Column(name = "workingEnd")
    private LocalTime workingEnd;
}
