package com.patientHandler.org.service;

import com.patientHandler.org.entity.Patients;
import com.patientHandler.org.entity.Users;
import com.patientHandler.org.enums.Role;
import com.patientHandler.org.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {
    private final PatientRepository patientRepository;
    private final UsersService usersService;

    public Boolean registerNewPatient(HashMap patientDetails) {
        Users userMap = new Users();
        Patients patientMap = new Patients();

        try {
            userMap.setEmail((String) patientDetails.get("email"));
            userMap.setPasswordHash((String) patientDetails.get("password"));
            userMap.setRole(Role.PATIENT);
            userMap.setFullName((String) patientDetails.get("full_name"));
            userMap.setPhoneNumber((String) patientDetails.get("phone_number"));
            usersService.createUser(userMap);
            log.info("User successfully created");
        } catch (Exception e) {
            log.error("Error occured in creating a user: " + e.getMessage());
        }

        try {
            patientMap.setUser(userMap);
            String[] dateOfBirth = ((String) patientDetails.get("date_of_birth")).split("-");
            patientMap.setDateOfBirth(LocalDate.of(Integer.parseInt(dateOfBirth[0]), Integer.parseInt(dateOfBirth[1]), Integer.parseInt(dateOfBirth[2])));
            patientMap.setGender((String) patientDetails.get("gender"));
            patientMap.setAddress((String) patientDetails.get("address"));
            patientRepository.save(patientMap);
            return true;
        } catch (Exception e) {
            log.error("Exception occured in creating a new patient: " + e.getMessage());

            // deleting the previously created user
            usersService.deleteUser(userMap);
            return false;
        }
    }

    public HashMap generatePatientProfile(String emailAddress) {
        Users user = usersService.findByEmail(emailAddress);
        HashMap<String, Object> patientProfile = new HashMap<>();

        Patients patient = patientRepository.findPatientByUserId(user.getId());
        String dateOfBirth = patient.getDateOfBirth().toString();

        patientProfile.put("Full Name", user.getFullName());
        patientProfile.put("Date Of Birth", dateOfBirth);
        patientProfile.put("Address", patient.getAddress());
        patientProfile.put("Gender", patient.getGender());
        patientProfile.put("Phone Number", user.getPhoneNumber());
        patientProfile.put("Account Creation Date", user.getCreatedAt());

        return patientProfile;
    }
}
