package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Integer> {

    @Query("SELECT c FROM Doctor c WHERE c.user.id = :userId")
    Optional<Doctor> findDoctorByUserId(Integer userId);
}
