package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Patients;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patients, Integer> {

}
