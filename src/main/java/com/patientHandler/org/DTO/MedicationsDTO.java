package com.patientHandler.org.DTO;


import lombok.*;

import java.util.Date;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
public class MedicationsDTO {
    Integer medicationId;
    String name;
    String description;
    String dosage;
    String frequency;
    String duration;
    String instruction;
    Date prescribedAt;
}
