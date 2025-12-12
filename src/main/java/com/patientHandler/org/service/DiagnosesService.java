package com.patientHandler.org.service;

import com.patientHandler.org.entity.Appointment;
import com.patientHandler.org.entity.Diagnoses;
import com.patientHandler.org.exceptions.ResourceNotFoundException;
import com.patientHandler.org.repository.DiagnosesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiagnosesService {
    private final DiagnosesRepository diagnosesRepository;

    public List<Diagnoses> findDiagnosesForPatientAppointment(Appointment appointment) {
        return diagnosesRepository.listOfDiagnosesForPatientAppointment(appointment.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No Diagnoses exist for the specified appointmentId: " + appointment.getId())
                );
    }
}
