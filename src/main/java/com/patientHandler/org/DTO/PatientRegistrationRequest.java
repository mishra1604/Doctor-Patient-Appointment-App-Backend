package com.patientHandler.org.DTO;

import lombok.Data;

@Data
public class PatientRegistrationRequest {
    private String email;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String gender;
    private String address;
    private String dateOfBirth;
}
