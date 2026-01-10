package com.patientHandler.org.controller;

import com.patientHandler.org.DTO.DoctorProfileDTO;
import com.patientHandler.org.DTO.DoctorRegistrationRequest;
import com.patientHandler.org.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/patientHandler/v1/doctor")
public class DoctorController {

    private final DoctorService doctorService;

    @PostMapping("/register")
    public ResponseEntity<Object> registerDoctor(@RequestBody DoctorRegistrationRequest doctorDetails) {
        log.info("provided doctor details to register: {}", doctorDetails);
        return ResponseEntity.ok().body(doctorService.registerNewDoctor(doctorDetails));
    }

    @GetMapping("/viewDoctorProfile")
    public ResponseEntity<DoctorProfileDTO> getDoctorProfile(@RequestParam String emailAddress) {
        log.info("Fetching profile for doctor with email: {}", emailAddress);
        return ResponseEntity.ok().body(doctorService.getDoctorProfile(emailAddress));
    }

    @PutMapping("/update")
    public ResponseEntity<DoctorProfileDTO> updateDoctorProfile(@RequestBody DoctorRegistrationRequest doctorDetails) {
        log.info("Doctor details to update: {}", doctorDetails);
        return ResponseEntity.ok().body(doctorService.updateDoctorDetails(doctorDetails));
    }

    @GetMapping("/viewAllPatients")
    public ResponseEntity<Object> viewAllPatients(@RequestParam String emailAddress) {
        log.info("View all patients for Doctor: {}", emailAddress);
        return ResponseEntity.ok().body(doctorService.getAllPatients(emailAddress));
    }
}
