package com.patientHandler.org.DTO;

import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
public class DoctorProfileDTO {
    private Integer id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String specialization;
    private Double consultationFee;
    private Integer maxAppointmentsPerDay;
    private LocalTime workingStart;
    private LocalTime workingEnd;
    private LocalDateTime createdAt;
}
