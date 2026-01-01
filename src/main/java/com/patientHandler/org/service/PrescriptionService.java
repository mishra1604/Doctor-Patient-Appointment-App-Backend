package com.patientHandler.org.service;

import com.patientHandler.org.entity.Appointment;
import com.patientHandler.org.entity.Prescription;
import com.patientHandler.org.exceptions.ResourceNotFoundException;
import com.patientHandler.org.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PrescriptionService {
    private final PrescriptionRepository prescriptionRepository;

    public List<Prescription> findPrescriptionsForAppointment(Appointment appointment) {
        return prescriptionRepository.findPrescriptionsForAppointmentId(appointment.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("no prescriptions exist for the specified appointmentId: " + appointment.getId())
                );
    }
}
