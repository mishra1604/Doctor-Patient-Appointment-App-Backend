package com.patientHandler.org.DTO;

import lombok.Data;

import java.time.LocalTime;

@Data
public class DoctorRegistrationRequest {
    private String email;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String specialization;
    private double consultationFee;
    private Integer maxAppointmentsPerDay;
    private LocalTime workingStart;
    private LocalTime workingEnd;

}
