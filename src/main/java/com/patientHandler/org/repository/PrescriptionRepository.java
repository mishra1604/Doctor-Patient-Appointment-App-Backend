package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    @Query("SELECT c FROM Prescription c WHERE c.appointment.id = :appointmentId")
    Optional<List<Prescription>> findPrescriptionsForAppointmentId(Integer appointmentId);
}
