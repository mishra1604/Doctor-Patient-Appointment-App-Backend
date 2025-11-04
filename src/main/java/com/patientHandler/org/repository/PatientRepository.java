package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Integer> {

    @Query("SELECT c FROM Patient c WHERE c.user.id = :userId")
    Optional<Patient> findPatientByUserId(Integer userId);
}
