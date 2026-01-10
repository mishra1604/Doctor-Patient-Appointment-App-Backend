package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    @Query("SELECT c FROM Appointment c WHERE c.patient.id = :patientId")
    Optional<List<Appointment>> findAppointmentsByPatientId(Integer patientId);

    @Query("SELECT c FROM Appointment c WHERE c.patient.id = :patientId AND (c.status = 'COMPLETED' or c.status = 'CANCELLED')")
    Optional<List<Appointment>> findPastPatientAppointments(Integer patientId);

    @Query("SELECT c FROM Appointment c WHERE c.patient.id = :patientId AND c.status = 'COMPLETED'")
    Optional<List<Appointment>> findPastCompletedPatientAppointments(Integer patientId);

    @Query("SELECT c FROM Appointment c WHERE c.patient.id = :patientId AND c.status = 'BOOKED'")
    Optional<List<Appointment>> findFuturePatientAppointments(Integer patientId);

    @Query("SELECT c FROM Appointment c WHERE c.doctor.id = :doctorId")
    Optional<List<Appointment>> findAllAppointmentsForDoctor(Integer doctorId);
}
