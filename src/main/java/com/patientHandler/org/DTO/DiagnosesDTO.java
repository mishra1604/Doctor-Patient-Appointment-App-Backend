package com.patientHandler.org.DTO;

import lombok.*;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
public class DiagnosesDTO {
    Integer id;
    Integer appointmentId;
    String diagnosesText;
}
