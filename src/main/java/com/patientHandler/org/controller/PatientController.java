package com.patientHandler.org.controller;

import com.patientHandler.org.DTO.DiagnosesDTO;
import com.patientHandler.org.DTO.MedicationsDTO;
import com.patientHandler.org.DTO.PatientRegistrationRequest;
import com.patientHandler.org.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/patientHandler/v1/patients")
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/register")
    public ResponseEntity<Object> registerPatient(@RequestBody PatientRegistrationRequest patientDetails) {
        log.info("provided patient details to register: {}", patientDetails);
        return ResponseEntity.ok().body(patientService.registerNewPatient(patientDetails));
    }

    @GetMapping("/viewPatientProfile")
    public ResponseEntity<Map<String, Object>> getPatientProfile(@RequestParam String emailAddress) {
        log.info("provided patient email to search: {}", emailAddress);
        return ResponseEntity.ok().body(patientService.generatePatientProfile(emailAddress));
    }

    @PutMapping("/update")
    public ResponseEntity<Map <String, String>> updatePatientProfile(@RequestBody PatientRegistrationRequest updatedProfile) {
        log.info("provided patient details to update: {}", updatedProfile);
        return ResponseEntity.ok().body(patientService.updatePatientProfile(updatedProfile));
    }

    @GetMapping("/getPatientAllAppointments")
    public ResponseEntity<List<HashMap <String, Object>>> getAppointments(@RequestParam String emailAddress) {
        log.info("patient: {} to fetch appointments for", emailAddress);
        return ResponseEntity.ok().body(patientService.getAllAppointments(emailAddress));
    }

    @GetMapping("/viewPatientPastAppointments")
    public ResponseEntity<List<HashMap <String, Object>>> getPatientPastAppointments(@RequestParam String emailAddress) {
        log.info("patient: {} to fetch past appointments for ", emailAddress);
        return ResponseEntity.ok().body(patientService.getPastPatientAppointments(emailAddress));
    }

    @GetMapping("/viewPatientFutureAppointments")
    public ResponseEntity<List<HashMap <String, Object>>> getPatientFutureAppointments(@RequestParam String emailAddress) {
        log.info("patient: {} to fetch future appointments for ", emailAddress);
        return ResponseEntity.ok().body(patientService.getFuturePatientAppointments(emailAddress));

    }

    @GetMapping("/viewAllPrescriptionsForPatient")
    public ResponseEntity<List<HashMap <String, Object>>> getAllPrescriptionsForAPatient(@RequestParam String emailAddress) {
        log.info("patient: {} to fetch all prescriptions for", emailAddress);
        return ResponseEntity.ok().body(patientService.getAllPrescriptionsForPatient(emailAddress));
    }

    @GetMapping("/viewAllDiagnosesForPatient")
    public ResponseEntity<List<DiagnosesDTO>> getAllDiagnosesForAPatient(@RequestParam String emailAddress) {
        log.info("patient: {} to fetch all diagnoses for", emailAddress);
        return ResponseEntity.ok().body(patientService.getAllDiagnosesForPatient(emailAddress));
    }

    @GetMapping("/viewAllMedicationsForPatient")
    public ResponseEntity<List<MedicationsDTO>> getAllMedicationsForAPatient(@RequestParam String emailAddress) {
        log.info("patient: {} to fetch all medications for", emailAddress);
        return ResponseEntity.ok().body(patientService.getAllMedicationsForPatient(emailAddress));
    }
}


