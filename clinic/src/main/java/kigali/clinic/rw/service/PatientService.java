package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;

@Service
public class PatientService {
    //A1
    public List<Patient> getPatientsByLastName(String lastName) {
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);

    }

    //B4
    public List<Patient>getPatientsOfDoctor(UUID doctorId){
        return patientRepo.findPatientsOfDoctor(doctorId);
    }

    //c2
    public List<Patient> getFrequentPatients(long min) {
        return patientRepo.findFrequentPatients(min);
    }

    //D2
    public Optional<List<Appointment>> getUpcomingAppointments(String ssNumber) { return getUpComingAppointments(ssNumber); }

    public Optional<List<Appointment>> getUpComingAppointments(String ssNumber){
        Patient patient = patientRepo.findBySsNumber(ssNumber).orElse(null);
        if (patient == null){
            return Optional.empty();
        }

        List<AppointmentStatus> statuses = List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
        return Optional.of(appointmentRepo
              .findByPatientIdAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                    patient.getId(), LocalDate.now(), statuses));
                   
                
    }


    @Autowired
    private PatientRepository patientRepo;

    @Autowired 
    private AppointmentRepository appointmentRepo;

    // CREATE
    public String savePatient(Patient patient) {
        patientRepo.save(patient);
        return "Patient saved successfully";
    }

    // READ (all)
    public List<Patient> getAllPatients() {
        return patientRepo.findAll();
    }

    // READ (one)
    public Patient getPatientById(UUID id) {
        return patientRepo.findById(id).orElse(null);
    }

    // UPDATE
    public String updatePatient(UUID id, Patient updatedPatient) {
        Patient existing = patientRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Patient not found";
        }

        existing.setFirstName(updatedPatient.getFirstName());
        existing.setLastName(updatedPatient.getLastName());
        existing.setDateOfBirth(updatedPatient.getDateOfBirth());
        existing.setSsNumber(updatedPatient.getSsNumber());

        patientRepo.save(existing);
        return "Patient updated successfully";
    }

    // DELETE
    public String deletePatient(UUID id) {
        Patient existing = patientRepo.findById(id).orElse(null);

        if (existing == null) {
            return "Patient not found";
        }

        patientRepo.delete(existing);
        return "Patient deleted successfully";
    }
}

