package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Patients;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PatientRepository extends JpaRepository<Patients, Integer> {

    @Query("SELECT c FROM Patients c WHERE c.user.id = :userId")
    Patients findPatientByUserId(Integer userId);
}
