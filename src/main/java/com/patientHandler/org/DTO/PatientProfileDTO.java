package com.patientHandler.org.DTO;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientProfileDTO {
    String fullName;
    String dateOfBirth;
    String address;
    String phoneNumber;
    String gender;
//    Integer NumberOfAppointments;
}
