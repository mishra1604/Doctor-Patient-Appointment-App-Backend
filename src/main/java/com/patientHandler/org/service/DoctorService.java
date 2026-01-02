package com.patientHandler.org.service;

import com.patientHandler.org.DTO.DoctorProfileDTO;
import com.patientHandler.org.DTO.DoctorRegistrationRequest;
import com.patientHandler.org.entity.Doctor;
import com.patientHandler.org.entity.User;
import com.patientHandler.org.enums.Role;
import com.patientHandler.org.exceptions.ResourceNotFoundException;
import com.patientHandler.org.repository.DoctorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {

    private final UsersService usersService;
    private final DoctorRepository doctorRepository;

    @Transactional
    public Boolean registerNewDoctor(DoctorRegistrationRequest doctorDetails) {
        try {
            User userMap = new User();
            userMap.setEmail(doctorDetails.getEmail());
            userMap.setPasswordHash(doctorDetails.getPassword());
            userMap.setRole(Role.PATIENT);
            userMap.setFullName(doctorDetails.getFullName());
            userMap.setPhoneNumber(doctorDetails.getPhoneNumber());

            usersService.createUser(userMap);
            log.info("User successfully created");

            Doctor doctorMap = new Doctor();
            doctorMap.setUser(userMap);
            doctorMap.setSpecialization(doctorDetails.getSpecialization());
            doctorMap.setConsultationFee(doctorDetails.getConsultationFee());
            doctorMap.setMaxAppointmentsPerDay(doctorDetails.getMaxAppointmentsPerDay());
            doctorMap.setWorkingStart(doctorDetails.getWorkingStart());
            doctorMap.setWorkingEnd(doctorDetails.getWorkingEnd());
            doctorRepository.save(doctorMap);
            return true;
        } catch (IllegalAccessError e) {
            log.error("Validation failed with registering new doctor: " + e.getMessage());
            throw new IllegalAccessError("Failed to register new doctor: " + e.getMessage());
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation during doctor registration : " + e.getMessage());
            throw new DataIntegrityViolationException("Failed to register new doctor: " + e.getMessage());
        } catch (Exception e) {
            log.error("Exception occured while registering new doctor" + e.getMessage());
            throw new RuntimeException("Failed to register new doctor: " + e.getMessage());
        }
    }

    public DoctorProfileDTO getDoctorProfile(String emailAddress) {
        User user = usersService.findByEmail(emailAddress);

        Doctor doctor = doctorRepository.findDoctorByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resource Not Found - Doctor does not exist: " + emailAddress));

        return DoctorProfileDTO.builder()
                .id(doctor.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .specialization(doctor.getSpecialization())
                .consultationFee(doctor.getConsultationFee())
                .maxAppointmentsPerDay(doctor.getMaxAppointmentsPerDay())
                .workingStart(doctor.getWorkingStart())
                .workingEnd(doctor.getWorkingEnd())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
