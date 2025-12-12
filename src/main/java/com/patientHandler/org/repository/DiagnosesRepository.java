package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Diagnoses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DiagnosesRepository extends JpaRepository<Diagnoses, Integer> {

    @Query("SELECT c FROM Diagnoses c WHERE c.appointment.id = :appointmentId")
    Optional<List<Diagnoses>> listOfDiagnosesForPatientAppointment(Integer appointmentId);
}
