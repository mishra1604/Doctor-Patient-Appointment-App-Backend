package com.patientHandler.org.service;

import com.patientHandler.org.entity.Appointment;
import com.patientHandler.org.entity.Doctor;
import com.patientHandler.org.entity.Patient;
import com.patientHandler.org.exceptions.ResourceNotFoundException;
import com.patientHandler.org.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;


    public Optional<List<Appointment>> getPatientAppointmentList(Patient patient) {
        return appointmentRepository.findAppointmentsByPatientId(patient.getId());
    }

    public Optional<List<Appointment>> getPastPatientAppointmentList(Patient patient) {
        return appointmentRepository.findPastPatientAppointments(patient.getId());
    }

    public Optional<List<Appointment>> getPastCompletedPatientAppointmentList(Patient patient) {
        return appointmentRepository.findPastCompletedPatientAppointments(patient.getId());
    }

    public Optional<List<Appointment>> getFuturePatientAppointmentList(Patient patient) {
        return appointmentRepository.findFuturePatientAppointments(patient.getId());
    }

    public List<Appointment> findAllAppointmentsForDoctor(Doctor doctor) {
        return appointmentRepository.findAllAppointmentsForDoctor(doctor.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("No Appointments Exist for the given Doctor ID: " + doctor.getId() + "Doctor Name: " + doctor.getUser().getFullName())
                );
    }
}
