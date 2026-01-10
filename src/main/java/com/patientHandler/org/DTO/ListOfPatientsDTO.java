package com.patientHandler.org.DTO;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@Builder
public class ListOfPatientsDTO {
    List<PatientProfileDTO> listOfPatients;
}
