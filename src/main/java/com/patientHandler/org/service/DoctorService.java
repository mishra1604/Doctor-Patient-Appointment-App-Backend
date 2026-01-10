package com.patientHandler.org.service;

import com.patientHandler.org.DTO.DoctorProfileDTO;
import com.patientHandler.org.DTO.DoctorRegistrationRequest;
import com.patientHandler.org.DTO.ListOfPatientsDTO;
import com.patientHandler.org.DTO.PatientProfileDTO;
import com.patientHandler.org.entity.Appointment;
import com.patientHandler.org.entity.Doctor;
import com.patientHandler.org.entity.Patient;
import com.patientHandler.org.entity.User;
import com.patientHandler.org.enums.Role;
import com.patientHandler.org.exceptions.ResourceNotFoundException;
import com.patientHandler.org.repository.DoctorRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {

    private final UsersService usersService;
    private final DoctorRepository doctorRepository;
    private final AppointmentService appointmentService;
    private final PatientService patientService;

    @Transactional
    public Boolean registerNewDoctor(DoctorRegistrationRequest doctorDetails) {
        try {
            User userMap = new User();
            userMap.setEmail(doctorDetails.getEmail());
            userMap.setPasswordHash(doctorDetails.getPassword());
            userMap.setRole(Role.DOCTOR);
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

    public Doctor getDoctorObject(String emailAddress) {
        User user = usersService.findByEmail(emailAddress);
        log.info("User Found, name: " + user.getFullName() + "user ID: " + user.getId());
        return doctorRepository.findDoctorByUserId(user.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Resource Not Found - Doctor User does not exist: ")
                );
    }

    @Transactional
    public DoctorProfileDTO updateDoctorDetails(DoctorRegistrationRequest doctorDetails) {
        try {
            Map<String, String> updatedDetails = getStringMap(doctorDetails);
            User updatedUser = usersService.updateUser(updatedDetails);

            Doctor oldDoctorDetails = getDoctorObject(doctorDetails.getEmail());

            Doctor newDoctorMap = new Doctor().builder()
                    .id(oldDoctorDetails.getId())
                    .user(oldDoctorDetails.getUser())
                    .specialization(doctorDetails.getSpecialization())
                    .maxAppointmentsPerDay(doctorDetails.getMaxAppointmentsPerDay())
                    .consultationFee(doctorDetails.getConsultationFee())
                    .workingStart(doctorDetails.getWorkingStart())
                    .workingEnd(doctorDetails.getWorkingEnd())
                    .build();

            doctorRepository.save(newDoctorMap);
            return getDoctorProfile(doctorDetails.getEmail());
        } catch (RuntimeException e) {
            log.info("Error occurred in updating doctor details: " + e.getMessage());
            throw new RuntimeException("Error occurred in saving doctor details: " + e.getMessage());
        }
    }

    private static Map<String, String> getStringMap(DoctorRegistrationRequest updatedProfile) {
        Map<String, String> updatedDetails = new HashMap<>();
        updatedDetails.put("email", updatedProfile.getEmail());
        updatedDetails.put("password", updatedProfile.getPassword());
        updatedDetails.put("fullName", updatedProfile.getFullName());
        updatedDetails.put("phoneNumber", updatedProfile.getPhoneNumber());
        return updatedDetails;
    }

    public ListOfPatientsDTO getAllPatients(String emailAddress) {
        Doctor doctor = getDoctorObject(emailAddress);

        List<Appointment> listOfAppointments = appointmentService.findAllAppointmentsForDoctor(doctor);

        HashSet<Integer> listOfPatientIds = new HashSet<>();
        for (Appointment appointment: listOfAppointments) {
            listOfPatientIds.add(appointment.getPatient().getId());
        }

        List<PatientProfileDTO> listOfPatients = new ArrayList<>();

        for (Integer patientId: listOfPatientIds) {
            Patient patient = patientService.findPatientById(patientId);
            PatientProfileDTO patientProfileDTO = new PatientProfileDTO().builder()
                    .fullName(patient.getUser().getFullName())
                    .dateOfBirth(patient.getDateOfBirth().format(DateTimeFormatter.ISO_DATE))
                    .phoneNumber(patient.getUser().getPhoneNumber())
                    .gender(patient.getGender())
                    .address(patient.getAddress()).build();
            listOfPatients.add(patientProfileDTO);
        }

        return new ListOfPatientsDTO(listOfPatients);
    }
}
