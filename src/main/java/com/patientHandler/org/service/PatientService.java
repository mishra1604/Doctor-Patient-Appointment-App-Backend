package com.patientHandler.org.service;

import com.patientHandler.org.DTO.DiagnosesDTO;
import com.patientHandler.org.DTO.PatientRegistrationRequest;
import com.patientHandler.org.entity.*;
import com.patientHandler.org.enums.Role;
import com.patientHandler.org.exceptions.ResourceNotFoundException;
import com.patientHandler.org.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {
    private final PatientRepository patientRepository;
    private final UsersService usersService;
    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;
    private final DiagnosesService diagnosesService;

    @Transactional
    public Boolean registerNewPatient(PatientRegistrationRequest request) {
        try {
            User userMap = new User();
            userMap.setEmail(request.getEmail());
            userMap.setPasswordHash(request.getPassword());
            userMap.setRole(Role.PATIENT);
            userMap.setFullName(request.getFullName());
            userMap.setPhoneNumber(request.getPhoneNumber());

            usersService.createUser(userMap);
            log.info("User successfully created");

            Patient patientMap = new Patient();
            patientMap.setUser(userMap);
            String[] dateOfBirth = ((request.getDateOfBirth())).split("-");
            patientMap.setDateOfBirth(LocalDate.of(Integer.parseInt(dateOfBirth[0]), Integer.parseInt(dateOfBirth[1]), Integer.parseInt(dateOfBirth[2])));
            patientMap.setGender(request.getGender());
            patientMap.setAddress(request.getAddress());
            patientRepository.save(patientMap);
            return true;
        } catch (IllegalAccessError e) {
         log.error("Validation failed with registering new patient: " + e.getMessage());
         return false;
        } catch (DataIntegrityViolationException e) {
            log.error("Database constraint violation during patient registration");
            return false;
        }
        catch (Exception e) {
            log.error("Exception occured in creating a new patient: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> generatePatientProfile(String emailAddress) {
        User user = usersService.findByEmail(emailAddress);
        HashMap<String, Object> patientProfile = new HashMap<>();

        Patient patient = patientRepository.findPatientByUserId(user.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Resource Not Found - Patient User does not exist: " + emailAddress)
                );
        String dateOfBirth = patient.getDateOfBirth().toString();
        log.info("Patient found, email address: {}", patient.getUser().getEmail());
        patientProfile.put("Full Name", user.getFullName());
        patientProfile.put("Date Of Birth", dateOfBirth);
        patientProfile.put("Address", patient.getAddress());
        patientProfile.put("Gender", patient.getGender());
        patientProfile.put("Phone Number", user.getPhoneNumber());
        patientProfile.put("Account Creation Date", user.getCreatedAt());

        return patientProfile;
    }

    public Map<String, String> updatePatientProfile(PatientRegistrationRequest updatedProfile) {
        // update User
        Map<String, String> updatedDetails = getStringMap(updatedProfile);
        User updatedUser = usersService.updateUser(updatedDetails);

        Patient oldPatientDetails = patientRepository.findPatientByUserId(updatedUser.getId()).orElseThrow(
                () -> new ResourceNotFoundException("Resource Not Found - Patient User does not exist: " + updatedUser.getEmail())
        );
        Patient newPatientDetails = new Patient();
        newPatientDetails.setId(oldPatientDetails.getId());
        newPatientDetails.setUser(updatedUser);
        newPatientDetails.setGender(updatedProfile.getGender());
        newPatientDetails.setAddress(updatedProfile.getAddress());

        String[] dateOfBirth = ((updatedProfile.getDateOfBirth())).split("-");
        newPatientDetails.setDateOfBirth(LocalDate.of(Integer.parseInt(dateOfBirth[0]), Integer.parseInt(dateOfBirth[1]), Integer.parseInt(dateOfBirth[2])));

        try {
            patientRepository.save(newPatientDetails);
            log.info("Updated Patients details successfully");
            return updatedDetails;
        } catch (Exception e) {
            throw new RuntimeException("Failed to Updated Patient Details: " + e.getMessage());
        }
    }

    private static Map<String, String> getStringMap(PatientRegistrationRequest updatedProfile) {
        Map<String, String> updatedDetails = new HashMap<>();
        updatedDetails.put("address", updatedProfile.getAddress());
        updatedDetails.put("email", updatedProfile.getEmail());
        updatedDetails.put("password", updatedProfile.getPassword());
        updatedDetails.put("fullName", updatedProfile.getFullName());
        updatedDetails.put("gender", updatedProfile.getGender());
        updatedDetails.put("phoneNumber", updatedProfile.getPhoneNumber());
        updatedDetails.put("dateOfBirth", updatedProfile.getDateOfBirth());
        return updatedDetails;
    }

    public Patient getPatientObject(String emailAddress) {
        User user = usersService.findByEmail(emailAddress);
        log.info("User Found, name: " + user.getFullName() + " user_id: " + user.getId());
        return patientRepository.findPatientByUserId(user.getId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Resource Not Found - Patient User does not exist: " + user.getEmail())
                );
    }

    public List<HashMap<String, Object>> getAllAppointments(String emailAddress) {
        Patient patient = getPatientObject(emailAddress);
        List<Appointment> listOfAppointmentsForPatient = appointmentService.getPatientAppointmentList(patient)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Resource Not Found - No Appointments Exist for Patient - " + emailAddress)
                );

        return appointmentListFormatter(listOfAppointmentsForPatient);
    }

    public List<HashMap<String, Object>> appointmentListFormatter(List<Appointment> listOfAppointments) {
        ArrayList<HashMap<String, Object>> formattedAppointmentList = new ArrayList<>();

        for (Appointment appointment : listOfAppointments) {

            HashMap<String, Object> appointmentDetails = new HashMap<>();

            appointmentDetails.put("Doctor", appointment.getDoctor().getUser().getFullName());
            appointmentDetails.put("Date", appointment.getAppointmentDate());
            appointmentDetails.put("Time", appointment.getAppointmentTime());
            appointmentDetails.put("Type", appointment.getAppointmentType());
            appointmentDetails.put("Status", appointment.getStatus());
            appointmentDetails.put("Created At", appointment.getCreatedAt());

            formattedAppointmentList.add(appointmentDetails);
        }

        return formattedAppointmentList;
    }

    public List<HashMap<String, Object>> getPastPatientAppointments(String emailAddress) {
        Patient patient = getPatientObject(emailAddress);

        List<Appointment> listOfPastPatientAppointments = appointmentService.getPastPatientAppointmentList(patient)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Resource Not Found - No Appointments Exist for Patient - " + emailAddress)
                );
        return appointmentListFormatter(listOfPastPatientAppointments);
    }

    public List<HashMap<String, Object>> getFuturePatientAppointments(String emailAddress) {
        Patient patient = getPatientObject(emailAddress);
        log.info("patient found with id: " + patient.getId() + " and name: " + patient.getUser().getFullName());
        List<Appointment> listOfPastPatientAppointments = appointmentService.getFuturePatientAppointmentList(patient)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Resource Not Found - No Appointments Exist for Patient - " + emailAddress)
                );
        return appointmentListFormatter(listOfPastPatientAppointments);
    }

    public List<HashMap<String, Object>> getAllPrescriptionsForPatient(String emailAddress) {
        Patient patient = getPatientObject(emailAddress);
        log.info("patient found with id: " + patient.getId() + " and name: " + patient.getUser().getFullName());

        // get all appointments for a patient
        List<Appointment> listOfPastAppointments = appointmentService.getPastCompletedPatientAppointmentList(patient)
                .orElseThrow(
                        () -> new ResourceNotFoundException("No Past Appointments Available, can't load prescriptions")
                );

        List<Prescription> listOfPrescriptions = new ArrayList<>();
        log.info("Total Number of Past Appointments = {}", listOfPastAppointments.size());

        for (Appointment appointment: listOfPastAppointments) {
            log.info("finding prescription for appointmentId : {}", appointment.getId());
            List<Prescription> prescriptionsForAppointment = prescriptionService.findPrescriptionsForAppointment(appointment)
                    .orElseThrow(
                            () -> new ResourceNotFoundException("No Prescription Exists for the appointmentId: " + appointment.getId() + " on date: " + appointment.getAppointmentDate() + " for patient: " + patient.getUser().getFullName())
                    );
            listOfPrescriptions.addAll(prescriptionsForAppointment);
        }

        log.info("Total number of prescriptions: {}", listOfPrescriptions.size());

        ArrayList<HashMap<String, Object>> formattedPrescriptionList = new ArrayList<>();

        for (Prescription prescription: listOfPrescriptions) {
            HashMap<String, Object> prescriptionDetails = new HashMap<>();

            prescriptionDetails.put("appointmentID", prescription.getAppointment().getId());
            prescriptionDetails.put("medication", prescription.getMedication().getName());
            prescriptionDetails.put("dosage", prescription.getDosage());
            prescriptionDetails.put("frequency", prescription.getFrequency());
            prescriptionDetails.put("duration", prescription.getDuration());
            prescriptionDetails.put("instructions", prescription.getInstructions());
            prescriptionDetails.put("createdAt", prescription.getCreatedAt());

            formattedPrescriptionList.add(prescriptionDetails);
        }
        return formattedPrescriptionList;
    }

    public List<DiagnosesDTO> getAllDiagnosesForPatient(String emailAddress) {
        Patient patient = getPatientObject(emailAddress);

        log.info("patient found with id: " + patient.getId() + " and name: " + patient.getUser().getFullName());

        List<Appointment> listOfPastCompletedAppointments = appointmentService.getPastCompletedPatientAppointmentList(patient)
                .orElseThrow(
                        () -> new ResourceNotFoundException("No Past Appointments Exist for this Patient " + patient.getUser().getFullName())
                );

        return listOfPastCompletedAppointments.stream()
                .flatMap(appointment -> diagnosesService.findDiagnosesForPatientAppointment(appointment).stream()
                .map(diagnoses -> new DiagnosesDTO(diagnoses.getId(), diagnoses.getAppointment().getId(), diagnoses.getDiagnosisText())))
                .collect(Collectors.toList());
    }

    public List<HashMap<String, Object>> getAllMedicationsForPatient(String emailAddress) {
        Patient patient = getPatientObject(emailAddress);
        log.info("patient found with id: " + patient.getId() + " and name: " + patient.getUser().getFullName());

        List<Appointment> listOfPastAppointments = appointmentService.getPastCompletedPatientAppointmentList(patient)
                .orElseThrow(
                        () -> new ResourceNotFoundException("No Past Appointments Available, can't load medications")
                );

        List<Prescription> listOfPrescriptions = new ArrayList<>();
        log.info("Total Number of Past Appointments = {}", listOfPastAppointments.size());

        for (Appointment appointment : listOfPastAppointments) {
            log.info("finding prescriptions for appointmentId : {}", appointment.getId());
            List<Prescription> prescriptionsForAppointment = prescriptionService.findPrescriptionsForAppointment(appointment)
                    .orElseThrow(
                            () -> new ResourceNotFoundException("No Prescription Exists for the appointmentId: " + appointment.getId())
                    );
            listOfPrescriptions.addAll(prescriptionsForAppointment);
        }

        log.info("Total number of medications: {}", listOfPrescriptions.size());

        ArrayList<HashMap<String, Object>> formattedMedicationList = new ArrayList<>();

        for (Prescription prescription : listOfPrescriptions) {
            HashMap<String, Object> medicationDetails = new HashMap<>();

            medicationDetails.put("medicationId", prescription.getMedication().getMedicationId());
            medicationDetails.put("name", prescription.getMedication().getName());
            medicationDetails.put("description", prescription.getMedication().getDescription());
            medicationDetails.put("dosage", prescription.getDosage());
            medicationDetails.put("frequency", prescription.getFrequency());
            medicationDetails.put("duration", prescription.getDuration());
            medicationDetails.put("instructions", prescription.getInstructions());
            medicationDetails.put("prescribedAt", prescription.getCreatedAt());

            formattedMedicationList.add(medicationDetails);
        }
        return formattedMedicationList;
    }
}
